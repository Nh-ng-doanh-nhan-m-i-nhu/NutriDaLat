package vn.nutridalat.backend.service;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import vn.nutridalat.backend.entity.DonHangEntity;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VietQrServiceTest {

    @Test
    void payloadChuaTaiKhoanSoTienNoiDungVaCrc() {
        String payload = VietQrService.taoPayload(NganHangVietQr.TCB, "0123456789012", "79000", "NDLTEST001");

        assertTrue(payload.startsWith("00020101021238"));
        assertTrue(payload.contains("0010A00000072701270006970407011301234567890120208QRIBFTTA"));
        assertTrue(payload.contains("53037045405790005802VN62140810NDLTEST0016304"));
        assertEquals(VietQrService.crc16(payload.substring(0, payload.length() - 4)),
                payload.substring(payload.length() - 4));
        assertEquals("29B1", VietQrService.crc16("123456789"));
    }

    @Test
    void checkoutChiHienVietQrKhiCoCauHinhHopLe() {
        var env = new MockEnvironment();
        env.setActiveProfiles("prod");
        var thieuCauHinh = new VietQrService("", "", "TCB", true, false, env);
        assertTrue(new ThanhToanOnlineService(null, null, thieuCauHinh, null, List.of()).danhSach().isEmpty());

        var chuaBat = new VietQrService("0123456789012", "TAI KHOAN KIEM THU", "TCB", false, false, env);
        assertFalse(chuaBat.khaDungChoCheckout());

        var chuaDoiSoat = new VietQrService("0123456789012", "CHU TAI KHOAN THU", "MB", false, true, env);
        assertFalse(chuaDoiSoat.khaDungChoCheckout());
        chuaDoiSoat.capNhatKetNoiSePay(true);
        assertTrue(chuaDoiSoat.khaDungChoCheckout());
        chuaDoiSoat.capNhatKetNoiSePay(false);
        assertFalse(chuaDoiSoat.khaDungChoCheckout());

        env.setActiveProfiles("test");
        var vietQr = new VietQrService("0123456789012", "CHU TAI KHOAN THU", "TCB", false, true, env);
        var cacKenh = new ThanhToanOnlineService(null, null, vietQr, null, List.of()).danhSach();
        assertEquals(List.of(new ThanhToanOnlineService.LuaChon("VIETQR", "Chuyển khoản qua VietQR", false)), cacKenh);

        var don = new DonHangEntity();
        don.setMaDonHang("NDL-TEST-002");
        don.setPhuongThucThanhToan("VIETQR");
        don.setTongCod(BigDecimal.valueOf(79_000));
        vietQr.ganTaiKhoanNhan(don, don.getTongCod());
        var qr = vietQr.taoQr(don);
        assertEquals("Quà tặng và đặc sản NutriDaLat", qr.thuongHieu());
        assertEquals("CHU TAI KHOAN THU", qr.tenChuTaiKhoan());
    }

    @Test
    void qrMoPhongChiChuaVanBanVaBiChanKhiTatCheDo() throws Exception {
        var env = new MockEnvironment();
        env.setActiveProfiles("local");
        var don = new DonHangEntity();
        don.setMaDonHang("NDL-TEST-001");
        don.setTongCod(BigDecimal.valueOf(79_000));
        don.setPhuongThucThanhToan("VIETQR");
        new VietQrService("", "", "TCB", true, false, env).ganTaiKhoanNhan(don, don.getTongCod());

        var daTat = new VietQrService("", "", "MB", false, false, env);
        var loi = assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> daTat.taoQr(don));
        assertEquals(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE, loi.getStatusCode());
        assertTrue(daTat.laDonMoPhong(don));
        assertFalse(daTat.khaDungChoCheckout());
        var ketQua = new VietQrService("", "", "TCB", true, false, env).taoQr(don);

        assertTrue(ketQua.moPhong());
        assertNull(ketQua.soTaiKhoan());
        assertEquals(don.getTongCod(), ketQua.soTien());
        String prefix = "data:image/png;base64,";
        assertTrue(ketQua.anhQr().startsWith(prefix));
        var anh = ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(ketQua.anhQr().substring(prefix.length()))));
        int rong = anh.getWidth();
        int cao = anh.getHeight();
        int[] mau = anh.getRGB(0, 0, rong, cao, null, 0, rong);
        var ma = new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(new RGBLuminanceSource(rong, cao, mau))));
        assertEquals("NUTRIDALAT-DEMO:NDLTEST001", ma.getText());
    }

    @Test
    void maRiengDuocEncodeDungTrongQrVndVaKhongDoiKhiTaoLai() throws Exception {
        var env = new MockEnvironment();
        env.setActiveProfiles("test");
        var mb = new VietQrService("0123456789012", "CHU TAI KHOAN THU", "MB", false, true, env);
        var don = new DonHangEntity();
        don.setPhuongThucThanhToan("VIETQR");
        don.setMaDonHang("NDL-261219-23456");
        don.setTongCod(new BigDecimal("79000"));
        mb.ganTaiKhoanNhan(don, don.getTongCod());
        String ma = MaThanhToanVietQr.sinh(new java.security.SecureRandom());
        don.khoiTaoVietqrIntent(ma, don.getTongCod(), java.time.OffsetDateTime.now());
        var qr = mb.taoQr(don);
        assertEquals(25, ma.length());
        assertEquals(ma, qr.noiDungChuyenKhoan());
        assertEquals(ma, mb.taoQr(don).noiDungChuyenKhoan());
        assertThrows(IllegalStateException.class,
                () -> don.khoiTaoVietqrIntent("NDLP" + "B".repeat(21), don.getTongCod(), java.time.OffsetDateTime.now()));
        var anh = ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(qr.anhQr().substring("data:image/png;base64,".length()))));
        int w = anh.getWidth(), h = anh.getHeight();
        var decoded = new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(
                new RGBLuminanceSource(w, h, anh.getRGB(0, 0, w, h, null, 0, w))))).getText();
        assertEquals(VietQrService.taoPayload(NganHangVietQr.MB, "0123456789012", "79000", ma), decoded);
        assertTrue(decoded.contains("5303704"));
        var cacMa = new java.util.HashSet<String>();
        var random = new java.security.SecureRandom();
        for (int i = 0; i < 100; i++) {
            String moi = MaThanhToanVietQr.sinh(random);
            assertTrue(MaThanhToanVietQr.laMaMoi(moi));
            assertTrue(cacMa.add(moi));
        }
    }
    @Test
    void doiCauHinhSangMbKhongDoiNganHangCuaDonCu() {
        var env = new MockEnvironment();
        env.setActiveProfiles("test");
        var mb = new VietQrService("0123456789012", "CHU TAI KHOAN THU", "MB", false, true, env);
        var moi = new DonHangEntity();
        moi.setPhuongThucThanhToan("VIETQR");
        moi.setMaDonHang("NDL-261219-23456");
        moi.setTongCod(new BigDecimal("79000"));
        mb.ganTaiKhoanNhan(moi, moi.getTongCod());
        assertEquals("MB", moi.getVietqrNganHang());
        assertEquals("MB Bank", mb.taoQr(moi).nganHang());
        assertTrue(VietQrService.taoPayload(NganHangVietQr.MB, "0123456789012", "79000", "NDL26121923456").contains("970422"));
        assertTrue(mb.nhanTienThatVao(moi, "MBBank", "0123456789012"));
        assertFalse(mb.nhanTienThatVao(moi, "ACB", "0123456789012"));
        moi.setVietqrNganHang(null); // Đơn cũ vẫn giữ ngân hàng đã dùng trước khi hỗ trợ nhiều ngân hàng.
        assertEquals("Techcombank", mb.taoQr(moi).nganHang());
        assertFalse(mb.nhanTienThatVao(moi, "MBBank", "0123456789012"));
    }
}
