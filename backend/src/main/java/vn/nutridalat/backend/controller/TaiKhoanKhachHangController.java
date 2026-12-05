package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.khachhang.*;
import vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal;
import vn.nutridalat.backend.service.TaiKhoanKhachHangService;
import vn.nutridalat.backend.service.GioiHanTanSuatService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/khach-hang")
public class TaiKhoanKhachHangController {
    private final TaiKhoanKhachHangService taiKhoanService;
    private final GioiHanTanSuatService gioiHanTanSuatService;

    public TaiKhoanKhachHangController(TaiKhoanKhachHangService taiKhoanService,
                                       GioiHanTanSuatService gioiHanTanSuatService) {
        this.taiKhoanService = taiKhoanService;
        this.gioiHanTanSuatService = gioiHanTanSuatService;
    }

    @PostMapping("/dang-ky")
    public ResponseEntity<PhanHoiApi<KetQuaGuiMaKhachResponse>> dangKy(
            @Valid @RequestBody DangKyTaiKhoanKhachRequest request, HttpServletRequest servletRequest) {
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:dang-ky-ip:" + layClientIp(servletRequest),
                10, 3600, "Đăng ký quá nhiều lần. Vui lòng thử lại sau.");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PhanHoiApi.thanhCong(taiKhoanService.dangKy(request)));
    }

    @PostMapping("/dang-nhap")
    public ResponseEntity<PhanHoiApi<KetQuaXacThucKhachResponse>> dangNhap(
            @Valid @RequestBody DangNhapTaiKhoanKhachRequest request, HttpServletRequest servletRequest) {
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:dang-nhap-ip:" + layClientIp(servletRequest),
                30, 900, "Đăng nhập quá nhiều lần từ kết nối này. Vui lòng thử lại sau.");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(taiKhoanService.dangNhap(request)));
    }

    @PostMapping("/xac-minh")
    public ResponseEntity<PhanHoiApi<Void>> xacMinh(@Valid @RequestBody XacMinhTaiKhoanKhachRequest request,
                                                    HttpServletRequest servletRequest) {
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:xac-minh-ip:" + layClientIp(servletRequest),
                20, 900, "Xác minh quá nhiều lần từ kết nối này. Vui lòng thử lại sau.");
        taiKhoanService.xacMinh(request);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Xác minh tài khoản thành công"));
    }

    @PostMapping("/xac-minh/yeu-cau")
    public ResponseEntity<PhanHoiApi<KetQuaGuiMaKhachResponse>> yeuCauGuiLaiMa(
            @RequestParam String dinhDanh, @RequestParam String kenh, HttpServletRequest servletRequest) {
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:gui-ma-ip:" + layClientIp(servletRequest),
                10, 3600, "Yêu cầu mã quá nhiều lần từ kết nối này. Vui lòng thử lại sau.");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(
                taiKhoanService.yeuCauGuiLaiMaXacMinh(dinhDanh, kenh)));
    }

    @PostMapping("/xac-minh/gui-lai")
    @PreAuthorize("hasAuthority('ROLE_KHACH_HANG')")
    public ResponseEntity<PhanHoiApi<KetQuaGuiMaKhachResponse>> guiLaiMa(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal,
            @RequestParam String kenh
    ) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(taiKhoanService.guiLaiMaXacMinh(principal, kenh)));
    }

    @PostMapping("/khoi-phuc/yeu-cau")
    public ResponseEntity<PhanHoiApi<KetQuaGuiMaKhachResponse>> yeuCauKhoiPhuc(
            @RequestParam String dinhDanh, HttpServletRequest servletRequest) {
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:khoi-phuc-ip:" + layClientIp(servletRequest),
                10, 3600, "Yêu cầu khôi phục quá nhiều lần. Vui lòng thử lại sau.");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(taiKhoanService.yeuCauKhoiPhuc(dinhDanh)));
    }

    @PostMapping("/khoi-phuc/dat-lai")
    public ResponseEntity<PhanHoiApi<Void>> datLaiMatKhau(@Valid @RequestBody KhoiPhucMatKhauKhachRequest request,
                                                          HttpServletRequest servletRequest) {
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:dat-lai-mat-khau-ip:" + layClientIp(servletRequest),
                15, 900, "Thử đặt lại mật khẩu quá nhiều lần từ kết nối này. Vui lòng thử lại sau.");
        taiKhoanService.datLaiMatKhau(request);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Đã đặt lại mật khẩu. Hãy đăng nhập lại."));
    }

    @GetMapping("/ho-so")
    @PreAuthorize("hasAuthority('ROLE_KHACH_HANG')")
    public ResponseEntity<PhanHoiApi<ThongTinTaiKhoanKhachResponse>> layHoSo(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(taiKhoanService.layHoSo(principal)));
    }

    @PutMapping("/ho-so")
    @PreAuthorize("hasAuthority('ROLE_KHACH_HANG')")
    public ResponseEntity<PhanHoiApi<CapNhatHoSoKhachResponse>> capNhatHoSo(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal,
            @Valid @RequestBody CapNhatTaiKhoanKhachRequest request) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(taiKhoanService.capNhatHoSo(principal, request)));
    }

    @PostMapping("/dang-xuat")
    @PreAuthorize("hasAuthority('ROLE_KHACH_HANG')")
    public ResponseEntity<PhanHoiApi<Void>> dangXuat(
            @AuthenticationPrincipal TaiKhoanKhachHangPrincipal principal) {
        taiKhoanService.dangXuat(principal);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Đăng xuất thành công"));
    }

    private String layClientIp(HttpServletRequest request) {
        // Ignore X-Forwarded-For until the application is behind a trusted proxy.
        return request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
    }
}
