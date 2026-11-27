package vn.nutridalat.backend.service;

import org.junit.jupiter.api.Test;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.repository.DonHangRepository;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VnPayServiceTest {
    private static final String KHOA_THU = "test-only-vnpay";
    private final DonHangRepository kho = mock(DonHangRepository.class);
    private final VnPayService service = new VnPayService(kho, "TEST0001", KHOA_THU,
            "http://127.0.0.1:1573/api/v1/cong-khai/thanh-toan/vnpay/return",
            "http://127.0.0.1:1573/tra-cuu-don-hang");

    @Test
    void khoiTaoUrlDungSoTienVaCongSandbox() {
        var url = URI.create(service.taoUrl(taoDon(), "127.0.0.1"));
        assertEquals("sandbox.vnpayment.vn", url.getHost());
        assertTrue(url.getQuery().contains("vnp_Amount=10000000"));
        assertTrue(url.getQuery().contains("vnp_TxnRef=NDL17"));
        assertTrue(url.getQuery().contains("vnp_SecureHash="));
    }

    @Test
    void ipnXacNhanMotLanSauKhiKiemTraChuKyVaSoTien() throws Exception {
        var don = taoDon();
        when(kho.findByIdWithLock(17L)).thenReturn(Optional.of(don));

        var saiChuKy = phanHoiDaKy("10000000");
        saiChuKy.put("vnp_Amount", new String[]{"100"});
        assertEquals("97", service.xuLyIpn(saiChuKy).rspCode());
        assertEquals("04", service.xuLyIpn(phanHoiDaKy("100")).rspCode());
        assertEquals("CHO_THANH_TOAN", don.getTrangThaiThanhToan());

        assertEquals("00", service.xuLyIpn(phanHoiDaKy("10000000")).rspCode());
        assertEquals("DA_THANH_TOAN", don.getTrangThaiThanhToan());
        assertEquals("02", service.xuLyIpn(phanHoiDaKy("10000000")).rspCode());
        verify(kho, times(1)).save(don);
    }

    @Test
    void quayVeCuaHangChiDocTrangThaiDon() throws Exception {
        var don = taoDon();
        when(kho.findById(17L)).thenReturn(Optional.of(don));
        var url = service.chuyenVeCuaHang(phanHoiDaKy("10000000"));
        assertTrue(url.getQuery().contains("maDonHang=NDL-TEST-17"));
        assertEquals("CHO_THANH_TOAN", don.getTrangThaiThanhToan());
        verify(kho, never()).save(any());
    }

    private DonHangEntity taoDon() {
        var don = new DonHangEntity();
        don.setId(17L);
        don.setMaDonHang("NDL-TEST-17");
        don.setTrangThai("CHO_XAC_NHAN");
        don.setPhuongThucThanhToan("VNPAY");
        don.setTrangThaiVnpay("CHO_THANH_TOAN");
        don.setTongCod(BigDecimal.valueOf(100_000));
        return don;
    }

    private Map<String, String[]> phanHoiDaKy(String soTien) throws Exception {
        String query = "vnp_Amount=" + soTien + "&vnp_ResponseCode=00&vnp_TmnCode=TEST0001"
                + "&vnp_TransactionNo=8123456&vnp_TransactionStatus=00&vnp_TxnRef=NDL17";
        Mac mac = Mac.getInstance("HmacSHA512");
        mac.init(new SecretKeySpec(KHOA_THU.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
        var thamSo = new HashMap<String, String[]>();
        for (String pair : query.split("&")) {
            var tach = pair.split("=", 2);
            thamSo.put(tach[0], new String[]{tach[1]});
        }
        thamSo.put("vnp_SecureHash",
                new String[]{HexFormat.of().formatHex(mac.doFinal(query.getBytes(StandardCharsets.UTF_8)))});
        return thamSo;
    }
}
