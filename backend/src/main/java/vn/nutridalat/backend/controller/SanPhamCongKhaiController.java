package vn.nutridalat.backend.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.sanpham.*;
import vn.nutridalat.backend.service.SanPhamService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cong-khai")
public class SanPhamCongKhaiController {

    private final SanPhamService sanPhamService;

    public SanPhamCongKhaiController(SanPhamService sanPhamService) {
        this.sanPhamService = sanPhamService;
    }

    @GetMapping("/trang-chu")
    public ResponseEntity<PhanHoiApi<TrangChuResponse>> layTrangChu() {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(sanPhamService.layDuLieuTrangChu()));
    }

    @GetMapping("/danh-muc")
    public ResponseEntity<PhanHoiApi<List<DanhMucResponse>>> layDanhSachDanhMuc() {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(sanPhamService.layDanhSachDanhMucCongKhai()));
    }

    @GetMapping("/san-pham")
    public ResponseEntity<PhanHoiApi<Page<SanPhamTomTatResponse>>> timKiemSanPham(
            @RequestParam(required = false) Long danhMucId,
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false, defaultValue = "moi_nhat") String sapXep,
            @RequestParam(required = false, defaultValue = "0") int trang,
            @RequestParam(required = false, defaultValue = "12") int kichThuoc
    ) {
        Page<SanPhamTomTatResponse> ketQua = sanPhamService.timKiemSanPhamCongKhai(
                danhMucId, tuKhoa, sapXep, trang, kichThuoc
        );
        return ResponseEntity.ok(PhanHoiApi.thanhCong(ketQua));
    }

    @GetMapping("/san-pham/{slug}")
    public ResponseEntity<PhanHoiApi<SanPhamChiTietResponse>> layChiTietSanPham(@PathVariable String slug) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(sanPhamService.layChiTietSanPhamCongKhai(slug)));
    }

    @GetMapping("/dia-gioi/tinh-thanh")
    public ResponseEntity<PhanHoiApi<List<Map<String, Object>>>> layDanhSachTinhThanh() {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(sanPhamService.layDanhSachTinhThanhCongKhai()));
    }

    @GetMapping("/dia-gioi/phuong-xa")
    public ResponseEntity<PhanHoiApi<List<Map<String, Object>>>> layDanhSachPhuongXa(@RequestParam Long tinhThanhId) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(sanPhamService.layDanhSachPhuongXaCongKhai(tinhThanhId)));
    }
}
