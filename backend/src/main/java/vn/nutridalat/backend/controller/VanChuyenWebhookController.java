package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.config.VanChuyenDaHangProperties;
import vn.nutridalat.backend.service.DonHangService;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Webhook công khai nhận cập nhật trạng thái vận đơn từ hãng vận chuyển (Issue #43)
 */
@RestController
@RequestMapping("/api/v1/cong-khai/van-chuyen/webhook")
public class VanChuyenWebhookController {

    private final DonHangService donHangService;
    private final VanChuyenDaHangProperties vanChuyenProperties;
    private final ObjectMapper objectMapper;

    public VanChuyenWebhookController(
            DonHangService donHangService,
            VanChuyenDaHangProperties vanChuyenProperties,
            ObjectMapper objectMapper
    ) {
        this.donHangService = donHangService;
        this.vanChuyenProperties = vanChuyenProperties;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/{maHang}")
    public ResponseEntity<PhanHoiApi<Map<String, Object>>> nhanWebhook(
            @PathVariable String maHang,
            @RequestBody(required = false) String rawBody,
            HttpServletRequest servletRequest
    ) {
        String maHangChuan = maHang != null ? maHang.trim().toUpperCase(Locale.ROOT) : "";
        String payloadTho = rawBody != null ? rawBody : "";

        ResponseEntity<PhanHoiApi<Map<String, Object>>> loiXacThuc = xacThucNguonGui(maHangChuan, payloadTho, servletRequest);
        if (loiXacThuc != null) {
            return loiXacThuc;
        }

        Map<String, Object> payload;
        try {
            if (payloadTho.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(PhanHoiApi.thatBai("DU_LIEU_KHONG_HOP_LE", "Nội dung webhook không được để trống."));
            }
            payload = objectMapper.readValue(payloadTho, new TypeReference<>() {});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(PhanHoiApi.thatBai("DU_LIEU_KHONG_HOP_LE", "Dữ liệu webhook không đúng định dạng JSON."));
        }

        String maSuKien = layChuoi(payload, "maSuKien", "event_id", "Type");
        String maVanDon = layChuoi(payload, "maVanDonDoiTac", "OrderCode", "label_id", "trackingCode");
        String trangThaiMoi = layChuoi(payload, "trangThaiMoi", "Status", "status_name", "status");
        if (trangThaiMoi == null || trangThaiMoi.isBlank()) {
            trangThaiMoi = "DANG_CAP_NHAT";
        }

        DonHangService.KetQuaWebhook kq;
        try {
            kq = donHangService.xuLyWebhookVanChuyen(maHangChuan, maSuKien, maVanDon, trangThaiMoi, payloadTho);
        } catch (DataIntegrityViolationException ex) {
            if (laLoiTrungKhoaSuKien(ex)) {
                return ResponseEntity.ok(PhanHoiApi.thanhCong(
                        taoKetQuaResponse(false, false, "TRUNG_LAP", "", maVanDon),
                        "Sự kiện webhook đã được xử lý trước đó"
                ));
            }
            throw ex;
        }

        String thongDiep = switch (kq.ketQuaXuLy()) {
            case "TRUNG_LAP" -> "Sự kiện webhook đã được xử lý trước đó";
            case "BO_QUA_LUI_TRANG_THAI" -> "Đã bỏ qua sự kiện trễ để không làm lùi trạng thái vận đơn";
            case "KHONG_TIM_THAY_DON" -> "Đã ghi nhận webhook nhưng không tìm thấy vận đơn tương ứng";
            default -> "Đã tiếp nhận webhook vận chuyển";
        };

        return ResponseEntity.ok(PhanHoiApi.thanhCong(
                taoKetQuaResponse(
                        kq.daXuLyMoi(),
                        kq.daCapNhatTrangThai(),
                        kq.ketQuaXuLy(),
                        kq.trangThaiHienTai(),
                        kq.maVanDonDoiTac()
                ),
                thongDiep
        ));
    }

    private ResponseEntity<PhanHoiApi<Map<String, Object>>> xacThucNguonGui(
            String maHangChuan,
            String rawBody,
            HttpServletRequest request
    ) {
        String expectedSecret = vanChuyenProperties.resolveWebhookSecret(maHangChuan);
        if (expectedSecret == null || expectedSecret.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(PhanHoiApi.thatBai(
                            "WEBHOOK_CHUA_CAU_HINH_SECRET",
                            "Webhook cho hãng " + maHangChuan + " chưa được cấu hình khóa xác thực trên máy chủ."));
        }

        String signatureHeader = layHeaderDauTien(request, "X-Webhook-Signature", "X-Hub-Signature-256");
        if (signatureHeader != null) {
            if (!kiemTraChuKyHmac(rawBody, expectedSecret, signatureHeader)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(PhanHoiApi.thatBai(
                                "XAC_THUC_WEBHOOK_KHONG_HOP_LE",
                                "Chữ ký xác thực webhook không hợp lệ."));
            }
            return null;
        }

        String providedToken = layTokenTuHeader(request);
        if (providedToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(PhanHoiApi.thatBai(
                            "THIEU_XAC_THUC_WEBHOOK",
                            "Thiếu header xác thực webhook."));
        }

        if (!MessageDigest.isEqual(
                providedToken.getBytes(StandardCharsets.UTF_8),
                expectedSecret.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(PhanHoiApi.thatBai(
                            "XAC_THUC_WEBHOOK_KHONG_HOP_LE",
                            "Token xác thực webhook không hợp lệ."));
        }
        return null;
    }

    private String layTokenTuHeader(HttpServletRequest request) {
        String direct = layHeaderDauTien(request, "X-Webhook-Secret", "X-Webhook-Token", "Token");
        if (direct != null) {
            return direct;
        }
        String auth = request.getHeader("Authorization");
        if (auth != null && !auth.isBlank()) {
            String trimmed = auth.trim();
            if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
                String bearer = trimmed.substring(7).trim();
                return bearer.isEmpty() ? null : bearer;
            }
            return trimmed;
        }
        return null;
    }

    private String layHeaderDauTien(HttpServletRequest request, String... names) {
        for (String name : names) {
            String val = request.getHeader(name);
            if (val != null && !val.isBlank()) {
                return val.trim();
            }
        }
        return null;
    }

    private boolean kiemTraChuKyHmac(String rawBody, String secret, String providedSignature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] expectedRaw = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
            String expectedHex = HexFormat.of().formatHex(expectedRaw);
            String expectedBase64 = Base64.getEncoder().encodeToString(expectedRaw);

            String normalized = providedSignature.trim();
            if (normalized.regionMatches(true, 0, "sha256=", 0, 7)) {
                normalized = normalized.substring(7).trim();
            }
            return MessageDigest.isEqual(
                    normalized.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
                    expectedHex.getBytes(StandardCharsets.UTF_8))
                    || MessageDigest.isEqual(
                    normalized.getBytes(StandardCharsets.UTF_8),
                    expectedBase64.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean laLoiTrungKhoaSuKien(DataIntegrityViolationException ex) {
        Throwable cause = ex.getMostSpecificCause();
        if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
            return true;
        }
        if (ex.getCause() instanceof ConstraintViolationException cve) {
            return "uq_nkwh_su_kien".equalsIgnoreCase(cve.getConstraintName())
                    || (cve.getSQLState() != null && "23505".equals(cve.getSQLState()));
        }
        String msg = ex.getMessage();
        return msg != null && msg.toLowerCase(Locale.ROOT).contains("uq_nkwh_su_kien");
    }

    private Map<String, Object> taoKetQuaResponse(
            boolean daXuLyMoi,
            boolean daCapNhatTrangThai,
            String ketQuaXuLy,
            String trangThaiHienTai,
            String maVanDon
    ) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("daXuLyMoi", daXuLyMoi);
        res.put("daCapNhatTrangThai", daCapNhatTrangThai);
        res.put("ketQuaXuLy", ketQuaXuLy != null ? ketQuaXuLy : "");
        res.put("trangThaiHienTai", trangThaiHienTai != null ? trangThaiHienTai : "");
        res.put("maVanDonDoiTac", maVanDon != null ? maVanDon : "");
        return res;
    }

    private String layChuoi(Map<String, Object> payload, String... keys) {
        if (payload == null) return null;
        for (String key : keys) {
            Object v = payload.get(key);
            if (v != null) {
                String s = String.valueOf(v).trim();
                if (!s.isEmpty()) return s;
            }
        }
        return null;
    }
}
