package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import java.time.OffsetDateTime;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.khachhang.CapNhatTrangThaiKhachRequest;
import vn.nutridalat.backend.dto.khachhang.TaiKhoanKhachQuanTriResponse;
import vn.nutridalat.backend.dto.khachhang.TrangKhachHangQuanTriResponse;
import vn.nutridalat.backend.entity.NhatKyHoatDongEntity;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;
import vn.nutridalat.backend.repository.NhatKyHoatDongRepository;
import vn.nutridalat.backend.repository.TaiKhoanKhachHangRepository;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;

@RestController
@RequestMapping("/api/v1/quan-tri/khach-hang")
public class QuanTriKhachHangController {
    private final TaiKhoanKhachHangRepository khachHangRepository;
    private final NhatKyHoatDongRepository nhatKyRepository;

    public QuanTriKhachHangController(TaiKhoanKhachHangRepository khachHangRepository,
                                      NhatKyHoatDongRepository nhatKyRepository) {
        this.khachHangRepository = khachHangRepository;
        this.nhatKyRepository = nhatKyRepository;
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('KHACH_HANG_QUAN_LY')")
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<PhanHoiApi<TrangKhachHangQuanTriResponse>> danhSach(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(defaultValue = "ALL") String trangThai,
            @RequestParam(defaultValue = "ALL") String xacMinh,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "10") int kichThuoc) {
        Boolean dangHoatDong = switch (trangThai.trim().toUpperCase(Locale.ROOT)) {
            case "ACTIVE" -> true;
            case "LOCKED" -> false;
            case "ALL" -> null;
            default -> throw new IllegalArgumentException("Trạng thái lọc không hợp lệ");
        };
        Boolean daXacMinh = switch (xacMinh.trim().toUpperCase(Locale.ROOT)) {
            case "VERIFIED" -> true;
            case "UNVERIFIED" -> false;
            case "ALL" -> null;
            default -> throw new IllegalArgumentException("Trạng thái xác minh không hợp lệ");
        };
        Page<TaiKhoanKhachHangEntity> page = khachHangRepository.timKiemQuanTri(
                tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim(), dangHoatDong, daXacMinh,
                PageRequest.of(Math.max(0, trang), Math.max(1, Math.min(kichThuoc, 50)),
                        Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"))));
        var data = new TrangKhachHangQuanTriResponse(
                page.getContent().stream().map(this::chuyenDoi).toList(), page.getNumber(), page.getSize(),
                page.getTotalPages(), page.getTotalElements(), page.isFirst(), page.isLast(),
                khachHangRepository.countByDangHoatDongTrue(), khachHangRepository.countByDangHoatDongFalse());
        return ResponseEntity.ok(PhanHoiApi.thanhCong(data));
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('KHACH_HANG_QUAN_LY')")
    @PutMapping("/{id}/trang-thai")
    @Transactional
    public ResponseEntity<PhanHoiApi<TaiKhoanKhachQuanTriResponse>> capNhatTrangThai(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal,
            @Valid @RequestBody CapNhatTrangThaiKhachRequest request) {
        TaiKhoanKhachHangEntity khach = khachHangRepository.khoaTheoId(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng ID: " + id));
        if (principal == null) throw new org.springframework.security.access.AccessDeniedException("Thiếu tài khoản quản trị.");
        if (request.dangHoatDong().equals(khach.getDangHoatDong())) {
            return ResponseEntity.ok(PhanHoiApi.thanhCong(chuyenDoi(khach)));
        }
        khach.setDangHoatDong(request.dangHoatDong());
        long mocMoi = Math.max(System.currentTimeMillis(), khach.getUpdatedAt().toInstant().toEpochMilli() + 1);
        khach.setUpdatedAt(java.time.Instant.ofEpochMilli(mocMoi).atOffset(java.time.ZoneOffset.UTC));
        TaiKhoanKhachHangEntity saved = khachHangRepository.save(khach);

        NhatKyHoatDongEntity event = new NhatKyHoatDongEntity();
        event.setActorTaiKhoanId(principal.getId());
        event.setLoaiSuKien(Boolean.TRUE.equals(request.dangHoatDong())
                ? "MO_KHOA_TAI_KHOAN_KHACH" : "KHOA_TAI_KHOAN_KHACH");
        event.setDoiTuong("tai_khoan_khach_hang");
        event.setDoiTuongId(saved.getId().toString());
        event.setKetQua("THANH_CONG");
        event.setMetadata("{}");
        nhatKyRepository.save(event);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(chuyenDoi(saved), "Cập nhật trạng thái khách hàng thành công"));
    }

    private TaiKhoanKhachQuanTriResponse chuyenDoi(TaiKhoanKhachHangEntity khach) {
        return new TaiKhoanKhachQuanTriResponse(khach.getId(), khach.getHoTen(), cheEmail(khach.getEmail()),
                cheSo(khach.getSoDienThoai()), khach.getEmailDaXacMinhAt() != null || khach.getSoDienThoaiDaXacMinhAt() != null,
                Boolean.TRUE.equals(khach.getDangHoatDong()), khach.getCreatedAt(), khach.getUpdatedAt());
    }
    private String cheEmail(String email) {
        if (email == null || email.isBlank()) return null;
        return email.substring(0, 1) + "***";
    }

    private String cheSo(String so) {
        if (so == null || so.length() < 4) return null;
        return "***" + so.substring(so.length() - 4);
    }
}
