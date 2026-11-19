package vn.nutridalat.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.donhang.*;
import vn.nutridalat.backend.service.DonHangService;
import vn.nutridalat.backend.service.VanChuyenService;

@RestController
@RequestMapping("/api/v1/cong-khai")
public class DonHangCongKhaiController {

    private final VanChuyenService vanChuyenService;
    private final DonHangService donHangService;

    public DonHangCongKhaiController(VanChuyenService vanChuyenService, DonHangService donHangService) {
        this.vanChuyenService = vanChuyenService;
        this.donHangService = donHangService;
    }

    /**
     * FR-012, M-04, DB-D13, DB-D14: Báo giá vận chuyển công khai kèm Signed Quote Token
     */
    @PostMapping("/van-chuyen/bao-gia")
    public ResponseEntity<PhanHoiApi<BaoGiaVanChuyenResponse>> baoGiaVanChuyen(
            @Valid @RequestBody BaoGiaVanChuyenRequest request
    ) {
        BaoGiaVanChuyenResponse response = vanChuyenService.tinhPhiVanChuyen(request);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(response));
    }

    /**
     * FR-013, FR-014, FR-015: Đặt hàng COD không cần tài khoản
     */
    @PostMapping("/don-hang")
    public ResponseEntity<PhanHoiApi<KetQuaDatHangResponse>> datHangCod(
            @Valid @RequestBody TaoDonHangRequest request,
            HttpServletRequest servletRequest
    ) {
        String clientIp = servletRequest.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty()) {
            clientIp = servletRequest.getRemoteAddr();
        }
        KetQuaDatHangResponse response = donHangService.taoDonHangCod(request, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED).body(PhanHoiApi.thanhCong(response));
    }

    /**
     * FR-016, FR-017, D-02: Tra cứu Bill công khai qua Token an toàn (không lộ PII)
     */
    @GetMapping("/don-hang/tra-cuu")
    public ResponseEntity<PhanHoiApi<TraCuuBillResponse>> traCuuBill(
            @RequestParam(name = "token") String token
    ) {
        TraCuuBillResponse response = donHangService.traCuuBillCongKhai(token);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(response));
    }

    /**
     * FR-020, FR-021, D-03: Gửi nhận xét sản phẩm có xác minh số điện thoại 10 chữ số
     */
    @PostMapping("/nhan-xet")
    public ResponseEntity<PhanHoiApi<Void>> guiNhanXet(
            @Valid @RequestBody GuiNhanXetRequest request
    ) {
        donHangService.guiNhanXetKhachHang(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PhanHoiApi.thanhCong(null, "Gửi nhận xét thành công, cảm ơn bạn đã đóng góp ý kiến!"));
    }
}
