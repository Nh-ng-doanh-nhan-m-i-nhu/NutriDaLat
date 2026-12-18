package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.CacheControl;
import vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.khuyenmai.KiemTraKhuyenMaiResponse;
import vn.nutridalat.backend.dto.khuyenmai.KhuyenMaiDto;
import vn.nutridalat.backend.dto.khuyenmai.LuuKhuyenMaiRequest;
import vn.nutridalat.backend.service.KhuyenMaiService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class KhuyenMaiController {

    private final KhuyenMaiService khuyenMaiService;

    public KhuyenMaiController(KhuyenMaiService khuyenMaiService) {
        this.khuyenMaiService = khuyenMaiService;
    }

    /**
     * API công khai: Kiểm tra và áp dụng mã khuyến mãi cho giỏ hàng
     */
    @GetMapping("/cong-khai/khuyen-mai/kiem-tra")
    public ResponseEntity<PhanHoiApi<KiemTraKhuyenMaiResponse>> kiemTra(
            @RequestParam("ma") String ma,
            @RequestParam("tongTienHang") BigDecimal tongTienHang,
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal khach
    ) {
        KiemTraKhuyenMaiResponse res = khuyenMaiService.kiemTraVaTinhGiamGia(ma, tongTienHang, khach != null);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(PhanHoiApi.thanhCong(res));
    }

    /**
     * API công khai: Xem danh sách các voucher đang có hiệu lực cho khách hàng chọn
     */
    @GetMapping("/cong-khai/khuyen-mai/hieu-luc")
    public ResponseEntity<PhanHoiApi<List<KhuyenMaiDto>>> danhSachHieuLuc(@AuthenticationPrincipal TaiKhoanKhachHangPrincipal khach) {
        List<KhuyenMaiDto> list = khuyenMaiService.layDanhSach(true, khach != null);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(PhanHoiApi.thanhCong(list));
    }

    /**
     * API quản trị: Danh sách tất cả mã khuyến mãi (Admin/Nhân viên)
     */
    @GetMapping("/quan-tri/khuyen-mai")
    @PreAuthorize("hasAnyRole('ADMIN', 'NHAN_VIEN_BAN_HANG', 'QUAN_LY_KHO')")
    public ResponseEntity<PhanHoiApi<List<KhuyenMaiDto>>> danhSachQuanTri() {
        List<KhuyenMaiDto> list = khuyenMaiService.layDanhSach(false);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(list));
    }

    /**
     * API quản trị: Tạo hoặc cập nhật mã khuyến mãi
     */
    @PostMapping("/quan-tri/khuyen-mai")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PhanHoiApi<KhuyenMaiDto>> luu(@Valid @RequestBody LuuKhuyenMaiRequest req) {
        KhuyenMaiDto dto = khuyenMaiService.luuKhuyenMai(req);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(dto, "Lưu mã khuyến mãi thành công"));
    }

    /**
     * API quản trị: Chuyển đổi trạng thái bật/tắt
     */
    @PostMapping("/quan-tri/khuyen-mai/{id}/chuyen-trang-thai")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PhanHoiApi<Boolean>> chuyenTrangThai(@PathVariable Long id) {
        boolean active = khuyenMaiService.chuyenTrangThai(id);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(active, "Đã thay đổi trạng thái khuyến mãi"));
    }

    /**
     * API quản trị: Xóa mã khuyến mãi
     */
    @DeleteMapping("/quan-tri/khuyen-mai/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PhanHoiApi<Void>> xoa(@PathVariable Long id) {
        khuyenMaiService.xoaKhuyenMai(id);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null));
    }
}
