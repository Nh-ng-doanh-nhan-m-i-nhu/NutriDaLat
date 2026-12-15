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
        Page<DonHangEntity> page = donHangRepository.findByTaiKhoanKhachHang_IdOrderByCreatedAtDesc(
                taiKhoanKhachHangId, pageable);
        var ids = page.getContent().stream().map(DonHangEntity::getId).toList();
        var dongTheoDon = chiTietRepository.findByDonHangIdIn(ids).stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        vn.nutridalat.backend.entity.ChiTietDonHangEntity::getDonHangId));
        return page.map(don -> chuyenDoi(don, dongTheoDon.getOrDefault(don.getId(), List.of())));
    }

    @Transactional(readOnly = true)
    public DonHangKhachHangResponse chiTiet(Long taiKhoanKhachHangId, Long donHangId) {
        DonHangEntity don = donHangRepository.findByIdAndTaiKhoanKhachHang_Id(donHangId, taiKhoanKhachHangId)
                .orElseThrow(() -> new AccessDeniedException("Không tìm thấy đơn hàng hoặc bạn không có quyền xem"));
        return chuyenDoi(don, chiTietRepository.findByDonHangId(don.getId()));
    }

    private DonHangKhachHangResponse chuyenDoi(DonHangEntity don,
            List<vn.nutridalat.backend.entity.ChiTietDonHangEntity> chiTiets) {
        List<DonHangKhachHangResponse.DongHang> dongHangs = chiTiets.stream()
                .map(ct -> new DonHangKhachHangResponse.DongHang(ct.getId(), ct.getTenSanPhamSnapshot(),
                        ct.getQuyCachSnapshot() == null ? ct.getTenBienTheSnapshot() : ct.getQuyCachSnapshot(),
                        ct.getSoLuong(), ct.getDonGia(), ct.getThanhTien()))
                .toList();
        return new DonHangKhachHangResponse(don.getId(), don.getMaDonHang(), don.getTrangThai(),
                don.getTrangThai(), don.getTrangThaiThanhToan(),
                don.getTienHang(), don.getTienGiamGia(), don.getPhiVanChuyen(), don.getTongCod(),
                don.getPhuongThucThanhToan(), don.getSoNgayGiaoMin(), don.getSoNgayGiaoMax(),
                don.getCreatedAt(), don.getDeliveredAt(), dongHangs);
    }
}
