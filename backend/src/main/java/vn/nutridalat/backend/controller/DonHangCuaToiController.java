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
    private final vn.nutridalat.backend.service.DonHangService billService;
    private final NhanDonHangCuService nhanDonHangCuService;

    public DonHangCuaToiController(DonHangCuaToiService donHangService, NhanDonHangCuService nhanDonHangCuService,
            vn.nutridalat.backend.service.DonHangService billService) {
        this.donHangService = donHangService;
        this.billService = billService;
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

    @GetMapping("/bill/{maDon}")
    public ResponseEntity<PhanHoiApi<vn.nutridalat.backend.dto.donhang.TraCuuBillResponse>> bill(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal, @PathVariable String maDon) {
        return ResponseEntity.ok().cacheControl(org.springframework.http.CacheControl.noStore())
                .body(PhanHoiApi.thanhCong(billService.traCuuBillCuaToi(maDon, principal.getId())));
    }

    @GetMapping("/bill/{maDon}/vietqr")
    public ResponseEntity<PhanHoiApi<vn.nutridalat.backend.dto.donhang.VietQrResponse>> maVietQr(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal, @PathVariable String maDon) {
        return ResponseEntity.ok().cacheControl(org.springframework.http.CacheControl.noStore())
                .body(PhanHoiApi.thanhCong(billService.layVietQrCuaToi(maDon, principal.getId())));
    }

    public record NhanXetRequest(
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(min = 10, max = 2000)
            String noiDung
    ) {}

    @PostMapping("/{id}/dong-hang/{dongHangId}/nhan-xet")
    public ResponseEntity<PhanHoiApi<Void>> guiNhanXet(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal, @PathVariable Long id,
            @PathVariable Long dongHangId, @jakarta.validation.Valid @RequestBody NhanXetRequest request) {
        donHangService.guiNhanXet(principal.getId(), id, dongHangId, request.noiDung());
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED)
                .body(PhanHoiApi.thanhCong(null, "Đã gửi nhận xét và đang chờ kiểm duyệt."));
    }

    @PostMapping("/nhan-don-cu")
    public ResponseEntity<PhanHoiApi<Void>> nhanDonCu(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal,
            @jakarta.validation.Valid @RequestBody NhanDonHangCuRequest request) {
        nhanDonHangCuService.nhanDon(principal.getId(), request);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Đã xác minh và gắn đơn hàng vào tài khoản"));
    }
}
