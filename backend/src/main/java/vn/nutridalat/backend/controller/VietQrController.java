package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.donhang.VietQrResponse;
import vn.nutridalat.backend.service.DonHangService;
import vn.nutridalat.backend.service.VietQrService;

@RestController
@RequestMapping("/api/v1/cong-khai/thanh-toan/vietqr")
public class VietQrController {

    private final DonHangService donHangService;
    private final VietQrService vietQrService;

    public VietQrController(DonHangService donHangService, VietQrService vietQrService) {
        this.donHangService = donHangService;
        this.vietQrService = vietQrService;
    }

    @GetMapping("/kha-dung")
    public ResponseEntity<Boolean> khaDung() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(vietQrService.khaDung());
    }

    @GetMapping("/che-do-mo-phong")
    public ResponseEntity<Boolean> cheDoMoPhong() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(vietQrService.cheDoMoPhong());
    }

    @PostMapping("/ma-qr")
    public ResponseEntity<PhanHoiApi<VietQrResponse>> layMa(@Valid @RequestBody YeuCauVietQr request,
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal khach) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(PhanHoiApi.thanhCong(donHangService.layVietQrChoDon(request.token(), khach == null ? null : khach.getId())));
    }

    public record YeuCauVietQr(@NotBlank @Size(max = 128) String token) {}
}
