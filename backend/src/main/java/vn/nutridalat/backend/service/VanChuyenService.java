package vn.nutridalat.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.donhang.BaoGiaVanChuyenRequest;
import vn.nutridalat.backend.dto.donhang.BaoGiaVanChuyenResponse;
import vn.nutridalat.backend.entity.BangPhiVanChuyenEntity;
import vn.nutridalat.backend.entity.PhuongXaEntity;
import vn.nutridalat.backend.repository.BangPhiVanChuyenRepository;
import vn.nutridalat.backend.repository.PhuongXaRepository;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class VanChuyenService {

    private static final Logger log = LoggerFactory.getLogger(VanChuyenService.class);

    private final BangPhiVanChuyenRepository bangPhiRepository;
    private final PhuongXaRepository phuongXaRepository;
    private final ObjectMapper objectMapper;

    private final String quoteSecret;
    private final long quoteTtlMinutes;
    private final String geoapifyApiKey;
    private final long geoapifyTimeoutMs;
    private final double warehouseLat;
    private final double warehouseLon;

    private final HttpClient httpClient;

    public record KetQuaTinhPhi(
            BigDecimal phiVanChuyen,
            String phuongThucTinhPhi,
            String loaiQuyTacPhi,
            BigDecimal khoangCachKm,
            String nguonKhoangCach,
            Long bangPhiVanChuyenId,
            Short soNgayMin,
            Short soNgayMax,
            String quoteToken
    ) {}

    public record PayloadBaoGia(
            Long tinhThanhId,
            Long phuongXaId,
            BigDecimal phiVanChuyen,
            String phuongThucTinhPhi,
            String loaiQuyTacPhi,
            BigDecimal khoangCachKm,
            String nguonKhoangCach,
            Long bangPhiVanChuyenId,
            Short soNgayMin,
            Short soNgayMax,
            long exp
    ) {}

    public VanChuyenService(
            BangPhiVanChuyenRepository bangPhiRepository,
            PhuongXaRepository phuongXaRepository,
            ObjectMapper objectMapper,
            @Value("${nutridalat.quote.secret:NutriDaLatQuoteSigningSecretKeyAtLeast256Bits2026!}") String quoteSecret,
            @Value("${nutridalat.quote.ttl-minutes:15}") long quoteTtlMinutes,
            @Value("${nutridalat.geoapify.api-key:}") String geoapifyApiKey,
            @Value("${nutridalat.geoapify.timeout-ms:3000}") long geoapifyTimeoutMs,
            @Value("${nutridalat.geoapify.warehouse-lat:11.940419}") double warehouseLat,
            @Value("${nutridalat.geoapify.warehouse-lon:108.458313}") double warehouseLon
    ) {
        this.bangPhiRepository = bangPhiRepository;
        this.phuongXaRepository = phuongXaRepository;
        this.objectMapper = objectMapper;
        this.quoteSecret = quoteSecret;
        this.quoteTtlMinutes = quoteTtlMinutes;
        this.geoapifyApiKey = geoapifyApiKey;
        this.geoapifyTimeoutMs = geoapifyTimeoutMs;
        this.warehouseLat = warehouseLat;
        this.warehouseLon = warehouseLon;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(geoapifyTimeoutMs))
                .build();
    }

    /**
     * Báo giá cước vận chuyển từ request DTO
     */
    public BaoGiaVanChuyenResponse tinhPhiVanChuyen(BaoGiaVanChuyenRequest request) {
        KetQuaTinhPhi kq = tinhPhiVanChuyen(request.tinhThanhId(), request.phuongXaId(), request.diaChiChiTiet());
        return new BaoGiaVanChuyenResponse(
                kq.phiVanChuyen(),
                kq.phuongThucTinhPhi(),
                kq.khoangCachKm(),
                kq.nguonKhoangCach(),
                kq.soNgayMin(),
                kq.soNgayMax(),
                kq.quoteToken(),
                "GEOAPIFY_KM".equals(kq.phuongThucTinhPhi()) ? "Đã tính theo cước km Geoapify" : "Áp dụng biểu phí phân vùng dự phòng"
        );
    }

    /**
     * Báo giá cước vận chuyển Hybrid: ưu tiên tính theo bước km Geoapify, tự động fallback phân vùng
     */
    public KetQuaTinhPhi tinhPhiVanChuyen(Long tinhThanhId, Long phuongXaId, String diaChiChiTiet) {
        PhuongXaEntity px = phuongXaRepository.findByIdAndTinhThanhId(phuongXaId, tinhThanhId)
                .orElseThrow(() -> new IllegalArgumentException("Địa giới hành chính (phường/xã, tỉnh/thành) không hợp lệ"));

        // Bước 1: Thử gọi Geoapify Routing API để tính cước km
        String tenTinh = px.getTinhThanh() != null ? px.getTinhThanh().getTen() : "";
        Optional<KetQuaRouting> routingOpt = goiGeoapifyRouting(px.getTen(), tenTinh, diaChiChiTiet);
        Optional<BangPhiVanChuyenEntity> kmRuleOpt = bangPhiRepository.timQuyTacKmStepHieuLuc();

        if (routingOpt.isPresent() && kmRuleOpt.isPresent()) {
            KetQuaRouting routing = routingOpt.get();
            BangPhiVanChuyenEntity rule = kmRuleOpt.get();

            BigDecimal fee = tinhCuocPhanBacKm(
                    routing.khoangCachKm,
                    rule.getCucLyCoSoKm(),
                    rule.getBuocNhayKm(),
                    rule.getPhiCoSo(),
                    rule.getPhiBuocNhay(),
                    rule.getPhiTran()
            );

            long exp = Instant.now().plus(Duration.ofMinutes(quoteTtlMinutes)).toEpochMilli();
            PayloadBaoGia payload = new PayloadBaoGia(
                    tinhThanhId, phuongXaId, fee,
                    "GEOAPIFY_KM", "KM_STEP",
                    routing.khoangCachKm, routing.nguonKhoangCach,
                    rule.getId(), rule.getSoNgayMin(), rule.getSoNgayMax(), exp
            );
            String token = kyQuoteToken(payload);

            return new KetQuaTinhPhi(
                    fee, "GEOAPIFY_KM", "KM_STEP",
                    routing.khoangCachKm, routing.nguonKhoangCach,
                    rule.getId(), rule.getSoNgayMin(), rule.getSoNgayMax(), token
            );
        }

        // Bước 2: Fallback phân vùng dự phòng 3 cấp (PHUONG_XA > TINH > VUNG)
        return tinhPhiFallback(px);
    }

    /**
     * Công thức cước phân bậc theo bước km D-13/M-04, DB-D13:
     * FeeRaw = P_base + ceil(max(0, Distance - d_base) / Delta_d) * P_step
     * FeeFinal = min(ceil(FeeRaw / 1000) * 1000, P_cap)
     */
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

        // Làm tròn lên 1.000đ: ceil(feeRaw / 1000) * 1000
        BigDecimal feeRounded = feeRaw.divide(BigDecimal.valueOf(1000), 0, RoundingMode.CEILING)
                .multiply(BigDecimal.valueOf(1000));

        // Áp mức trần pCap
        return feeRounded.min(pCap);
    }

    private KetQuaTinhPhi tinhPhiFallback(PhuongXaEntity px) {
        // Cấp 1: Phường/xã
        Optional<BangPhiVanChuyenEntity> ruleOpt = bangPhiRepository.timFallbackPhuongXa(px.getId());

        // Cấp 2: Tỉnh/thành
        if (ruleOpt.isEmpty()) {
            ruleOpt = bangPhiRepository.timFallbackTinh(px.getTinhThanhId());
        }

        // Cấp 3: Vùng
        if (ruleOpt.isEmpty()) {
            ruleOpt = bangPhiRepository.timFallbackVung(px.getKhuVucVanChuyenId());
        }

        BangPhiVanChuyenEntity rule = ruleOpt.orElseThrow(() ->
                new IllegalStateException("Không tìm thấy quy tắc cước dự phòng áp dụng cho địa bàn"));

        long exp = Instant.now().plus(Duration.ofMinutes(quoteTtlMinutes)).toEpochMilli();
        PayloadBaoGia payload = new PayloadBaoGia(
                px.getTinhThanhId(), px.getId(), rule.getPhi(),
                "FALLBACK_ZONE", "FALLBACK_ZONE",
                null, "FALLBACK",
                rule.getId(), rule.getSoNgayMin(), rule.getSoNgayMax(), exp
        );
        String token = kyQuoteToken(payload);

        return new KetQuaTinhPhi(
                rule.getPhi(), "FALLBACK_ZONE", "FALLBACK_ZONE",
                null, "FALLBACK",
                rule.getId(), rule.getSoNgayMin(), rule.getSoNgayMax(), token
        );
    }

    public PayloadBaoGia giaiMaVaKiemTraQuoteToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Định dạng Quote Token không hợp lệ");
            }

            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String signature = parts[1];

            String expectedSig = tinhHmacSha256(payloadJson, quoteSecret);
            if (!expectedSig.equals(signature)) {
                throw new IllegalArgumentException("Chữ ký Quote Token không hợp lệ hoặc đã bị chỉnh sửa");
            }

            PayloadBaoGia payload = objectMapper.readValue(payloadJson, PayloadBaoGia.class);

            if (Instant.now().toEpochMilli() >= payload.exp()) {
                throw new IllegalArgumentException("Báo giá cước vận chuyển đã hết hạn (quá 15 phút). Vui lòng tính lại cước.");
            }

            return payload;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Không thể xác thực Quote Token: " + e.getMessage());
        }
    }

    private String kyQuoteToken(PayloadBaoGia payload) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payload);
            String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
            String signature = tinhHmacSha256(payloadJson, quoteSecret);
            return encodedPayload + "." + signature;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi ký Quote Token: " + e.getMessage(), e);
        }
    }

    private String tinhHmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi tính HMAC: " + e.getMessage(), e);
        }
    }

    private record KetQuaRouting(BigDecimal khoangCachKm, String nguonKhoangCach) {}

    private Optional<KetQuaRouting> goiGeoapifyRouting(String tenPhuong, String tenTinh, String diaChiChiTiet) {
        if (geoapifyApiKey == null || geoapifyApiKey.isBlank()) {
            return Optional.empty(); // Chưa cấu hình key, tự động chuyển sang fallback
        }
        try {
            // Tối thiểu hóa dữ liệu (SEC-014): chỉ gửi địa chỉ tối thiểu, không gửi họ tên hay SĐT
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

            // Gọi Routing API tính khoảng cách đường bộ từ Kho Đà Lạt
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
