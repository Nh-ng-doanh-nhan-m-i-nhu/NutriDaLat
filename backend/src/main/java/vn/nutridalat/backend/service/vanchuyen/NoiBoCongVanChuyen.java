package vn.nutridalat.backend.service.vanchuyen;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import vn.nutridalat.backend.entity.BangPhiVanChuyenEntity;
import vn.nutridalat.backend.entity.CauHinhHangVanChuyenEntity;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.entity.PhuongXaEntity;
import vn.nutridalat.backend.repository.BangPhiVanChuyenRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class NoiBoCongVanChuyen implements CongVanChuyen {

    private static final Logger log = LoggerFactory.getLogger(NoiBoCongVanChuyen.class);
    public static final String MA_HANG = "NOI_BO";

    private final BangPhiVanChuyenRepository bangPhiRepository;
    private final ObjectMapper objectMapper;
    private final String geoapifyApiKey;
    private final long geoapifyTimeoutMs;
    private final double warehouseLat;
    private final double warehouseLon;
    private final HttpClient httpClient;

    public NoiBoCongVanChuyen(
            BangPhiVanChuyenRepository bangPhiRepository,
            ObjectMapper objectMapper,
            @Value("${nutridalat.geoapify.api-key:}") String geoapifyApiKey,
            @Value("${nutridalat.geoapify.timeout-ms:3000}") long geoapifyTimeoutMs,
            @Value("${nutridalat.geoapify.warehouse-lat:11.940419}") double warehouseLat,
            @Value("${nutridalat.geoapify.warehouse-lon:108.458313}") double warehouseLon
    ) {
        this.bangPhiRepository = bangPhiRepository;
        this.objectMapper = objectMapper;
        this.geoapifyApiKey = geoapifyApiKey;
        this.geoapifyTimeoutMs = geoapifyTimeoutMs;
        this.warehouseLat = warehouseLat;
        this.warehouseLon = warehouseLon;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(Math.max(500L, geoapifyTimeoutMs)))
                .build();
    }

    @Override
    public String maHang() {
        return MA_HANG;
    }

    @Override
    public String tenHang() {
        return "Giao hàng nội bộ NutriDaLat";
    }

    @Override
    public boolean daCauHinhKhoaEnv() {
        return true;
    }

    @Override
    public KetQuaBaoGiaCong baoGia(YeuCauBaoGiaCong req, CauHinhHangVanChuyenEntity cauHinh) {
        PhuongXaEntity px = req.phuongXa();
        String tenTinh = px.getTinhThanh() != null ? px.getTinhThanh().getTen() : "";
        String tenHang = cauHinh != null ? cauHinh.getTenHang() : tenHang();
        String maDichVu = cauHinh != null && cauHinh.getMaDichVuMacDinh() != null
                ? cauHinh.getMaDichVuMacDinh() : "TIEU_CHUAN";
        String tenDichVu = cauHinh != null && cauHinh.getTenDichVuMacDinh() != null
                ? cauHinh.getTenDichVuMacDinh() : "Giao hàng tiêu chuẩn NutriDaLat";

        Optional<KetQuaRouting> routingOpt = goiGeoapifyRouting(px.getTen(), tenTinh, req.diaChiChiTiet());
        Optional<BangPhiVanChuyenEntity> kmRuleOpt = bangPhiRepository.timQuyTacKmStepHieuLuc();

        if (routingOpt.isPresent() && kmRuleOpt.isPresent()) {
            KetQuaRouting routing = routingOpt.get();
            BangPhiVanChuyenEntity rule = kmRuleOpt.get();
            BigDecimal fee = tinhCuocPhanBacKm(
                    routing.khoangCachKm(),
                    rule.getCucLyCoSoKm(),
                    rule.getBuocNhayKm(),
                    rule.getPhiCoSo(),
                    rule.getPhiBuocNhay(),
                    rule.getPhiTran()
            );
            OffsetDateTime eta = OffsetDateTime.now().plusDays(rule.getSoNgayMax());
            return KetQuaBaoGiaCong.thanhCong(List.of(new LuaChonCong(
                    MA_HANG, tenHang, maDichVu, tenDichVu,
                    fee, "GEOAPIFY_KM", "KM_STEP",
                    routing.khoangCachKm(), routing.nguonKhoangCach(),
                    rule.getId(), rule.getSoNgayMin(), rule.getSoNgayMax(), eta,
                    "Đã tính theo cước km Geoapify"
            )));
        }

        Optional<BangPhiVanChuyenEntity> ruleOpt = bangPhiRepository.timFallbackPhuongXa(px.getId());
        if (ruleOpt.isEmpty()) {
            ruleOpt = bangPhiRepository.timFallbackTinh(px.getTinhThanhId());
        }
        if (ruleOpt.isEmpty()) {
            ruleOpt = bangPhiRepository.timFallbackVung(px.getKhuVucVanChuyenId());
        }

        if (ruleOpt.isEmpty()) {
            return KetQuaBaoGiaCong.khongKhaDung("NGOAI_TUYEN_HO_TRO",
                    "Địa bàn chưa có biểu phí nội bộ áp dụng.");
        }

        BangPhiVanChuyenEntity rule = ruleOpt.get();
        OffsetDateTime eta = OffsetDateTime.now().plusDays(rule.getSoNgayMax());
        return KetQuaBaoGiaCong.thanhCong(List.of(new LuaChonCong(
                MA_HANG, tenHang, maDichVu, tenDichVu,
                rule.getPhi(), "FALLBACK_ZONE", "FALLBACK_ZONE",
                null, "FALLBACK",
                rule.getId(), rule.getSoNgayMin(), rule.getSoNgayMax(), eta,
                "Áp dụng biểu phí phân vùng dự phòng"
        )));
    }

    @Override
    public KetQuaTaoVanDon taoVanDon(
            DonHangEntity donHang,
            PhuongXaEntity phuongXa,
            ThongSoKienHang kienHang,
            CauHinhHangVanChuyenEntity cauHinh
    ) {
        String maVanDon = donHang.getMaVanDonDoiTac() != null && !donHang.getMaVanDonDoiTac().isBlank()
                ? donHang.getMaVanDonDoiTac()
                : "NB-" + donHang.getMaDonHang();
        return new KetQuaTaoVanDon(
                maVanDon,
                "DANG_GIAO",
                "DANG_GIAO",
                donHang.getPhiVanChuyen(),
                donHang.getThoiGianGiaoDuKien(),
                null,
                "{\"nguon\":\"NOI_BO\"}"
        );
    }

    @Override
    public void huyVanDon(DonHangEntity donHang, String lyDo, CauHinhHangVanChuyenEntity cauHinh) {
        // Kênh nội bộ xử lý hủy đơn trực tiếp trong hệ thống
    }

    @Override
    public KetQuaTraCuuVanDon traCuuVanDon(DonHangEntity donHang, CauHinhHangVanChuyenEntity cauHinh) {
        String trangThaiChuan = switch (donHang.getTrangThai()) {
            case "CHO_XAC_NHAN", "DANG_CHUAN_BI" -> "CHO_LAY_HANG";
            case "DANG_GIAO" -> "DANG_GIAO";
            case "GIAO_THANH_CONG" -> "GIAO_THANH_CONG";
            case "GIAO_THAT_BAI" -> "GIAO_THAT_BAI";
            case "CHO_HOAN_HANG" -> "DANG_HOAN";
            case "DA_HOAN_HANG" -> "DA_HOAN";
            case "DA_HUY" -> "DA_HUY";
            default -> "DANG_XU_LY";
        };
        return new KetQuaTraCuuVanDon(
                donHang.getMaVanDonDoiTac(),
                trangThaiChuan,
                trangThaiChuan,
                donHang.getThoiGianGiaoDuKien(),
                null
        );
    }

    public BigDecimal tinhCuocPhanBacKm(
            BigDecimal distanceKm,
            BigDecimal dBase,
            BigDecimal deltaD,
            BigDecimal pBase,
            BigDecimal pStep,
            BigDecimal pCap
    ) {
        BigDecimal extraDist = distanceKm.subtract(dBase).max(BigDecimal.ZERO);
        BigDecimal steps = extraDist.divide(deltaD, 0, RoundingMode.CEILING);
        BigDecimal feeRaw = pBase.add(steps.multiply(pStep));
        BigDecimal feeRounded = feeRaw.divide(BigDecimal.valueOf(1000), 0, RoundingMode.CEILING)
                .multiply(BigDecimal.valueOf(1000));
        return feeRounded.min(pCap);
    }

    private record KetQuaRouting(BigDecimal khoangCachKm, String nguonKhoangCach) {}

    private Optional<KetQuaRouting> goiGeoapifyRouting(String tenPhuong, String tenTinh, String diaChiChiTiet) {
        if (geoapifyApiKey == null || geoapifyApiKey.isBlank()) {
            return Optional.empty();
        }
        try {
            String addressText = (diaChiChiTiet != null ? diaChiChiTiet + ", " : "") + tenPhuong + ", " + tenTinh + ", Vietnam";
            String url = "https://api.geoapify.com/v1/geocode/search?text="
                    + java.net.URLEncoder.encode(addressText, StandardCharsets.UTF_8)
                    + "&apiKey=" + geoapifyApiKey;

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMillis(geoapifyTimeoutMs))
                    .GET()
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                return Optional.empty();
            }

            var root = objectMapper.readTree(resp.body());
            var features = root.path("features");
            if (features.isEmpty()) {
                return Optional.empty();
            }

            var firstFeature = features.get(0);
            var properties = firstFeature.path("properties");
            double destLon = properties.path("lon").asDouble();
            double destLat = properties.path("lat").asDouble();
            String resultType = properties.path("result_type").asText();

            String nguon = switch (resultType) {
                case "building" -> "GEOAPIFY_PRECISE";
                case "street" -> "GEOAPIFY_STREET";
                default -> "GEOAPIFY_CENTROID";
            };

            String routingUrl = "https://api.geoapify.com/v1/routing?waypoints="
                    + warehouseLat + "," + warehouseLon + "|" + destLat + "," + destLon
                    + "&mode=truck&apiKey=" + geoapifyApiKey;

            HttpRequest routingReq = HttpRequest.newBuilder()
                    .uri(URI.create(routingUrl))
                    .timeout(Duration.ofMillis(geoapifyTimeoutMs))
                    .GET()
                    .build();

            HttpResponse<String> routingResp = httpClient.send(routingReq, HttpResponse.BodyHandlers.ofString());
            if (routingResp.statusCode() != 200) {
                return Optional.empty();
            }

            var routingRoot = objectMapper.readTree(routingResp.body());
            var routingFeatures = routingRoot.path("features");
            if (routingFeatures.isEmpty()) {
                return Optional.empty();
            }

            double distanceMeters = routingFeatures.get(0).path("properties").path("distance").asDouble();
            BigDecimal distKm = BigDecimal.valueOf(distanceMeters / 1000.0).setScale(3, RoundingMode.HALF_UP);

            return Optional.of(new KetQuaRouting(distKm, nguon));
        } catch (Exception e) {
            log.warn("Geoapify API failed or timed out, transparently falling back: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
