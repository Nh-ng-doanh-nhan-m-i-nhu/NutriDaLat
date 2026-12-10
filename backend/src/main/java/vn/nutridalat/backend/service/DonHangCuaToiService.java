package vn.nutridalat.backend.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.khachhang.DonHangKhachHangResponse;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.repository.ChiTietDonHangRepository;
import vn.nutridalat.backend.repository.DonHangRepository;

@Service
public class DonHangCuaToiService {
    private final DonHangRepository donHangRepository;
    private final ChiTietDonHangRepository chiTietRepository;

    public DonHangCuaToiService(DonHangRepository donHangRepository,
                               ChiTietDonHangRepository chiTietRepository) {
        this.donHangRepository = donHangRepository;
        this.chiTietRepository = chiTietRepository;
    }

    @Transactional(readOnly = true)
    public Page<DonHangKhachHangResponse> danhSach(Long taiKhoanKhachHangId, Pageable pageable) {
        return donHangRepository.findByTaiKhoanKhachHang_IdOrderByCreatedAtDesc(taiKhoanKhachHangId, pageable)
                .map(don -> chuyenDoi(don, false));
    }

    @Transactional(readOnly = true)
    public DonHangKhachHangResponse chiTiet(Long taiKhoanKhachHangId, Long donHangId) {
        DonHangEntity don = donHangRepository.findByIdAndTaiKhoanKhachHang_Id(donHangId, taiKhoanKhachHangId)
                .orElseThrow(() -> new AccessDeniedException("Không tìm thấy đơn hàng hoặc bạn không có quyền xem"));
        return chuyenDoi(don, true);
    }

    private DonHangKhachHangResponse chuyenDoi(DonHangEntity don, boolean layDongHang) {
        List<DonHangKhachHangResponse.DongHang> dongHangs = layDongHang
                ? chiTietRepository.findByDonHangId(don.getId()).stream()
                    .map(ct -> new DonHangKhachHangResponse.DongHang(ct.getId(), ct.getTenSanPhamSnapshot(),
                            ct.getQuyCachSnapshot(), ct.getSoLuong(), ct.getDonGia(), ct.getThanhTien()))
                    .toList()
                : List.of();
        return new DonHangKhachHangResponse(don.getId(), don.getMaDonHang(), don.getTrangThai(),
                don.getTienHang(), don.getTienGiamGia(), don.getPhiVanChuyen(), don.getTongCod(),
                don.getPhuongThucThanhToan(), don.getSoNgayGiaoMin(), don.getSoNgayGiaoMax(),
                don.getCreatedAt(), don.getDeliveredAt(), dongHangs);
    }
}
