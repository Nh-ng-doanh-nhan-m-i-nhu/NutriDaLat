package vn.nutridalat.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.service.GioiHanTanSuatService;
import vn.nutridalat.backend.service.ThanhToanOnlineService;

@RestController
@RequestMapping("/api/v1")
public class ThanhToanOnlineController {
    private final ThanhToanOnlineService thanhToan;
    private final GioiHanTanSuatService gioiHan;

    public ThanhToanOnlineController(ThanhToanOnlineService thanhToan, GioiHanTanSuatService gioiHan) {
        this.thanhToan = thanhToan;
        this.gioiHan = gioiHan;
    }

    @GetMapping("/cong-khai/thanh-toan/phuong-thuc")
    public ResponseEntity<PhanHoiApi<List<ThanhToanOnlineService.LuaChon>>> danhSach() {
        return khongLuu(thanhToan.danhSach());
    }

    @GetMapping("/quan-tri/thanh-toan/cau-hinh")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PhanHoiApi<List<ThanhToanOnlineService.TrangThaiCong>>> cauHinh() {
        return khongLuu(thanhToan.trangThaiCauHinh());
    }

    @PostMapping("/cong-khai/thanh-toan/phien")
    public ResponseEntity<PhanHoiApi<ThanhToanOnlineService.PhienThanhToan>> thongTinPhien(
            @Valid @RequestBody YeuCauBill yeuCau, @AuthenticationPrincipal TaiKhoanKhachHangPrincipal khach) {
        return khongLuu(thanhToan.docPhien(yeuCau.token(), khach == null ? null : khach.getId()));
    }

    @PostMapping("/cong-khai/thanh-toan/tao-phien")
    public ResponseEntity<PhanHoiApi<Map<String, String>>> taoPhien(@Valid @RequestBody YeuCauBill yeuCau, @AuthenticationPrincipal TaiKhoanKhachHangPrincipal khach,
                                                                    HttpServletRequest request) {
        gioiHan.kiemTraVaGhiNhan("thanh-toan:" + request.getRemoteAddr(), 15, 60, "Vui lòng thử lại sau.");
        return khongLuu(Map.of("lienKet", thanhToan.taoLienKet(yeuCau.token(), khach == null ? null : khach.getId())));
    }

    @PostMapping("/cong-khai/thanh-toan/doi-soat")
    public ResponseEntity<PhanHoiApi<Map<String, String>>> doiSoat(@Valid @RequestBody YeuCauBill yeuCau, @AuthenticationPrincipal TaiKhoanKhachHangPrincipal khach,
                                                                   HttpServletRequest request) {
        gioiHan.kiemTraVaGhiNhan("doi-soat:" + request.getRemoteAddr(), 15, 60, "Vui lòng thử lại sau.");
        return khongLuu(Map.of("trangThai", thanhToan.doiSoat(yeuCau.token(), khach == null ? null : khach.getId())));
    }

    @PostMapping("/cong-khai/thanh-toan/zalopay/thong-bao")
    public Map<String, Object> nhanThongBao(@Valid @RequestBody ThongBaoZaloPay thongBao) {
        try {
            thanhToan.nhanThongBaoZaloPay(thongBao.data(), thongBao.mac(), thongBao.type());
            return Map.of("return_code", 1, "return_message", "Success");
        } catch (IllegalArgumentException e) {
            return Map.of("return_code", 2, "return_message", "Invalid");
        }
    }

    private <T> ResponseEntity<PhanHoiApi<T>> khongLuu(T duLieu) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(PhanHoiApi.thanhCong(duLieu));
    }

    record YeuCauBill(@NotBlank @Size(max = 128) String token) {}

    record ThongBaoZaloPay(@NotBlank @Size(max = 32768) String data, @NotBlank @Size(max = 128) String mac, int type) {}
}
