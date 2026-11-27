package vn.nutridalat.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.nutridalat.backend.service.VnPayService;

@RestController
@RequestMapping("/api/v1/cong-khai/thanh-toan/vnpay")
public class VnPayController {

    private final VnPayService vnPayService;

    public VnPayController(VnPayService vnPayService) {
        this.vnPayService = vnPayService;
    }

    @GetMapping("/kha-dung")
    public ResponseEntity<Boolean> khaDung() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(vnPayService.khaDung());
    }

    @GetMapping("/return")
    public ResponseEntity<Void> quayVe(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.SEE_OTHER).cacheControl(CacheControl.noStore())
                .location(vnPayService.chuyenVeCuaHang(request.getParameterMap())).build();
    }

    @GetMapping("/ipn")
    public ResponseEntity<VnPayService.PhanHoiIpn> ipn(HttpServletRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(vnPayService.xuLyIpn(request.getParameterMap()));
    }
}
