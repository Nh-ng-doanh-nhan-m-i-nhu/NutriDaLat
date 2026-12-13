package vn.nutridalat.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.donhang.*;
import vn.nutridalat.backend.repository.PhuongXaRepository;
import vn.nutridalat.backend.repository.TinhThanhRepository;
import vn.nutridalat.backend.service.DonHangService;
import vn.nutridalat.backend.service.VanChuyenService;
import vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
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
    public ResponseEntity<PhanHoiApi<KetQuaDatHangResponse>> datHangCod(
            TaoDonHangRequest request, HttpServletRequest servletRequest
    ) {
        return datHangCod(request, servletRequest, null);
    }

    @PostMapping("/don-hang")
    public ResponseEntity<PhanHoiApi<KetQuaDatHangResponse>> datHangCod(
            @Valid @RequestBody TaoDonHangRequest request,
            HttpServletRequest servletRequest,
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal khachHang
    ) {
        String clientIp = servletRequest.getRemoteAddr();
        KetQuaDatHangResponse response;
        try {
            response = khachHang == null
                    ? donHangService.taoDonHangCod(request, clientIp)
                    : donHangService.taoDonHangCod(request, clientIp, khachHang.getId());
        } catch (DataIntegrityViolationException loi) {
            if (!(loi.getMostSpecificCause() instanceof SQLException sql) || !"23505".equals(sql.getSQLState())) {
                throw loi;
            }
            // Transaction tạo đơn đã rollback. Đọc kết quả đã commit của yêu cầu gửi đồng thời.
            response = (khachHang == null
                    ? donHangService.layDonDaDat(request)
                    : donHangService.layDonDaDat(request, khachHang.getId())).orElseThrow(() -> loi);
        }
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(PhanHoiApi.thanhCong(response));
    }

    /**
     * FR-016, FR-017, D-02: Tra cứu Bill công khai qua Token an toàn (không lộ PII)
     */
    @GetMapping("/don-hang/tra-cuu")
    public ResponseEntity<PhanHoiApi<TraCuuBillResponse>> traCuuBill(
            @RequestParam(name = "token", required = false) String token,
            @RequestParam(name = "maDonHang", required = false) String maDonHang
    ) {
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).cacheControl(CacheControl.noStore())
                    .body(PhanHoiApi.thatBai("CAN_QUYEN_XEM_BILL", "Vui lòng mở liên kết hoặc quét mã QR trên Bill để xem đơn hàng."));
        }
        TraCuuBillResponse bill = donHangService.traCuuBillCongKhai(token, maDonHang);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(PhanHoiApi.thanhCong(bill));
    }

    // FR-017, BR-018: Nhân viên xử lý yêu cầu hủy đơn qua kênh hỗ trợ.
    @PostMapping("/don-hang/huy")
    public ResponseEntity<PhanHoiApi<Void>> khachHuyDon() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(PhanHoiApi.thatBai("LIEN_HE_DE_HUY_DON", "Vui lòng liên hệ cửa hàng để yêu cầu hủy đơn."));
    }

    /**
     * FR-020, FR-021: Chỉ thành viên đăng nhập mới được gửi nhận xét.
     */
    @PostMapping("/don-hang/nhan-xet")
    public ResponseEntity<PhanHoiApi<Void>> guiNhanXet(
            @Valid @RequestBody GuiNhanXetRequest request,
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal khachHang
    ) {
        if (khachHang == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Vui lòng đăng nhập tài khoản khách hàng để gửi nhận xét"
            );
        }

        donHangService.guiNhanXetKhachHang(request, khachHang.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PhanHoiApi.thanhCong(
                        null,
                        "Gửi nhận xét thành công. Nhận xét đang chờ duyệt."
                ));
    }
}