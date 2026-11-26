package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.nhanxet.KiemDuyetNhanXetRequest;
import vn.nutridalat.backend.dto.nhanxet.NhanXetQuanTriResponse;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;
import vn.nutridalat.backend.service.NhanXetKiemDuyetService;

@RestController
@RequestMapping("/api/v1/quan-tri/nhan-xet")
@PreAuthorize("hasAuthority('DANH_GIA_KIEM_DUYET')")
public class QuanTriNhanXetController {

    private final NhanXetKiemDuyetService nhanXetService;

    public QuanTriNhanXetController(
            NhanXetKiemDuyetService nhanXetService) {
        this.nhanXetService = nhanXetService;
    }

    @GetMapping
    public ResponseEntity<PhanHoiApi<Page<NhanXetQuanTriResponse>>> layDanhSach(
            @RequestParam(defaultValue = "CHO_DUYET") String trangThai,
            Pageable pageable) {

        Page<NhanXetQuanTriResponse> ketQua =
                nhanXetService.layDanhSach(trangThai, pageable);

        return ResponseEntity.ok(PhanHoiApi.thanhCong(ketQua));
    }

    @PutMapping("/{id}/kiem-duyet")
    public ResponseEntity<PhanHoiApi<NhanXetQuanTriResponse>> kiemDuyet(
            @PathVariable Long id,
            @Valid @RequestBody KiemDuyetNhanXetRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal) {

        Long actorId = principal == null ? null : principal.getId();

        NhanXetQuanTriResponse ketQua =
                nhanXetService.kiemDuyet(id, request, actorId);

                return ResponseEntity.ok(
                PhanHoiApi.thanhCong(ketQua, "Kiem duyet nhan xet thanh cong"));
    }
}