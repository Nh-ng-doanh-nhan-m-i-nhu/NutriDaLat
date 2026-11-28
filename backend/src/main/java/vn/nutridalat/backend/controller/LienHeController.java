package vn.nutridalat.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.lienhe.CapNhatLienHeRequest;
import vn.nutridalat.backend.dto.lienhe.GuiLienHeRequest;
import vn.nutridalat.backend.dto.lienhe.GuiLienHeResponse;
import vn.nutridalat.backend.dto.lienhe.LienHeQuanTriDto;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;
import vn.nutridalat.backend.service.LienHeService;

@RestController
@RequestMapping("/api/v1")
public class LienHeController {

    private final LienHeService lienHeService;

    public LienHeController(LienHeService lienHeService) {
        this.lienHeService = lienHeService;
    }

    @PostMapping("/cong-khai/lien-he")
    public ResponseEntity<PhanHoiApi<GuiLienHeResponse>> guiLienHe(
            @Valid @RequestBody GuiLienHeRequest request,
            HttpServletRequest httpRequest
    ) {
        String clientIp = layDiaChiIp(httpRequest);
        GuiLienHeResponse ketQua = lienHeService.tiepNhanLienHe(request, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PhanHoiApi.thanhCong(
                        ketQua,
                        "Đã tiếp nhận yêu cầu liên hệ của quý khách. NutriDaLat sẽ phản hồi trong thời gian sớm nhất."
                ));
    }

    @GetMapping("/quan-tri/lien-he")
    @PreAuthorize("hasAuthority('LIEN_HE_XEM')")
    public ResponseEntity<PhanHoiApi<Page<LienHeQuanTriDto>>> layDanhSachLienHe(
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung,
            @RequestParam(required = false) String trangThai,
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(
                lienHeService.danhSachLienHe(nguoiDung, trangThai, tuKhoa, trang, kichThuoc)
        ));
    }

    @GetMapping("/quan-tri/lien-he/{id}")
    @PreAuthorize("hasAuthority('LIEN_HE_XEM')")
    public ResponseEntity<PhanHoiApi<LienHeQuanTriDto>> layChiTietLienHe(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung
    ) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(
                lienHeService.xemChiTietLienHe(id, nguoiDung)
        ));
    }

    @PutMapping("/quan-tri/lien-he/{id}")
    @PreAuthorize("hasAuthority('LIEN_HE_XU_LY')")
    public ResponseEntity<PhanHoiApi<LienHeQuanTriDto>> capNhatXuLyLienHe(
            @PathVariable Long id,
            @Valid @RequestBody CapNhatLienHeRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung
    ) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(
                lienHeService.xuLyLienHe(id, request, nguoiDung),
                "Đã cập nhật trạng thái xử lý liên hệ."
        ));
    }

    private String layDiaChiIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
