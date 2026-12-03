package vn.nutridalat.backend.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.khachhang.DonHangKhachHangResponse;
import vn.nutridalat.backend.dto.khachhang.NhanDonHangCuRequest;
import vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal;
import vn.nutridalat.backend.service.DonHangCuaToiService;
import vn.nutridalat.backend.service.NhanDonHangCuService;

@RestController
@RequestMapping("/api/v1/khach-hang/don-hang")
@PreAuthorize("hasAuthority('ROLE_KHACH_HANG')")
public class DonHangCuaToiController {
    private final DonHangCuaToiService donHangService;
    private final NhanDonHangCuService nhanDonHangCuService;

    public DonHangCuaToiController(DonHangCuaToiService donHangService, NhanDonHangCuService nhanDonHangCuService) {
        this.donHangService = donHangService;
        this.nhanDonHangCuService = nhanDonHangCuService;
    }

    @GetMapping
    public ResponseEntity<PhanHoiApi<Page<DonHangKhachHangResponse>>> danhSach(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(donHangService.danhSach(principal.getId(), pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhanHoiApi<DonHangKhachHangResponse>> chiTiet(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal,
            @PathVariable Long id) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(donHangService.chiTiet(principal.getId(), id)));
    }

    @PostMapping("/nhan-don-cu")
    public ResponseEntity<PhanHoiApi<Void>> nhanDonCu(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal,
            @jakarta.validation.Valid @RequestBody NhanDonHangCuRequest request) {
        nhanDonHangCuService.nhanDon(principal.getId(), request);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Đã xác minh và gắn đơn hàng vào tài khoản"));
    }
}
