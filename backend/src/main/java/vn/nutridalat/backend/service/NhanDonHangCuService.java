package vn.nutridalat.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.khachhang.NhanDonHangCuRequest;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;
import vn.nutridalat.backend.repository.DonHangRepository;
import vn.nutridalat.backend.repository.QuyenTruyCapDonHangRepository;
import vn.nutridalat.backend.repository.TaiKhoanKhachHangRepository;

@Service
public class NhanDonHangCuService {
    private final DonHangRepository donHangRepository;
    private final QuyenTruyCapDonHangRepository quyenTruyCapRepository;
    private final TaiKhoanKhachHangRepository taiKhoanRepository;

    public NhanDonHangCuService(DonHangRepository donHangRepository,
                                QuyenTruyCapDonHangRepository quyenTruyCapRepository,
                                TaiKhoanKhachHangRepository taiKhoanRepository) {
        this.donHangRepository = donHangRepository;
        this.quyenTruyCapRepository = quyenTruyCapRepository;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    @Transactional
    public void nhanDon(Long taiKhoanKhachId, NhanDonHangCuRequest request) {
        TaiKhoanKhachHangEntity taiKhoan = taiKhoanRepository.findById(taiKhoanKhachId)
                .orElseThrow(this::khongCoQuyen);
        if (taiKhoan.getSoDienThoaiDaXacMinhAt() == null || taiKhoan.getSoDienThoai() == null) {
            throw new AccessDeniedException("Cần xác minh số điện thoại trước khi nhận đơn cũ");
        }

        var grant = quyenTruyCapRepository.findByTokenHash(sha256(request.tokenBill()))
                .filter(g -> "XEM_DON".equals(g.getMucDich())
                        && g.getRevokedAt() == null
                        && (g.getExpiresAt() == null || g.getExpiresAt().isAfter(java.time.OffsetDateTime.now())))
                .orElseThrow(this::khongCoQuyen);
        // Khóa dòng đơn trong suốt giao dịch để hai yêu cầu nhận cùng đơn
        // không thể đồng thời thấy đơn chưa có chủ rồi ghi đè chủ của nhau.
        DonHangEntity don = donHangRepository.findByIdWithLock(grant.getDonHangId())
                .filter(d -> d.getMaDonHang().equals(request.maDonHang().trim()))
                .orElseThrow(this::khongCoQuyen);

        if (don.getTaiKhoanKhachHang() != null) {
            if (don.getTaiKhoanKhachHang().getId().equals(taiKhoanKhachId)) return;
            throw this.khongCoQuyen();
        }
        if (!chuanHoaSoDienThoai(taiKhoan.getSoDienThoai())
                .equals(chuanHoaSoDienThoai(don.getSoDienThoai()))) {
            throw this.khongCoQuyen();
        }
        don.setTaiKhoanKhachHang(taiKhoan);
        donHangRepository.save(don);
    }

    private AccessDeniedException khongCoQuyen() {
        return new AccessDeniedException("Bill hoặc thông tin xác minh không khớp với đơn hàng");
    }

    private String chuanHoaSoDienThoai(String value) {
        String digits = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (digits.startsWith("84") && digits.length() == 11) return "0" + digits.substring(2);
        return digits;
    }

    private String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể kiểm tra quyền Bill", ex);
        }
    }
}
