package vn.nutridalat.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import vn.nutridalat.backend.entity.DonHangEntity;

@Component
public class ZaloPayClient implements CongThanhToan {
    static final int THOI_HAN_GIAY = 900;
    private final RestClient client;
    private final ObjectMapper json;
    private final boolean bat;
    private final boolean sandbox;
    private final int appId;
    private final String key1;
    private final String key2;
    private final String diaChiCallback;
    private final String diaChiQuayLai;

    public ZaloPayClient(RestClient.Builder builder, ObjectMapper json,
                         @Value("${nutridalat.zalopay.enabled}") boolean bat,
                         @Value("${nutridalat.zalopay.sandbox}") boolean sandbox,
                         @Value("${nutridalat.zalopay.app-id}") int appId,
                         @Value("${nutridalat.zalopay.key1}") String key1,
                         @Value("${nutridalat.zalopay.key2}") String key2,
                         @Value("${nutridalat.zalopay.callback-url}") String diaChiCallback,
                         @Value("${nutridalat.zalopay.return-url}") String diaChiQuayLai) {
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(8));
        client = builder.requestFactory(factory)
                .baseUrl(sandbox ? "https://sb-openapi.zalopay.vn" : "https://openapi.zalopay.vn")
                .build();
        this.json = json;
        this.bat = bat;
        this.sandbox = sandbox;
        this.appId = appId;
        this.key1 = key1;
        this.key2 = key2;
        this.diaChiCallback = diaChiCallback;
        this.diaChiQuayLai = diaChiQuayLai;
    }

    @Override
    public String ma() { return "ZALOPAY"; }

    @Override
    public boolean cheDoThuNghiem() { return sandbox; }

    @Override
    public String ten() { return sandbox ? "Cổng ZaloPay thử nghiệm" : "Cổng ZaloPay"; }

    @Override
    public boolean khaDung() {
        return lyDoChuaSanSang() == null;
    }

    public String lyDoChuaSanSang() {
        if (!bat) return "Cổng đang tắt.";
        if (appId <= 0 || key1.isBlank() || key2.isBlank()) return "Thiếu App ID hoặc khóa do ZaloPay cấp.";
        if (!diaChiHopLe(diaChiCallback, false) || !diaChiHopLe(diaChiQuayLai, sandbox)) {
            return "Cần địa chỉ callback HTTPS và trang quay lại hợp lệ.";
        }
        return null;
    }

    @Override
    public String taoLienKet(DonHangEntity don) {
        long soTien = don.getTongCod().longValueExact();
        long appTime = don.getCreatedAt().toInstant().toEpochMilli();
        String maPhien = don.getThanhToanMaPhien();
        String appUser = "NutriDaLat";
        String item = "[]";
        String embedData = json.valueToTree(Map.of("redirecturl", diaChiQuayLai)).toString();
        String duLieuKy = String.join("|", String.valueOf(appId), maPhien, appUser, String.valueOf(soTien),
                String.valueOf(appTime), embedData, item);
        JsonNode phanHoi = gui("/v2/create", Map.ofEntries(
                Map.entry("app_id", appId), Map.entry("app_trans_id", maPhien),
                Map.entry("app_user", appUser), Map.entry("app_time", appTime), Map.entry("amount", soTien),
                Map.entry("description", "NutriDaLat " + don.getMaDonHang()), Map.entry("item", item),
                Map.entry("embed_data", embedData), Map.entry("callback_url", diaChiCallback),
                Map.entry("bank_code", ""), Map.entry("expire_duration_seconds", THOI_HAN_GIAY),
                Map.entry("mac", ky(key1, duLieuKy))
        ));
        String lienKet = phanHoi.path("order_url").asText();
        if (phanHoi.path("return_code").asInt() != 1 || !laLienKetZaloPay(lienKet)) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "ZaloPay chưa tạo được liên kết thanh toán.");
        }
        return lienKet;
    }

    @Override
    public KetQua doiSoat(DonHangEntity don) {
        String maPhien = don.getThanhToanMaPhien();
        JsonNode phanHoi = gui("/v2/query", Map.of(
                "app_id", appId, "app_trans_id", maPhien, "mac", ky(key1, appId + "|" + maPhien + "|" + key1)
        ));
        int ma = phanHoi.path("return_code").asInt();
        if (ma == 1 && !phanHoi.path("is_processing").asBoolean()) return ketQuaDaTraTien(phanHoi);
        if (ma == 2 && phanHoi.path("sub_return_code").asInt() == -54
                && !phanHoi.path("is_processing").asBoolean()) {
            return new KetQua(TrangThai.THAT_BAI, 0L, null);
        }
        return new KetQua(TrangThai.DANG_CHO, 0L, null);
    }

    public ThongBao docThongBao(String data, String mac, int loai) {
        if (!khaDung() || loai != 1 || data == null || mac == null || !MessageDigest.isEqual(
                ky(key2, data).getBytes(StandardCharsets.US_ASCII), mac.getBytes(StandardCharsets.US_ASCII))) {
            throw new IllegalArgumentException("Thông báo ZaloPay không hợp lệ.");
        }
        try {
            JsonNode thongBao = json.readTree(data);
            String maPhien = thongBao.path("app_trans_id").asText();
            if (thongBao.path("app_id").asInt() != appId || maPhien.isBlank()) {
                throw new IllegalArgumentException("Thông báo ZaloPay không đúng ứng dụng.");
            }
            return new ThongBao(maPhien, ketQuaDaTraTien(thongBao));
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Không đọc được thông báo ZaloPay.");
        }
    }

    private KetQua ketQuaDaTraTien(JsonNode node) {
        JsonNode soTien = node.path("amount");
        JsonNode maGiaoDich = node.path("zp_trans_id");
        return new KetQua(TrangThai.DA_THANH_TOAN,
                soTien.isIntegralNumber() && soTien.canConvertToLong() ? soTien.longValue() : -1,
                maGiaoDich.isIntegralNumber() && maGiaoDich.asLong() > 0 ? maGiaoDich.asText() : "");
    }

    private JsonNode gui(String duongDan, Map<String, Object> duLieu) {
        try {
            JsonNode body = client.post().uri(duongDan).body(duLieu).retrieve().body(JsonNode.class);
            if (body != null && body.isObject()) return body;
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "ZaloPay chưa phản hồi. Vui lòng thử lại.");
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Phản hồi từ ZaloPay không hợp lệ.");
    }

    private static boolean laLienKetZaloPay(String diaChi) {
        if (diaChi.length() > 2048 || !diaChiHopLe(diaChi, false)) return false;
        String host = URI.create(diaChi).getHost().toLowerCase(java.util.Locale.ROOT);
        return host.endsWith(".zalopay.vn") || host.endsWith(".zalopay.com.vn");
    }

    private static boolean diaChiHopLe(String diaChi, boolean choPhepLocalhost) {
        try {
            URI uri = URI.create(diaChi);
            return uri.getHost() != null && uri.getUserInfo() == null && uri.getFragment() == null
                    && ("https".equals(uri.getScheme()) || (choPhepLocalhost && "http".equals(uri.getScheme())
                    && "localhost".equals(uri.getHost())));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static String ky(String key, String duLieu) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(duLieu.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException("Không thể xác thực dữ liệu thanh toán.", e);
        }
    }

    record ThongBao(String maPhien, KetQua ketQua) {}
}
