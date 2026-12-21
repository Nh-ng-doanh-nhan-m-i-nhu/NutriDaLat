package vn.nutridalat.backend.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;
import vn.nutridalat.backend.dto.donhang.VietQrResponse;
import vn.nutridalat.backend.entity.DonHangEntity;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class VietQrService {

    private static final String THUONG_HIEU = "Quà tặng và đặc sản NutriDaLat";
    private static final BigDecimal GIOI_HAN_CHUYEN_NHANH = BigDecimal.valueOf(500_000_000);

    private static final String TAI_KHOAN_MO_PHONG = "000000";
    private static final String TEN_MO_PHONG = "NUTRIDALAT DEMO";

    private final String soTaiKhoan;
    private final String tenTaiKhoan;
    private final NganHangVietQr nganHangCauHinh;
    private final boolean moPhong;
    private final boolean batNhanTienThat;
    private final boolean moiTruongKiemThu;
    private volatile java.time.Instant lanDocThanhCong;

    public VietQrService(@Value("${nutridalat.vietqr.account-no:}") String soTaiKhoan,
                         @Value("${nutridalat.vietqr.account-name:}") String tenTaiKhoan,
                         @Value("${nutridalat.vietqr.bank-code:TCB}") String maNganHang,
                         @Value("${nutridalat.vietqr.demo-enabled:false}") boolean batMoPhong,
                         @Value("${nutridalat.vietqr.live-enabled:false}") boolean batNhanTienThat,
                         Environment environment) {
        this.soTaiKhoan = soTaiKhoan.trim();
        this.tenTaiKhoan = tenTaiKhoan.trim();
        this.nganHangCauHinh = NganHangVietQr.tuMa(maNganHang);
        this.batNhanTienThat = batNhanTienThat;
        this.moiTruongKiemThu = environment.acceptsProfiles(Profiles.of("test & !local & !prod & !production"));
        this.moPhong = batMoPhong && environment.acceptsProfiles(Profiles.of("local & !prod & !production"));
    }

    public boolean khaDung() {
        return moPhong || (batNhanTienThat && nganHangCauHinh != null && soTaiKhoan.matches("[0-9]{6,19}") && !tenTaiKhoan.isEmpty() && tenTaiKhoan.length() <= 180);
    }

    public boolean khaDungChoCheckout() {
        return moPhong || (khaDung() && (moiTruongKiemThu
                || nganHangCauHinh == NganHangVietQr.MB && lanDocThanhCong != null
                && lanDocThanhCong.isAfter(java.time.Instant.now().minusSeconds(180))));
    }

    void capNhatKetNoiSePay(boolean thanhCong) {
        lanDocThanhCong = thanhCong ? java.time.Instant.now() : null;
    }

    public boolean cheDoMoPhong() {
        return moPhong;
    }

    public boolean nhanTienThatVao(DonHangEntity don, String gateway, String taiKhoan) {
        var nganHangGui = NganHangVietQr.tuMa(gateway);
        return khaDung() && !moPhong && nganHangGui != null && nganHangGui.hoTroSePay()
                && nganHangGui == nganHangCauHinh && nganHangGui == nganHangCuaDon(don)
                && soTaiKhoan.equals(taiKhoan) && soTaiKhoan.equals(don.getVietqrSoTaiKhoan());
    }

    private NganHangVietQr nganHangCuaDon(DonHangEntity don) {
        if (don.getVietqrNganHang() == null) return NganHangVietQr.TCB;
        var nganHang = NganHangVietQr.tuMa(don.getVietqrNganHang());
        if (nganHang == null) throw new IllegalStateException("Ngân hàng của đơn không hợp lệ.");
        return nganHang;
    }

    public boolean laDonMoPhong(DonHangEntity don) {
        return "VIETQR".equals(don.getPhuongThucThanhToan())
                && TAI_KHOAN_MO_PHONG.equals(don.getVietqrSoTaiKhoan())
                && TEN_MO_PHONG.equals(don.getVietqrTenTaiKhoan());
    }

    public void ganTaiKhoanNhan(DonHangEntity don, BigDecimal soTien) {
        if (!khaDungChoCheckout()) {
            throw new IllegalArgumentException("VietQR hiện chưa sẵn sàng.");
        }
        if (soTien.signum() <= 0 || soTien.compareTo(GIOI_HAN_CHUYEN_NHANH) >= 0) {
            throw new IllegalArgumentException("Tổng tiền nằm ngoài hạn mức chuyển nhanh VietQR.");
        }
        don.setVietqrNganHang(moPhong ? null : nganHangCauHinh.name());
        don.setVietqrSoTaiKhoan(moPhong ? TAI_KHOAN_MO_PHONG : soTaiKhoan);
        don.setVietqrTenTaiKhoan(moPhong ? TEN_MO_PHONG : tenTaiKhoan);
    }

    public VietQrResponse taoQr(DonHangEntity don) {
        String noiDung = don.getVietqrMaThanhToan() != null
                ? don.getVietqrMaThanhToan() : don.getMaDonHang().replace("-", "");
        if (laDonMoPhong(don)) {
            if (!moPhong) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                        "Đơn thử cũ không còn được phép thanh toán bằng VietQR.");
            }
            // Dữ liệu văn bản cho demo, không chứa thông tin định tuyến ngân hàng.
            String anh = "data:image/png;base64," + veQr("NUTRIDALAT-DEMO:" + noiDung);
            return new VietQrResponse(THUONG_HIEU, null, null, null, don.getTongCod(), noiDung, anh, true);
        }

        if (!moiTruongKiemThu && (!khaDungChoCheckout() || moPhong
                || nganHangCuaDon(don) != nganHangCauHinh
                || !soTaiKhoan.equals(don.getVietqrSoTaiKhoan()))) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                    "Chưa kết nối được dịch vụ đối soát của tài khoản nhận tiền. Vui lòng kiểm tra lại sau.");
        }
        BigDecimal soTienYeuCau = don.getTongCod();
        if (don.getVietqrMaThanhToan() != null) {
            if (!MaThanhToanVietQr.laMaMoi(don.getVietqrMaThanhToan()) || don.getVietqrPhatHanhAt() == null
                    || !"VND".equals(don.getVietqrTienTe()) || don.getVietqrSoTienYeuCau() == null
                    || don.getVietqrSoTienYeuCau().compareTo(soTienYeuCau) != 0) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.CONFLICT, "Thông tin yêu cầu thanh toán của đơn không hợp lệ.");
            }
            soTienYeuCau = don.getVietqrSoTienYeuCau();
        }
        String soTien = soTienYeuCau.toBigIntegerExact().toString();
        String taiKhoan = don.getVietqrSoTaiKhoan();
        var nganHang = nganHangCuaDon(don);
        String duLieu = taoPayload(nganHang, taiKhoan, soTien, noiDung);
        return new VietQrResponse(THUONG_HIEU, nganHang.ten, taiKhoan, don.getVietqrTenTaiKhoan(),
                soTienYeuCau, noiDung, "data:image/png;base64," + veQr(duLieu), false);
    }

    static String taoPayload(NganHangVietQr nganHang, String taiKhoan, String soTien, String noiDung) {
        String thongTinNganHang = tlv("00", nganHang.bin) + tlv("01", taiKhoan);
        String nguoiNhan = tlv("00", "A000000727") + tlv("01", thongTinNganHang) + tlv("02", "QRIBFTTA");
        String payload = tlv("00", "01") + tlv("01", "12") + tlv("38", nguoiNhan)
                + tlv("53", "704") + tlv("54", soTien) + tlv("58", "VN")
                + tlv("62", tlv("08", noiDung)) + "6304";
        return payload + crc16(payload);
    }

    private static String tlv(String id, String giaTri) {
        return id + String.format(Locale.ROOT, "%02d", giaTri.length()) + giaTri;
    }

    static String crc16(String payload) {
        int crc = 0xffff;
        for (byte value : payload.getBytes(StandardCharsets.US_ASCII)) {
            crc ^= (value & 0xff) << 8;
            for (int i = 0; i < 8; i++) {
                crc = ((crc << 1) ^ ((crc & 0x8000) != 0 ? 0x1021 : 0)) & 0xffff;
            }
        }
        return HexFormat.of().withUpperCase().toHexDigits((char) crc);
    }

    private static String veQr(String duLieu) {
        try {
            var matrix = new QRCodeWriter().encode(duLieu, BarcodeFormat.QR_CODE, 320, 320);
            var anh = new BufferedImage(matrix.getWidth(), matrix.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
            for (int y = 0; y < matrix.getHeight(); y++) {
                for (int x = 0; x < matrix.getWidth(); x++) {
                    anh.setRGB(x, y, matrix.get(x, y) ? 0xff000000 : 0xffffffff);
                }
            }
            var out = new ByteArrayOutputStream();
            ImageIO.write(anh, "png", out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (WriterException | IOException loi) {
            throw new IllegalStateException("Không thể tạo mã VietQR.", loi);
        }
    }
}
