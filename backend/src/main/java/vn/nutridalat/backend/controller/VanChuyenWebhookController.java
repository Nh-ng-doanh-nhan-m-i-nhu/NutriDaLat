package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.service.DonHangService;

import java.util.Map;

/**
 * Webhook công khai nhận cập nhật trạng thái vận đơn từ hãng vận chuyển (Issue #43)
 */
@RestController
@RequestMapping("/api/v1/cong-khai/van-chuyen/webhook")
public class VanChuyenWebhookController {

    private final DonHangService donHangService;
    private final ObjectMapper objectMapper;

    public VanChuyenWebhookController(DonHangService donHangService, ObjectMapper objectMapper) {
        this.donHangService = donHangService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/{maHang}")
    public ResponseEntity<PhanHoiApi<Map<String, Object>>> nhanWebhook(
            @PathVariable String maHang,
            @RequestBody Map<String, Object> payload
    ) {
        String maSuKien = layChuoi(payload, "maSuKien", "event_id", "Type");
        String maVanDon = layChuoi(payload, "maVanDonDoiTac", "OrderCode", "label_id", "trackingCode");
        String trangThaiMoi = layChuoi(payload, "trangThaiMoi", "Status", "status_name", "status");
        if (trangThaiMoi == null || trangThaiMoi.isBlank()) {
            trangThaiMoi = "DANG_CAP_NHAT";
        }

        String rawJson;
        try {
            rawJson = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            rawJson = "{}";
        }

        boolean daXuLyMoi = donHangService.xuLyWebhookVanChuyen(maHang, maSuKien, maVanDon, trangThaiMoi, rawJson);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(
                Map.of("daXuLyMoi", daXuLyMoi, "maVanDonDoiTac", maVanDon != null ? maVanDon : ""),
                daXuLyMoi ? "Đã tiếp nhận webhook vận chuyển" : "Sự kiện webhook đã được xử lý trước đó"
        ));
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
