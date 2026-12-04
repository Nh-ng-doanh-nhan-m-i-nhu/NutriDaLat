package vn.nutridalat.backend.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import vn.nutridalat.backend.dto.khachhang.NhanDonHangCuRequest;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.entity.QuyenTruyCapDonHangEntity;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;
import vn.nutridalat.backend.repository.DonHangRepository;
import vn.nutridalat.backend.repository.QuyenTruyCapDonHangRepository;
import vn.nutridalat.backend.repository.TaiKhoanKhachHangRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class NhanDonHangCuIntegrationTest {
    @Autowired private NhanDonHangCuService nhanDonHangCuService;
    @Autowired private TaiKhoanKhachHangRepository taiKhoanRepository;
    @Autowired private DonHangRepository donHangRepository;
    @Autowired private QuyenTruyCapDonHangRepository quyenTruyCapRepository;

    @Test
    void nhanDonCuCanBillDungVaSoDienThoaiDaXacMinh() throws Exception {
        DuLieuNhanDon duLieu = taoDuLieu("0912345678", "0901234567");

        assertThrows(AccessDeniedException.class, () -> nhanDonHangCuService.nhanDon(
                duLieu.taiKhoan().getId(), new NhanDonHangCuRequest(duLieu.don().getMaDonHang(), "bill-sai")));
        assertThrows(AccessDeniedException.class, () -> nhanDonHangCuService.nhanDon(
                duLieu.taiKhoan().getId(), new NhanDonHangCuRequest("NDL-SAI-MA", duLieu.tokenBill())));
        assertThrows(AccessDeniedException.class, () -> nhanDonHangCuService.nhanDon(
                duLieu.taiKhoan().getId(), new NhanDonHangCuRequest(duLieu.don().getMaDonHang(), duLieu.tokenBill())));

        assertNull(donHangRepository.findById(duLieu.don().getId()).orElseThrow().getTaiKhoanKhachHang());
    }

    @Test
    void haiYeuCauDongThoiCuaCungKhachChiNhanDonMotLan() throws Exception {
        DuLieuNhanDon duLieu = taoDuLieu("0901234567", "0901234567");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch batDau = new CountDownLatch(1);
        try {
            var lanMot = executor.submit(() -> {
                batDau.await();
                nhanDonHangCuService.nhanDon(duLieu.taiKhoan().getId(), duLieu.request());
                return null;
            });
            var lanHai = executor.submit(() -> {
                batDau.await();
                nhanDonHangCuService.nhanDon(duLieu.taiKhoan().getId(), duLieu.request());
                return null;
            });

            batDau.countDown();
            lanMot.get(10, TimeUnit.SECONDS);
            lanHai.get(10, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        DonHangEntity donSauKhiNhan = donHangRepository.findById(duLieu.don().getId()).orElseThrow();
        assertEquals(duLieu.taiKhoan().getId(), donSauKhiNhan.getTaiKhoanKhachHang().getId());

        // Gửi lại sau khi đã nhận là an toàn và không đổi chủ đơn.
        nhanDonHangCuService.nhanDon(duLieu.taiKhoan().getId(), duLieu.request());
        assertEquals(duLieu.taiKhoan().getId(), donHangRepository.findById(duLieu.don().getId())
                .orElseThrow().getTaiKhoanKhachHang().getId());
    }

    private DuLieuNhanDon taoDuLieu(String soDienThoaiTaiKhoan, String soDienThoaiDon) throws Exception {
        String idNgauNhien = UUID.randomUUID().toString();
        TaiKhoanKhachHangEntity taiKhoan = new TaiKhoanKhachHangEntity();
        taiKhoan.setEmail("nhan-don-cu-" + idNgauNhien + "@example.test");
        taiKhoan.setSoDienThoai(soDienThoaiTaiKhoan);
        taiKhoan.setSoDienThoaiDaXacMinhAt(OffsetDateTime.now());
        taiKhoan.setMatKhauHash("hash-test");
        taiKhoan.setHoTen("Khách thử nhận đơn");
        taiKhoan = taiKhoanRepository.saveAndFlush(taiKhoan);

        DonHangEntity don = new DonHangEntity();
        don.setMaDonHang("NDL-" + idNgauNhien.substring(0, 12));
        don.setKhoaIdempotency(idNgauNhien);
        don.setHashYeuCau("hash-" + idNgauNhien);
        don.setTrangThai("CHO_XAC_NHAN");
        don.setHoTenNguoiNhan("Người nhận thử");
        don.setSoDienThoai(soDienThoaiDon);
        don.setTinhThanhId(1L);
        don.setPhuongXaId(1L);
        don.setTenTinhSnapshot("Tỉnh thử");
        don.setTenPhuongXaSnapshot("Xã thử");
        don.setDiaChiChiTiet("Địa chỉ thử");
        don.setBangPhiVanChuyenId(1L);
        don.setLoaiQuyTacPhi("FALLBACK_ZONE");
        don.setNguonKhoangCach("FALLBACK");
        don.setPhuongThucTinhPhi("FALLBACK_ZONE");
        don.setKhuVucVanChuyenSnapshot("TEST");
        don.setTienHang(BigDecimal.valueOf(10000));
        don.setTienGiamGia(BigDecimal.ZERO);
        don.setPhiVanChuyen(BigDecimal.ZERO);
        don.setTongCod(BigDecimal.valueOf(10000));
        don.setPhuongThucThanhToan("COD");
        don.setSoNgayGiaoMin((short) 1);
        don.setSoNgayGiaoMax((short) 2);
        don = donHangRepository.saveAndFlush(don);

        String tokenBill = "bill-" + idNgauNhien;
        QuyenTruyCapDonHangEntity quyen = new QuyenTruyCapDonHangEntity();
        quyen.setDonHangId(don.getId());
        quyen.setMucDich("XEM_DON");
        quyen.setTokenHash(sha256(tokenBill));
        quyen.setExpiresAt(OffsetDateTime.now().plusMinutes(5));
        quyenTruyCapRepository.saveAndFlush(quyen);

        return new DuLieuNhanDon(taiKhoan, don, tokenBill,
                new NhanDonHangCuRequest(don.getMaDonHang(), tokenBill));
    }

    private String sha256(String value) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8)));
    }

    private record DuLieuNhanDon(TaiKhoanKhachHangEntity taiKhoan,
                                 DonHangEntity don,
                                 String tokenBill,
                                 NhanDonHangCuRequest request) {}
}
