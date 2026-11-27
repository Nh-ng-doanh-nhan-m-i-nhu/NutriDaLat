package vn.nutridalat.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.repository.DonHangRepository;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class VnPayService {

    private static final URI CONG_THANH_TOAN = URI.create("https://sandbox.vnpayment.vn/paymentv2/vpcpay.html");
    private static final DateTimeFormatter THOI_GIAN = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    private final DonHangRepository donHangRepository;
    private final String maMerchant;
    private final String khoaKy;
    private final String urlTraVe;
    private final String trangTraCuu;

    public VnPayService(DonHangRepository donHangRepository,
                        @Value("${nutridalat.vnpay.tmn-code:}") String maMerchant,
                        @Value("${nutridalat.vnpay.hash-secret:}") String khoaKy,
                        @Value("${nutridalat.vnpay.return-url:}") String urlTraVe,
                        @Value("${nutridalat.vnpay.bill-url:http://127.0.0.1:1573/tra-cuu-don-hang}") String trangTraCuu) {
        this.donHangRepository = donHangRepository;
        this.maMerchant = maMerchant;
        this.khoaKy = khoaKy;
        this.urlTraVe = urlTraVe;
        this.trangTraCuu = trangTraCuu;
    }

    public boolean khaDung() {
        return !maMerchant.isBlank() && !khoaKy.isBlank() && !urlTraVe.isBlank();
    }

    public String taoUrl(DonHangEntity don, String clientIp) {
        if (!khaDung() || !"VNPAY".equals(don.getPhuongThucThanhToan())
                || !"CHO_XAC_NHAN".equals(don.getTrangThai())
                || !"CHO_THANH_TOAN".equals(don.getTrangThaiThanhToan())) {
            return null;
        }
        var hetHan = don.getCreatedAt().plusMinutes(15);
        if (!hetHan.isAfter(OffsetDateTime.now())) return null;

        var thamSo = new TreeMap<>(Map.ofEntries(
                Map.entry("vnp_Version", "2.1.0"),
                Map.entry("vnp_Command", "pay"),
                Map.entry("vnp_TmnCode", maMerchant),
                Map.entry("vnp_Amount", soTienVnPay(don)),
                Map.entry("vnp_CurrCode", "VND"),
                Map.entry("vnp_TxnRef", "NDL" + don.getId()),
                Map.entry("vnp_OrderInfo", "Thanh toan don hang NutriDaLat"),
                Map.entry("vnp_OrderType", "other"),
                Map.entry("vnp_Locale", "vn"),
                Map.entry("vnp_ReturnUrl", urlTraVe),
                Map.entry("vnp_IpAddr", clientIp == null ? "127.0.0.1" : clientIp),
                Map.entry("vnp_CreateDate", THOI_GIAN.format(don.getCreatedAt())),
                Map.entry("vnp_ExpireDate", THOI_GIAN.format(hetHan))
        ));
        String query = chuanHoa(thamSo);
        return CONG_THANH_TOAN + "?" + query + "&vnp_SecureHash=" + ky(query);
    }

    @Transactional
    public PhanHoiIpn xuLyIpn(Map<String, String[]> duLieu) {
        var thamSo = xacMinh(duLieu);
        if (thamSo.isEmpty()) return new PhanHoiIpn("97", "Invalid signature");
        var thongTin = thamSo.get();
        var don = timId(thongTin).flatMap(donHangRepository::findByIdWithLock).orElse(null);
        if (don == null || !"VNPAY".equals(don.getPhuongThucThanhToan())) {
            return new PhanHoiIpn("01", "Order not found");
        }
        if (!soTienVnPay(don).equals(thongTin.get("vnp_Amount"))) {
            return new PhanHoiIpn("04", "Invalid amount");
        }
        if ("DA_THANH_TOAN".equals(don.getTrangThaiThanhToan())) {
            return new PhanHoiIpn("02", "Order already confirmed");
        }

        boolean thanhCong = "00".equals(thongTin.get("vnp_ResponseCode"))
                && "00".equals(thongTin.get("vnp_TransactionStatus"));
        if (thanhCong) {
            String maGiaoDich = thongTin.get("vnp_TransactionNo");
            if (maGiaoDich == null || !maGiaoDich.matches("[0-9]{1,32}")) {
                return new PhanHoiIpn("99", "Invalid transaction number");
            }
            don.setTrangThaiVnpay("DA_THANH_TOAN");
            don.setMaGiaoDichVnpay(maGiaoDich);
        } else {
            don.setTrangThaiVnpay("THAT_BAI");
        }
        don.setUpdatedAt(OffsetDateTime.now());
        donHangRepository.save(don);
        return new PhanHoiIpn("00", "Confirm success");
    }

    @Transactional(readOnly = true)
    public URI chuyenVeCuaHang(Map<String, String[]> duLieu) {
        var url = UriComponentsBuilder.fromUriString(trangTraCuu);
        var don = xacMinh(duLieu).flatMap(this::timId).flatMap(donHangRepository::findById)
                .filter(d -> "VNPAY".equals(d.getPhuongThucThanhToan()));
        if (don.isPresent()) {
            url.queryParam("thanhToan", "vnpay").queryParam("maDonHang", don.get().getMaDonHang());
        }
        return url.build().encode().toUri();
    }

    private Optional<Map<String, String>> xacMinh(Map<String, String[]> duLieu) {
        if (!khaDung()) return Optional.empty();
        Map<String, String> thamSo = new TreeMap<>();
        for (var muc : duLieu.entrySet()) {
            if (!muc.getKey().startsWith("vnp_")) continue;
            if (muc.getValue().length != 1) return Optional.empty();
            thamSo.put(muc.getKey(), muc.getValue()[0]);
        }
        String chuKy = thamSo.remove("vnp_SecureHash");
        thamSo.remove("vnp_SecureHashType");
        if (chuKy == null || !chuKy.matches("[0-9a-fA-F]{128}") || !maMerchant.equals(thamSo.get("vnp_TmnCode"))) {
            return Optional.empty();
        }
        byte[] chuKyNhan = HexFormat.of().parseHex(chuKy);
        byte[] chuKyTinh = HexFormat.of().parseHex(ky(chuanHoa(thamSo)));
        return MessageDigest.isEqual(chuKyNhan, chuKyTinh) ? Optional.of(thamSo) : Optional.empty();
    }

    private Optional<Long> timId(Map<String, String> thamSo) {
        String ma = thamSo.get("vnp_TxnRef");
        if (ma == null || !ma.matches("NDL[0-9]{1,19}")) return Optional.empty();
        try {
            return Optional.of(Long.parseLong(ma.substring(3)));
        } catch (NumberFormatException loi) {
            return Optional.empty();
        }
    }

    private static String soTienVnPay(DonHangEntity don) {
        return don.getTongCod().multiply(BigDecimal.valueOf(100)).toBigIntegerExact().toString();
    }

    private static String chuanHoa(Map<String, String> thamSo) {
        return new TreeMap<>(thamSo).entrySet().stream()
                .filter(muc -> !muc.getValue().isEmpty())
                .map(muc -> URLEncoder.encode(muc.getKey(), StandardCharsets.UTF_8)
                        + "=" + URLEncoder.encode(muc.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }

    private String ky(String noiDung) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(khoaKy.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            return HexFormat.of().formatHex(mac.doFinal(noiDung.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException loi) {
            throw new IllegalStateException("Không tạo được chữ ký thanh toán", loi);
        }
    }

    public record PhanHoiIpn(
            @com.fasterxml.jackson.annotation.JsonProperty("RspCode") String rspCode,
            @com.fasterxml.jackson.annotation.JsonProperty("Message") String message
    ) {}
}
