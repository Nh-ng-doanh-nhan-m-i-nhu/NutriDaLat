package vn.nutridalat.backend.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.repository.DonHangRepository;

@Service
public class ThanhToanOnlineService {
    private final DonHangService donHangService;
    private final DonHangRepository donHangRepository;
    private final VietQrService vietQr;
    private final ZaloPayClient zaloPay;
    private final List<CongThanhToan> cacCong;

    public ThanhToanOnlineService(DonHangService donHangService, DonHangRepository donHangRepository,
                                  VietQrService vietQr, ZaloPayClient zaloPay, List<CongThanhToan> cacCong) {
        this.donHangService = donHangService;
        this.donHangRepository = donHangRepository;
        this.vietQr = vietQr;
        this.zaloPay = zaloPay;
        this.cacCong = List.copyOf(cacCong);
    }

    public List<LuaChon> danhSach() {
        if (!vietQr.khaDungChoCheckout()) return List.of();
        boolean demo = vietQr.cheDoMoPhong();
        return List.of(new LuaChon("VIETQR", demo ? "VietQR thử nghiệm" : "Chuyển khoản qua VietQR", demo));
    }

    public List<TrangThaiCong> trangThaiCauHinh() {
        boolean demo = vietQr.cheDoMoPhong();
        boolean khaDung = vietQr.khaDungChoCheckout();
        return List.of(new TrangThaiCong("VIETQR", demo ? "THU_NGHIEM" : khaDung ? "THU_CONG" : "TAT", khaDung,
                demo ? "QR thử nghiệm, không chứa thông tin chuyển tiền. Chỉ đối soát dữ liệu mẫu."
                     : khaDung ? "Đối soát bằng số tiền thực nhận và mã giao dịch ngân hàng."
                     : "Cần cấu hình tài khoản nhận VietQR đã xác minh."));
    }

