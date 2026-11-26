package vn.nutridalat.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.thongke.BaoCaoThongKeResponse;
import vn.nutridalat.backend.service.ThongKeService;

@RestController
@RequestMapping("/api/v1/quan-tri/thong-ke")
@PreAuthorize("hasAnyRole('ADMIN', 'NHAN_VIEN_BAN_HANG', 'QUAN_LY_KHO')")
public class QuanTriThongKeController {

    private final ThongKeService thongKeService;

    public QuanTriThongKeController(ThongKeService thongKeService) {
        this.thongKeService = thongKeService;
    }

    @GetMapping
    public ResponseEntity<PhanHoiApi<BaoCaoThongKeResponse>> layThongKe(
            @RequestParam(name = "ky", defaultValue = "thang-nay") String ky,
            @RequestParam(name = "tuNgay", required = false) String tuNgay,
            @RequestParam(name = "denNgay", required = false) String denNgay
    ) {
        BaoCaoThongKeResponse response = thongKeService.layBaoCao(ky, tuNgay, denNgay);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(response));
    }
}
