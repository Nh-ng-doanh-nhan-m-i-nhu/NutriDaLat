package vn.nutridalat.backend.service;

import java.util.List;
import java.util.Optional;
import java.time.OffsetDateTime;
import vn.nutridalat.backend.entity.NhanXetSanPhamEntity;
import vn.nutridalat.backend.entity.QuyenTruyCapDonHangEntity;
import vn.nutridalat.backend.repository.NhanXetSanPhamRepository;
import vn.nutridalat.backend.repository.QuyenTruyCapDonHangRepository;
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

    private final QuyenTruyCapDonHangRepository quyenNhanXet;
    private final NhanXetSanPhamRepository nhanXet;

    public DonHangCuaToiService(DonHangRepository donHangRepository,
                               ChiTietDonHangRepository chiTietRepository,
                               QuyenTruyCapDonHangRepository quyenNhanXet,
                               NhanXetSanPhamRepository nhanXet) {
        this.donHangRepository = donHangRepository;
        this.chiTietRepository = chiTietRepository;
        this.quyenNhanXet = quyenNhanXet;
        this.nhanXet = nhanXet;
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

    @Transactional
    public void guiNhanXet(Long khachId, Long donHangId, Long dongHangId, String noiDung) {
        // Khóa cùng đơn khi gửi lại hoặc khi trạng thái giao hàng đang thay đổi.
        DonHangEntity don = donHangRepository.findByIdWithLock(donHangId)
                .filter(d -> d.getTaiKhoanKhachHang() != null && khachId.equals(d.getTaiKhoanKhachHang().getId()))
                .orElseThrow(() -> new AccessDeniedException("Bạn không có quyền nhận xét đơn này."));
        var grant = quyenConHieuLuc(don, dongHangId)
                .orElseThrow(() -> new AccessDeniedException("Dòng hàng này không còn quyền nhận xét."));
        String noiDungChuan = noiDung.strip();
        if (noiDungChuan.length() < 10) throw new IllegalArgumentException("Nhận xét cần ít nhất 10 ký tự.");
        grant.setConsumedAt(OffsetDateTime.now());

        var entity = new NhanXetSanPhamEntity();
        entity.setChiTietDonHangId(dongHangId);
        entity.setQuyenTruyCapDonHangId(grant.getId());
        entity.setNoiDung(noiDungChuan);
        nhanXet.save(entity);
    }

    private Optional<QuyenTruyCapDonHangEntity> quyenConHieuLuc(DonHangEntity don, Long dongHangId) {
        OffsetDateTime hienTai = OffsetDateTime.now();
        if (!don.isDatKhiDangNhap() || !"GIAO_THANH_CONG".equals(don.getTrangThai()) || don.getDeliveredAt() == null
                || hienTai.isBefore(don.getDeliveredAt()) || !hienTai.isBefore(don.getDeliveredAt().plusHours(24))) {
            return Optional.empty();
        }
        return quyenNhanXet.findByChiTietDonHangIdAndMucDich(dongHangId, "GUI_NHAN_XET")
                .filter(g -> don.getId().equals(g.getDonHangId()) && g.getConsumedAt() == null && g.getRevokedAt() == null
                        && g.getExpiresAt() != null && hienTai.isBefore(g.getExpiresAt()));
    }

    private DonHangKhachHangResponse chuyenDoi(DonHangEntity don, boolean layDongHang) {
        List<DonHangKhachHangResponse.DongHang> dongHangs = layDongHang
                ? chiTietRepository.findByDonHangId(don.getId()).stream()
                    .map(ct -> new DonHangKhachHangResponse.DongHang(ct.getId(), ct.getTenSanPhamSnapshot(),
                            ct.getQuyCachSnapshot(), ct.getSoLuong(), ct.getDonGia(), ct.getThanhTien(), quyenConHieuLuc(don, ct.getId()).isPresent()))
                    .toList()
                : List.of();
        return new DonHangKhachHangResponse(don.getId(), don.getMaDonHang(), don.getTrangThai(),
                don.getTienHang(), don.getTienGiamGia(), don.getPhiVanChuyen(), don.getTongCod(),
                don.getPhuongThucThanhToan(), don.getSoNgayGiaoMin(), don.getSoNgayGiaoMax(),
                don.getCreatedAt(), don.getDeliveredAt(), dongHangs);
    }
}
