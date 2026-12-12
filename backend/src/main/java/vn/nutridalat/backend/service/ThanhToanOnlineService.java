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
        var ketQua = new java.util.ArrayList<>(cacCong.stream().filter(CongThanhToan::khaDung)
                .map(c -> new LuaChon(c.ma(), c.ten(), false)).toList());
        if (vietQr.khaDung()) {
            boolean demo = vietQr.cheDoMoPhong();
            ketQua.addFirst(new LuaChon("VIETQR", demo ? "VietQR thử nghiệm" : "Chuyển khoản qua VietQR", demo));
        }
        return ketQua;
    }

    @Transactional
    public String taoLienKet(String token) {
        DonHangEntity don = layDonCoQuyen(token);
        if (!"CHO_XAC_NHAN".equals(don.getTrangThai()) || !"CHO_THANH_TOAN".equals(don.getTrangThaiThanhToan())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn này hiện không chờ thanh toán.");
        }
        CongThanhToan cong = layCong(don);
        if (don.getThanhToanLienKet() == null) {
            don.setThanhToanLienKet(cong.taoLienKet(don));
        }
        return don.getThanhToanLienKet();
    }

    @Transactional
    public String doiSoat(String token) {
        DonHangEntity don = layDonCoQuyen(token);
        if ("CHO_THANH_TOAN".equals(don.getTrangThaiThanhToan()) && don.getThanhToanLienKet() != null
                && "CHO_XAC_NHAN".equals(don.getTrangThai())) {
            ghiNhan(don, layCong(don).doiSoat(don));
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

    private DonHangEntity layDonCoQuyen(String token) {
        Long id = donHangService.layIdDonCoQuyenXemBill(token);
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

    public record LuaChon(String ma, String ten, boolean moPhong) {}
}
