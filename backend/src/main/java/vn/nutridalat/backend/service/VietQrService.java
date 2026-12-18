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
    private static final String TCB_BIN = "970407";
    private static final BigDecimal GIOI_HAN_CHUYEN_NHANH = BigDecimal.valueOf(500_000_000);

    private static final String TAI_KHOAN_MO_PHONG = "000000";
    private static final String TEN_MO_PHONG = "NUTRIDALAT DEMO";

    private final String soTaiKhoan;
    private final String tenTaiKhoan;
    private final boolean moPhong;
    private final boolean batNhanTienThat;

    public VietQrService(@Value("${nutridalat.vietqr.account-no:}") String soTaiKhoan,
                         @Value("${nutridalat.vietqr.account-name:}") String tenTaiKhoan,
                         @Value("${nutridalat.vietqr.demo-enabled:false}") boolean batMoPhong,
                         @Value("${nutridalat.vietqr.live-enabled:false}") boolean batNhanTienThat,
                         Environment environment) {
        this.soTaiKhoan = soTaiKhoan.trim();
        this.tenTaiKhoan = tenTaiKhoan.trim();
        this.batNhanTienThat = batNhanTienThat;
        this.moPhong = batMoPhong && environment.acceptsProfiles(Profiles.of("local & !prod & !production"));
    }

    public boolean khaDung() {
        return moPhong || (batNhanTienThat && soTaiKhoan.matches("[0-9]{6,19}") && !tenTaiKhoan.isEmpty() && tenTaiKhoan.length() <= 180);
    }

    public boolean khaDungChoCheckout() {
        return khaDung();
    }

    public boolean cheDoMoPhong() {
        return moPhong;
    }

    public boolean laDonMoPhong(DonHangEntity don) {
        return "VIETQR".equals(don.getPhuongThucThanhToan())
                && TAI_KHOAN_MO_PHONG.equals(don.getVietqrSoTaiKhoan())
                && TEN_MO_PHONG.equals(don.getVietqrTenTaiKhoan());
    }

    public void ganTaiKhoanNhan(DonHangEntity don, BigDecimal soTien) {
        if (!khaDung()) {
            throw new IllegalArgumentException("VietQR hiện chưa sẵn sàng.");
        }
        if (soTien.signum() <= 0 || soTien.compareTo(GIOI_HAN_CHUYEN_NHANH) >= 0) {
            throw new IllegalArgumentException("Tổng tiền nằm ngoài hạn mức chuyển nhanh VietQR.");
        }
        don.setVietqrSoTaiKhoan(moPhong ? TAI_KHOAN_MO_PHONG : soTaiKhoan);
        don.setVietqrTenTaiKhoan(moPhong ? TEN_MO_PHONG : tenTaiKhoan);
    }

    public VietQrResponse taoQr(DonHangEntity don) {
        String noiDung = don.getMaDonHang().replace("-", "");
        if (laDonMoPhong(don)) {
            // Dữ liệu văn bản cho demo, không chứa thông tin định tuyến ngân hàng.
            String anh = "data:image/png;base64," + veQr("NUTRIDALAT-DEMO:" + noiDung);
            return new VietQrResponse(THUONG_HIEU, null, null, null, don.getTongCod(), noiDung, anh, true);
        }

        String soTien = don.getTongCod().toBigIntegerExact().toString();
        String taiKhoan = don.getVietqrSoTaiKhoan();
        String duLieu = taoPayload(taiKhoan, soTien, noiDung);
        return new VietQrResponse(THUONG_HIEU, "Techcombank", taiKhoan, don.getVietqrTenTaiKhoan(),
                don.getTongCod(), noiDung, "data:image/png;base64," + veQr(duLieu), false);
    }

    static String taoPayload(String taiKhoan, String soTien, String noiDung) {
        String thongTinNganHang = tlv("00", TCB_BIN) + tlv("01", taiKhoan);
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
