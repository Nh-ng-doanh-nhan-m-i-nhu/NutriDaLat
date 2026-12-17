package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.transaction.annotation.Transactional;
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
import vn.nutridalat.backend.service.VanChuyenService;

/**
 * Quản trị cấu hình hãng vận chuyển và bảng ánh xạ địa giới (Issue #43)
 */
@RestController
@RequestMapping("/api/v1/quan-tri/van-chuyen")
public class QuanTriVanChuyenController {

    private final CauHinhHangVanChuyenRepository cauHinhHangRepository;
    private final AnhXaDiaGioiVanChuyenRepository anhXaDiaGioiRepository;
    private final VanChuyenService vanChuyenService;

    public QuanTriVanChuyenController(
            CauHinhHangVanChuyenRepository cauHinhHangRepository,
            AnhXaDiaGioiVanChuyenRepository anhXaDiaGioiRepository,
            VanChuyenService vanChuyenService
    ) {
        this.cauHinhHangRepository = cauHinhHangRepository;
        this.anhXaDiaGioiRepository = anhXaDiaGioiRepository;
        this.vanChuyenService = vanChuyenService;
    }

    @GetMapping("/hang")
    @PreAuthorize("hasAuthority('DON_HANG_XEM') or hasAuthority('DON_HANG_CAP_NHAT_TRANG_THAI')")
    public ResponseEntity<PhanHoiApi<List<CauHinhHangResponse>>> danhSachHang() {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(cauHinhHangRepository.findAllByOrderByThuTuAscIdAsc().stream()
                .map(this::phanHoiCauHinh).toList()));
    }

    @PutMapping("/hang/{maHang}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('PHI_VAN_CHUYEN_CAU_HINH')")
    @Transactional
    public ResponseEntity<PhanHoiApi<CauHinhHangResponse>> capNhatHang(
            @PathVariable String maHang,
            @Valid @RequestBody CapNhatHangRequest request
    ) {
        List<CauHinhHangVanChuyenEntity> cacHang = cauHinhHangRepository.findAllByOrderByIdAsc();
        CauHinhHangVanChuyenEntity entity = cacHang.stream()
                .filter(hang -> hang.getMaHang().equalsIgnoreCase(maHang.trim())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hãng vận chuyển: " + maHang));

        var cong = vanChuyenService.timCongVanChuyen(entity.getMaHang())
                .orElseThrow(() -> new IllegalArgumentException("Hãng chưa có kết nối API"));
        if (request.dangHoatDong() && !cong.daCauHinhKhoaEnv()) {
            throw new IllegalArgumentException("Hãng chưa được cấu hình kết nối trên máy chủ.");
        }
        entity.setDangBat(request.dangHoatDong());
        if (!request.dangHoatDong() || Boolean.FALSE.equals(request.macDinh())) {
            entity.setMacDinh(false);
        } else if (Boolean.TRUE.equals(request.macDinh())) {
            cacHang.forEach(hang -> hang.setMacDinh(hang == entity));
        }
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
        return ResponseEntity.ok(PhanHoiApi.thanhCong(phanHoiCauHinh(saved), "Cập nhật cấu hình hãng vận chuyển thành công"));
    }

    @PostMapping("/bao-gia-thu")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('PHI_VAN_CHUYEN_CAU_HINH')")
    public ResponseEntity<PhanHoiApi<vn.nutridalat.backend.dto.donhang.BaoGiaVanChuyenResponse>> baoGiaThu(
            @Valid @RequestBody vn.nutridalat.backend.dto.donhang.BaoGiaVanChuyenRequest request) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(vanChuyenService.tinhPhiVanChuyen(request, true)));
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

    private CauHinhHangResponse phanHoiCauHinh(CauHinhHangVanChuyenEntity hang) {
        var cong = vanChuyenService.timCongVanChuyen(hang.getMaHang());
        return new CauHinhHangResponse(hang.getMaHang(), "NOI_BO".equals(hang.getMaHang()) ? "Cửa hàng điều phối" : hang.getTenHang(), hang.getDangBat(), hang.getMacDinh(),
                cong.map(adapter -> adapter.cheDoSandbox()).orElse(false),
                cong.map(adapter -> adapter.daCauHinhKhoaEnv()).orElse(false), hang.getHoTroCod(),
                hang.getMaDichVuMacDinh(), hang.getTenDichVuMacDinh(), hang.getThuTu(), hang.getGhiChuCauHinh());
    }

    public record CauHinhHangResponse(String maHang, String tenHang, boolean dangBat, boolean macDinh,
            boolean cheDoSandbox, boolean daCauHinh, boolean hoTroCod, String maDichVuMacDinh,
            String tenDichVuMacDinh, Integer thuTu, String ghiChuCauHinh) {}

    public record CapNhatHangRequest(
            @NotNull Boolean dangHoatDong,
            String maDichVuMacDinh,
            String tenDichVuMacDinh,
            @Min(0) Integer thuTuUuTien,
            Boolean macDinh,
            String ghiChu
    ) {}
}
