package vn.nutridalat.backend.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.nutridalat.backend.common.PhanHoiApi;

@RestController
@RequestMapping("/api/v1/he-thong")
public class HeThongController {

    @Value("${spring.application.name:nutridalat-backend}")
    private String tenDichVu;

    @Value("${nutridalat.app.version:0.1.0-SNAPSHOT}")
    private String phienBan;

    @GetMapping("/suc-khoe")
    public ResponseEntity<PhanHoiApi<Map<String, String>>> kiemTraSucKhoe() {
        Map<String, String> duLieu = Map.of(
                "dichVu", tenDichVu,
                "phienBan", phienBan,
                "trangThai", "SAN_SANG",
                "muiGioHienThi", "Asia/Ho_Chi_Minh");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(duLieu, "Hệ thống đang hoạt động bình thường."));
    }
}
