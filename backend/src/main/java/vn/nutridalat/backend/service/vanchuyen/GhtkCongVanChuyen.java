package vn.nutridalat.backend.service.vanchuyen;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import vn.nutridalat.backend.config.VanChuyenDaHangProperties;
import vn.nutridalat.backend.entity.AnhXaDiaGioiVanChuyenEntity;
import vn.nutridalat.backend.entity.CauHinhHangVanChuyenEntity;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.entity.PhuongXaEntity;
import vn.nutridalat.backend.repository.AnhXaDiaGioiVanChuyenRepository;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;

@Component
public class GhtkCongVanChuyen implements CongVanChuyen {

    private static final Logger log = LoggerFactory.getLogger(GhtkCongVanChuyen.class);
    public static final String MA_HANG = "GHTK";

    private final VanChuyenDaHangProperties props;
    private final AnhXaDiaGioiVanChuyenRepository anhXaRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public GhtkCongVanChuyen(
            VanChuyenDaHangProperties props,
            AnhXaDiaGioiVanChuyenRepository anhXaRepository,
            ObjectMapper objectMapper
    ) {
        this.props = props;
        this.anhXaRepository = anhXaRepository;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(Math.max(1000L, props.getTimeoutMs())))
                .build();
    }

    @Override
    public String maHang() {
        return MA_HANG;
    }

    @Override
    public String tenHang() {
        return "Giao Hàng Tiết Kiệm (GHTK)";
    }

    @Override
    public boolean daCauHinhKhoaEnv() {
        var ghtk = props.getGhtk();
        return ghtk.isEnabled()
                && ghtk.getToken() != null && !ghtk.getToken().isBlank()
                && ghtk.getPartnerCode() != null && !ghtk.getPartnerCode().isBlank();
    }

    @Override
    public KetQuaBaoGiaCong baoGia(YeuCauBaoGiaCong req, CauHinhHangVanChuyenEntity cauHinh) {
        if (!props.getGhtk().isEnabled()) {
            return KetQuaBaoGiaCong.khongKhaDung("CHUA_CAU_HINH_KHOA",
                    "Hãng GHTK chưa được bật trong cấu hình môi trường máy chủ (NUTRIDALAT_GHTK_ENABLED=false).");
        }
        if (props.getGhtk().getToken() == null || props.getGhtk().getToken().isBlank()
                || props.getGhtk().getPartnerCode() == null || props.getGhtk().getPartnerCode().isBlank()) {
            return KetQuaBaoGiaCong.khongKhaDung("CHUA_CAU_HINH_KHOA",
                    "Hãng GHTK chưa cấu hình Token hoặc PartnerCode (X-Client-Source) trên máy chủ.");
        }

        boolean sandbox = cauHinh != null && Boolean.TRUE.equals(cauHinh.getCheDoSandbox());
        String baseUrl = props.getGhtk().resolveBaseUrl(sandbox);

        PhuongXaEntity px = req.phuongXa();
        Optional<AnhXaDiaGioiVanChuyenEntity> anhXaOpt = anhXaRepository.findByPhuongXaIdAndMaHang(px.getId(), MA_HANG);

        String destProvince = anhXaOpt.map(AnhXaDiaGioiVanChuyenEntity::getTenTinhDoiTac)
                .filter(s -> !s.isBlank())
                .orElse(px.getTinhThanh() != null ? px.getTinhThanh().getTen() : "");
        String destDistrict = anhXaOpt.map(AnhXaDiaGioiVanChuyenEntity::getTenHuyenDoiTac)
                .filter(s -> !s.isBlank())
                .orElse(px.getTen());
        String destWard = anhXaOpt.map(AnhXaDiaGioiVanChuyenEntity::getTenXaDoiTac)
                .filter(s -> !s.isBlank())
                .orElse(px.getTen());

        String serviceCode = req.maDichVuUuTien() != null && !req.maDichVuUuTien().isBlank()
                ? req.maDichVuUuTien()
                : (cauHinh != null && cauHinh.getMaDichVuMacDinh() != null ? cauHinh.getMaDichVuMacDinh() : "ROAD");
        String transport = "FLY".equalsIgnoreCase(serviceCode) ? "fly" : "road";

        try {
            String query = String.format(
                    "pick_province=%s&pick_district=%s&pick_ward=%s&province=%s&district=%s&ward=%s&weight=%d&value=%d&transport=%s",
                    enc(props.getKho().getTinhThanhTen()),
                    enc(props.getKho().getQuanHuyenTen()),
                    enc(props.getKho().getPhuongXaTen()),
                    enc(destProvince),
                    enc(destDistrict),
                    enc(destWard),
                    req.kienHang().tongKhoiLuongGram(),
                    req.kienHang().giaTriKhaiGia() != null ? req.kienHang().giaTriKhaiGia().longValue() : 0L,
                    enc(transport)
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/services/shipment/fee?" + query))
                    .timeout(Duration.ofMillis(Math.max(1000L, props.getTimeoutMs())))
                    .header("Token", props.getGhtk().getToken())
                    .header("X-Client-Source", props.getGhtk().getPartnerCode())
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode json = objectMapper.readTree(response.body());
            if (!json.path("success").asBoolean(false)) {
                return KetQuaBaoGiaCong.khongKhaDung("NGOAI_TUYEN_HO_TRO",
                        "GHTK chưa hỗ trợ báo giá tuyến này: " + json.path("message").asText("Không rõ"));
            }

            JsonNode feeNode = json.path("fee");
            if (!feeNode.path("delivery").asBoolean(true)) {
                return KetQuaBaoGiaCong.khongKhaDung("NGOAI_TUYEN_HO_TRO",
                        "GHTK tạm ngừng giao hàng đến khu vực đã chọn.");
            }
            long fee = feeNode.path("fee").asLong(-1);
            if (fee < 0) {
                return KetQuaBaoGiaCong.khongKhaDung("LOI_KET_NOI_HANG",
                        "Phản hồi GHTK không có mức cước hợp lệ.");
            }

            short minDays = "fly".equals(transport) ? (short) 1 : (short) 3;
            short maxDays = "fly".equals(transport) ? (short) 3 : (short) 5;
            OffsetDateTime eta = OffsetDateTime.now().plusDays(maxDays);

            return KetQuaBaoGiaCong.thanhCong(List.of(new LuaChonCong(
                    MA_HANG,
                    cauHinh != null ? cauHinh.getTenHang() : tenHang(),
                    serviceCode,
                    cauHinh != null && cauHinh.getTenDichVuMacDinh() != null ? cauHinh.getTenDichVuMacDinh() : "Giao chuẩn GHTK",
                    BigDecimal.valueOf(fee),
                    "HANG_VAN_CHUYEN",
                    "HANG_VAN_CHUYEN",
                    null,
                    "API_HANG",
                    null,
                    minDays,
                    maxDays,
                    eta,
                    "Cước tính trực tiếp từ API Giao Hàng Tiết Kiệm" + (sandbox ? " (Staging)" : "")
            )));
        } catch (HttpTimeoutException ex) {
            log.warn("Timeout khi bao gia GHTK: {}", ex.getMessage());
            return KetQuaBaoGiaCong.khongKhaDung("TIMEOUT_HANG",
                    "Kết nối báo giá GHTK quá thời gian chờ.");
        } catch (Exception ex) {
            log.warn("Loi khi bao gia GHTK: {}", ex.getMessage());
            return KetQuaBaoGiaCong.khongKhaDung("LOI_KET_NOI_HANG",
                    "Không thể lấy báo giá từ GHTK tại thời điểm này.");
        }
    }

    @Override
    public KetQuaTaoVanDon taoVanDon(
            DonHangEntity donHang,
            PhuongXaEntity phuongXa,
            ThongSoKienHang kienHang,
            CauHinhHangVanChuyenEntity cauHinh
    ) {
        if (!daCauHinhKhoaEnv()) {
            throw new IllegalStateException("GHTK chưa bật hoặc chưa cấu hình Token/PartnerCode trong biến môi trường.");
        }
        boolean sandbox = cauHinh != null && Boolean.TRUE.equals(cauHinh.getCheDoSandbox());
        String baseUrl = props.getGhtk().resolveBaseUrl(sandbox);

        Optional<AnhXaDiaGioiVanChuyenEntity> anhXaOpt = anhXaRepository.findByPhuongXaIdAndMaHang(phuongXa.getId(), MA_HANG);
        String destProvince = anhXaOpt.map(AnhXaDiaGioiVanChuyenEntity::getTenTinhDoiTac).orElse(donHang.getTenTinhSnapshot());
        String destDistrict = anhXaOpt.map(AnhXaDiaGioiVanChuyenEntity::getTenHuyenDoiTac).orElse(donHang.getTenPhuongXaSnapshot());
        String destWard = anhXaOpt.map(AnhXaDiaGioiVanChuyenEntity::getTenXaDoiTac).orElse(donHang.getTenPhuongXaSnapshot());

        try {
            Map<String, Object> order = new LinkedHashMap<>();
            order.put("id", donHang.getMaDonHang());
            order.put("pick_name", props.getKho().getTen());
            order.put("pick_address", props.getKho().getDiaChi());
            order.put("pick_province", props.getKho().getTinhThanhTen());
            order.put("pick_district", props.getKho().getQuanHuyenTen());
            order.put("pick_ward", props.getKho().getPhuongXaTen());
            if (props.getKho().getSdt() != null && !props.getKho().getSdt().isBlank()) {
                order.put("pick_tel", props.getKho().getSdt());
            }
            if (props.getGhtk().getPickAddressId() != null && !props.getGhtk().getPickAddressId().isBlank()) {
                order.put("pick_address_id", props.getGhtk().getPickAddressId());
            }
            order.put("name", donHang.getHoTenNguoiNhan());
            order.put("address", donHang.getDiaChiChiTiet());
            order.put("province", destProvince);
            order.put("district", destDistrict);
            order.put("ward", destWard);
            order.put("hamlet", "Khác");
            order.put("tel", donHang.getSoDienThoai());
            order.put("is_freeship", "1"); // Tiền ship đã cộng vào tổng COD gửi sang GHTK hoặc shop thanh toán
            long codAmount = "COD".equalsIgnoreCase(donHang.getPhuongThucThanhToan())
                    && donHang.getTongCod() != null ? donHang.getTongCod().longValue() : 0L;
            order.put("pick_money", codAmount);
            order.put("value", kienHang.giaTriKhaiGia() != null ? kienHang.giaTriKhaiGia().longValue() : 0L);
            order.put("note", donHang.getGhiChuGiaoHang() != null ? donHang.getGhiChuGiaoHang() : "");

            List<Map<String, Object>> products = new ArrayList<>();
            for (var sp : kienHang.chiTiet()) {
                Map<String, Object> p = new LinkedHashMap<>();
                p.put("name", sp.tenSanPham());
                p.put("weight", sp.khoiLuongGram() / 1000.0);
                p.put("quantity", sp.soLuong());
                p.put("product_code", sp.sku());
                products.add(p);
            }

            Map<String, Object> root = Map.of("order", order, "products", products);
            String jsonBody = objectMapper.writeValueAsString(root);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/services/shipment/order"))
                    .timeout(Duration.ofMillis(Math.max(1000L, props.getTimeoutMs())))
                    .header("Content-Type", "application/json")
                    .header("Token", props.getGhtk().getToken())
                    .header("X-Client-Source", props.getGhtk().getPartnerCode())
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode res = objectMapper.readTree(response.body());
            if (!res.path("success").asBoolean(false)) {
                throw new IllegalStateException("GHTK tạo vận đơn thất bại: " + res.path("message").asText());
            }
            JsonNode orderNode = res.path("order");
            String labelId = orderNode.path("label").asText("");
            long fee = orderNode.path("fee").asLong(donHang.getPhiVanChuyen().longValue());
            return new KetQuaTaoVanDon(
                    labelId,
                    String.valueOf(orderNode.path("status_id").asInt(2)),
                    "CHO_LAY_HANG",
                    BigDecimal.valueOf(fee),
                    donHang.getThoiGianGiaoDuKien(),
                    null,
                    res.toString()
            );
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Lỗi gọi GHTK tạo vận đơn: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void huyVanDon(DonHangEntity donHang, String lyDo, CauHinhHangVanChuyenEntity cauHinh) {
        if (donHang.getMaVanDonDoiTac() == null || donHang.getMaVanDonDoiTac().isBlank() || !daCauHinhKhoaEnv()) {
            return;
        }
        boolean sandbox = cauHinh != null && Boolean.TRUE.equals(cauHinh.getCheDoSandbox());
        String baseUrl = props.getGhtk().resolveBaseUrl(sandbox);
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/services/shipment/cancel/" + enc(donHang.getMaVanDonDoiTac())))
                    .timeout(Duration.ofMillis(Math.max(1000L, props.getTimeoutMs())))
                    .header("Token", props.getGhtk().getToken())
                    .header("X-Client-Source", props.getGhtk().getPartnerCode())
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception ex) {
            log.warn("Loi goi API huy van don GHTK {}: {}", donHang.getMaVanDonDoiTac(), ex.getMessage());
        }
    }

    @Override
    public KetQuaTraCuuVanDon traCuuVanDon(DonHangEntity donHang, CauHinhHangVanChuyenEntity cauHinh) {
        if (donHang.getMaVanDonDoiTac() == null || donHang.getMaVanDonDoiTac().isBlank()) {
            throw new IllegalStateException("Đơn hàng chưa có mã vận đơn GHTK.");
        }
        if (!daCauHinhKhoaEnv()) {
            throw new IllegalStateException("GHTK chưa được bật hoặc chưa cấu hình khóa trên máy chủ.");
        }
        boolean sandbox = cauHinh != null && Boolean.TRUE.equals(cauHinh.getCheDoSandbox());
        String baseUrl = props.getGhtk().resolveBaseUrl(sandbox);
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/services/shipment/v2/" + enc(donHang.getMaVanDonDoiTac())))
                    .timeout(Duration.ofMillis(Math.max(1000L, props.getTimeoutMs())))
                    .header("Token", props.getGhtk().getToken())
                    .header("X-Client-Source", props.getGhtk().getPartnerCode())
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode res = objectMapper.readTree(response.body());
            if (!res.path("success").asBoolean(false)) {
                throw new IllegalStateException("GHTK tra cứu thất bại: " + res.path("message").asText());
            }
            int statusId = res.path("order").path("status").asInt(1);
            return new KetQuaTraCuuVanDon(
                    donHang.getMaVanDonDoiTac(),
                    String.valueOf(statusId),
                    chuanHoaTrangThaiGhtk(statusId),
                    donHang.getThoiGianGiaoDuKien(),
                    res.toString()
            );
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Lỗi tra cứu vận đơn GHTK: " + ex.getMessage(), ex);
        }
    }

    public static String chuanHoaTrangThaiGhtk(int statusId) {
        return switch (statusId) {
            case -1 -> "DA_HUY";
            case 1, 2, 7, 8, 12 -> "CHO_LAY_HANG";
            case 3, 4 -> "DANG_GIAO";
            case 5, 6 -> "GIAO_THANH_CONG";
            case 9, 10 -> "GIAO_THAT_BAI";
            case 20 -> "DANG_HOAN";
            case 21 -> "DA_HOAN";
            default -> "DANG_XU_LY";
        };
    }

    private static String enc(String val) {
        return URLEncoder.encode(val != null ? val : "", StandardCharsets.UTF_8);
    }
}