    @Transactional(readOnly = true)
    public PhienThanhToan docPhien(String token, Long khachId) {
        Long id = donHangService.layIdDonCoQuyenThanhToan(token, khachId);
        DonHangEntity don = donHangRepository.findById(id)
                .filter(d -> d.getThanhToanMaPhien() != null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Đơn không dùng cổng thanh toán."));
        String trangThai = don.getTrangThaiThanhToan();
        boolean conMo = "CHO_XAC_NHAN".equals(don.getTrangThai()) && "CHO_THANH_TOAN".equals(trangThai);
        boolean hetHan = daHetHan(don);
        if (conMo && hetHan) trangThai = "HET_HAN";
        boolean khaDung = cacCong.stream().anyMatch(c -> c.ma().equals(don.getPhuongThucThanhToan())
                && c.khaDung() && !c.cheDoThuNghiem());
        return new PhienThanhToan(trangThai, don.getTongCod(), don.getMaDonHang(),
                conMo && !hetHan && khaDung ? don.getThanhToanLienKet() : null,
                don.getThanhToanHetHanAt(), conMo && !hetHan && khaDung, conMo && khaDung);
    }

    @Transactional
    public String taoLienKet(String token, Long khachId) {
        DonHangEntity don = layDonCoQuyen(token, khachId);
        if (!"CHO_XAC_NHAN".equals(don.getTrangThai()) || !"CHO_THANH_TOAN".equals(don.getTrangThaiThanhToan())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn này hiện không chờ thanh toán.");
        }
        if (daHetHan(don)) throw new ResponseStatusException(HttpStatus.GONE, "Phiên thanh toán đã hết hạn.");
        CongThanhToan cong = layCong(don);
        if (cong.cheDoThuNghiem()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Cổng thử nghiệm không mở cho đơn hàng.");
        if (don.getThanhToanLienKet() == null) {
            OffsetDateTime hetHan = don.getCreatedAt().plusSeconds(ZaloPayClient.THOI_HAN_GIAY);
            don.setThanhToanLienKet(cong.taoLienKet(don));
            don.setThanhToanHetHanAt(hetHan);
        }
        return don.getThanhToanLienKet();
    }

    @Transactional
    public String doiSoat(String token, Long khachId) {
        DonHangEntity don = layDonCoQuyen(token, khachId);
        if ("CHO_THANH_TOAN".equals(don.getTrangThaiThanhToan()) && don.getThanhToanMaPhien() != null
                && "CHO_XAC_NHAN".equals(don.getTrangThai())) {
            var ketQua = layCong(don).doiSoat(don);
            if (don.getThanhToanLienKet() != null || ketQua.trangThai() == CongThanhToan.TrangThai.DA_THANH_TOAN) {
                ghiNhan(don, ketQua);
            }
        }
        return don.getTrangThaiThanhToan();
    }

    @Transactional
    public void nhanThongBaoZaloPay(String data, String mac, int loai) {
        var thongBao = zaloPay.docThongBao(data, mac, loai);
        DonHangEntity don = donHangRepository.findByThanhToanMaPhienWithLock(thongBao.maPhien())
                .filter(d -> zaloPay.ma().equals(d.getPhuongThucThanhToan()))
                .orElseThrow(() -> new IllegalArgumentException("Phiên thanh toán không tồn tại."));
        ghiNhan(don, thongBao.ketQua());
    }

    private DonHangEntity layDonCoQuyen(String token, Long khachId) {
        Long id = donHangService.layIdDonCoQuyenThanhToan(token, khachId);
        return donHangRepository.findByIdWithLock(id)
                .filter(don -> don.getThanhToanMaPhien() != null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Đơn không dùng cổng thanh toán."));
    }

    private CongThanhToan layCong(DonHangEntity don) {
        return cacCong.stream().filter(c -> c.ma().equals(don.getPhuongThucThanhToan()) && c.khaDung())
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Cổng thanh toán hiện không khả dụng."));
    }

    private void ghiNhan(DonHangEntity don, CongThanhToan.KetQua ketQua) {
        if (ketQua.trangThai() == CongThanhToan.TrangThai.DANG_CHO) return;
        String trangThai = don.getTrangThaiThanhToan();
        if (ketQua.trangThai() == CongThanhToan.TrangThai.DA_THANH_TOAN) {
            if (don.getTongCod().compareTo(BigDecimal.valueOf(ketQua.soTien())) != 0
                    || ketQua.maGiaoDich() == null || ketQua.maGiaoDich().isBlank()) {
                throw new IllegalArgumentException("Số tiền hoặc mã giao dịch không khớp.");
            }
            if ("DA_THANH_TOAN".equals(trangThai) && ketQua.maGiaoDich().equals(don.getThanhToanMaGiaoDich())) return;
            if (!"CHO_XAC_NHAN".equals(don.getTrangThai()) || "DA_THANH_TOAN".equals(trangThai)) {
                throw new IllegalArgumentException("Đơn cần được đối soát trước khi ghi nhận.");
            }
            don.setThanhToanMaGiaoDich(ketQua.maGiaoDich());
            don.setThanhToanXacNhanAt(OffsetDateTime.now());
        } else if (!"CHO_THANH_TOAN".equals(trangThai)) {
            return;
        }

        don.setThanhToanTrangThai(ketQua.trangThai().name());
        don.setUpdatedAt(OffsetDateTime.now());
        donHangService.ghiLichSu(don.getId(), don.getTrangThai(), don.getTrangThai(),
                "DOI_SOAT_THANH_TOAN", don.getPhuongThucThanhToan() + " " + don.getTrangThaiThanhToan(), null, "HE_THONG");
    }

    private boolean daHetHan(DonHangEntity don) {
        OffsetDateTime hetHan = don.getThanhToanHetHanAt();
        // Phiên cũ đã cấp link nhưng chưa có mốc thời gian chỉ còn được đối soát.
        if (hetHan == null && don.getThanhToanLienKet() != null) return true;
        if (hetHan == null) hetHan = don.getCreatedAt().plusSeconds(ZaloPayClient.THOI_HAN_GIAY);
        return !OffsetDateTime.now().isBefore(hetHan);
    }

    public record PhienThanhToan(String trangThai, BigDecimal soTien, String thamChieu, String lienKet,
                                OffsetDateTime hetHanAt, boolean coTheThanhToan, boolean coTheDoiSoat) {}
    public record TrangThaiCong(String ma, String cheDo, boolean khaDung, String ghiChu) {}

    public record LuaChon(String ma, String ten, boolean moPhong) {}
}
