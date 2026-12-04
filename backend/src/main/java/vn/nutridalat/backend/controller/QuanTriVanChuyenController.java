package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.entity.AnhXaDiaGioiVanChuyenEntity;
import vn.nutridalat.backend.entity.CauHinhHangVanChuyenEntity;
import vn.nutridalat.backend.repository.AnhXaDiaGioiVanChuyenRepository;
import vn.nutridalat.backend.repository.CauHinhHangVanChuyenRepository;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Quản trị cấu hình hãng vận chuyển và bảng ánh xạ địa giới (Issue #43)
 */
@RestController
@RequestMapping("/api/v1/quan-tri/van-chuyen")
public class QuanTriVanChuyenController {

    private final CauHinhHangVanChuyenRepository cauHinhHangRepository;
    private final AnhXaDiaGioiVanChuyenRepository anhXaDiaGioiRepository;

    public QuanTriVanChuyenController(
            CauHinhHangVanChuyenRepository cauHinhHangRepository,
            AnhXaDiaGioiVanChuyenRepository anhXaDiaGioiRepository
    ) {
        this.cauHinhHangRepository = cauHinhHangRepository;
        this.anhXaDiaGioiRepository = anhXaDiaGioiRepository;
    }

    @GetMapping("/hang")
    @PreAuthorize("hasAuthority('DON_HANG_XEM') or hasAuthority('DON_HANG_CAP_NHAT_TRANG_THAI')")
    public ResponseEntity<PhanHoiApi<List<CauHinhHangVanChuyenEntity>>> danhSachHang() {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(cauHinhHangRepository.findAllByOrderByThuTuAscIdAsc()));
    }

    @PutMapping("/hang/{maHang}")
    @PreAuthorize("hasAuthority('DON_HANG_CAP_NHAT_TRANG_THAI')")
    public ResponseEntity<PhanHoiApi<CauHinhHangVanChuyenEntity>> capNhatHang(
            @PathVariable String maHang,
            @Valid @RequestBody CapNhatHangRequest request
    ) {
        CauHinhHangVanChuyenEntity entity = cauHinhHangRepository.findByMaHang(maHang.trim().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hãng vận chuyển: " + maHang));

        entity.setDangBat(request.dangHoatDong());
        if (request.maDichVuMacDinh() != null && !request.maDichVuMacDinh().isBlank()) {
            entity.setMaDichVuMacDinh(request.maDichVuMacDinh().trim());
        }
        if (request.tenDichVuMacDinh() != null && !request.tenDichVuMacDinh().isBlank()) {
            entity.setTenDichVuMacDinh(request.tenDichVuMacDinh().trim());
        }
        if (request.thuTuUuTien() != null) {
            entity.setThuTu(request.thuTuUuTien());
        }
        if (request.ghiChu() != null) {
            entity.setGhiChuCauHinh(request.ghiChu().trim());
        }
        entity.setUpdatedAt(OffsetDateTime.now());
        CauHinhHangVanChuyenEntity saved = cauHinhHangRepository.save(entity);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(saved, "Cập nhật cấu hình hãng vận chuyển thành công"));
    }

    @GetMapping("/anh-xa-dia-gioi")
    @PreAuthorize("hasAuthority('DON_HANG_XEM') or hasAuthority('DON_HANG_CAP_NHAT_TRANG_THAI')")
    public ResponseEntity<PhanHoiApi<List<AnhXaDiaGioiVanChuyenEntity>>> danhSachAnhXa(
            @RequestParam(required = false) String maHang
    ) {
        List<AnhXaDiaGioiVanChuyenEntity> list = (maHang != null && !maHang.isBlank())
                ? anhXaDiaGioiRepository.findAll().stream()
                .filter(a -> maHang.trim().equalsIgnoreCase(a.getMaHang()))
                .toList()
                : anhXaDiaGioiRepository.findAll();
        return ResponseEntity.ok(PhanHoiApi.thanhCong(list));
    }

    public record CapNhatHangRequest(
            @NotNull Boolean dangHoatDong,
            String maDichVuMacDinh,
            String tenDichVuMacDinh,
            Integer thuTuUuTien,
            String ghiChu
    ) {}
}
