package vn.nutridalat.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.donhang.*;
import vn.nutridalat.backend.repository.PhuongXaRepository;
import vn.nutridalat.backend.repository.TinhThanhRepository;
import vn.nutridalat.backend.service.DonHangService;
import vn.nutridalat.backend.service.VanChuyenService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cong-khai")
public class DonHangCongKhaiController {

    private final VanChuyenService vanChuyenService;
    private final DonHangService donHangService;
    private final TinhThanhRepository tinhThanhRepository;
    private final PhuongXaRepository phuongXaRepository;

    public DonHangCongKhaiController(
            VanChuyenService vanChuyenService,
            DonHangService donHangService,
            TinhThanhRepository tinhThanhRepository,
            PhuongXaRepository phuongXaRepository
    ) {
        this.vanChuyenService = vanChuyenService;
        this.donHangService = donHangService;
        this.tinhThanhRepository = tinhThanhRepository;
        this.phuongXaRepository = phuongXaRepository;
    }

    /**
     * Tra cứu danh mục Tỉnh / Thành phố công khai phục vụ chọn địa chỉ
     */
    @GetMapping("/van-chuyen/tinh-thanh")
    public ResponseEntity<PhanHoiApi<List<TinhThanhDto>>> layDanhSachTinhThanh() {
        List<TinhThanhDto> dtos = tinhThanhRepository.findByDangHieuLucTrueOrderByTenAsc().stream()
                .map(t -> new TinhThanhDto(t.getId(), t.getMa(), t.getTen()))
                .toList();
        var chinhThuc = dtos.stream().filter(t -> t.ma().startsWith("VN2-")).toList();
        return ResponseEntity.ok(PhanHoiApi.thanhCong(chinhThuc.isEmpty() ? dtos : chinhThuc));
    }

    /**
     * Tra cứu danh mục Phường / Xã theo Tỉnh công khai phục vụ tính cước
     */
    @GetMapping("/van-chuyen/phuong-xa")
    public ResponseEntity<PhanHoiApi<List<PhuongXaDto>>> layDanhSachPhuongXa(
            @RequestParam(name = "tinhThanhId") Long tinhThanhId
    ) {
        List<PhuongXaDto> dtos = phuongXaRepository.findByTinhThanhIdAndDangHieuLucTrueOrderByTenAsc(tinhThanhId).stream()
                .map(p -> new PhuongXaDto(p.getId(), p.getMa(), p.getTen()))
                .toList();
        return ResponseEntity.ok(PhanHoiApi.thanhCong(dtos));
    }

    public record TinhThanhDto(Long id, String ma, String ten) {}
    public record PhuongXaDto(Long id, String ma, String ten) {}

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
            @RequestParam(name = "token", required = false) String token,
            @RequestParam(name = "maDonHang", required = false) String maDonHang
    ) {
        TraCuuBillResponse response;
        if (token != null && !token.isBlank()) {
            response = donHangService.traCuuBillCongKhai(token);
        } else if (maDonHang != null && !maDonHang.isBlank()) {
            response = donHangService.traCuuTheoMaDonHang(maDonHang);
        } else {
            return ResponseEntity.badRequest().body(PhanHoiApi.thatBai("BAD_REQUEST", "Vui lòng cung cấp token hoặc mã đơn hàng"));
        }
        return ResponseEntity.ok(PhanHoiApi.thanhCong(response));
    }

    public record KhachHuyDonRequest(String maDonHang, String soDienThoai, String lyDo) {}

    /**
     * Khách hàng tự hủy đơn hàng trực tuyến khi còn ở Chờ xác nhận (Port từ Fitfood)
     */
    @PostMapping("/don-hang/huy")
    public ResponseEntity<PhanHoiApi<Void>> khachHuyDon(@RequestBody KhachHuyDonRequest req) {
        donHangService.khachHangHuyDon(req.maDonHang(), req.soDienThoai(), req.lyDo());
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Đã hủy đơn hàng thành công!"));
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
