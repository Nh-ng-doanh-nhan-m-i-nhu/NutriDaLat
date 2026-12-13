package vn.nutridalat.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.donhang.DonHangCheThongTinResponse;
import vn.nutridalat.backend.dto.donhang.TraCuuSoDienThoaiRequest;
import vn.nutridalat.backend.repository.DonHangRepository;
import vn.nutridalat.backend.service.GioiHanTanSuatService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cong-khai/don-hang")
public class TraCuuSoDienThoaiController {

    private final DonHangRepository donHangRepository;
    private final GioiHanTanSuatService gioiHanTanSuat;

    public TraCuuSoDienThoaiController(DonHangRepository donHangRepository, GioiHanTanSuatService gioiHanTanSuat) {
        this.donHangRepository = donHangRepository;
        this.gioiHanTanSuat = gioiHanTanSuat;
    }

    @PostMapping("/tra-cuu-so-dien-thoai")
    public ResponseEntity<PhanHoiApi<List<DonHangCheThongTinResponse>>> traCuu(
            @Valid @RequestBody TraCuuSoDienThoaiRequest request, HttpServletRequest servletRequest) {
        gioiHanTanSuat.kiemTraVaGhiNhan("tra-cuu:" + servletRequest.getRemoteAddr(), 8, 60,
                "Bạn đã tra cứu nhiều lần. Vui lòng thử lại sau.");

        String soDienThoai = request.soDienThoai().replaceAll("[ .()-]", "");
        if (!soDienThoai.matches("(0|\\+84)[0-9]{9}")) {
            throw new IllegalArgumentException("Số điện thoại đặt hàng không hợp lệ.");
        }

        String soNoiDia = soDienThoai.startsWith("+84") ? "0" + soDienThoai.substring(3) : soDienThoai;
        var ketQua = donHangRepository.findTop5BySoDienThoaiInOrderByCreatedAtDescIdDesc(
                        List.of(soNoiDia, "+84" + soNoiDia.substring(1))).stream()
                .map(don -> new DonHangCheThongTinResponse(
                        "**" + don.getMaDonHang().substring(Math.max(0, don.getMaDonHang().length() - 3)),
                        don.getTrangThai(),
                        cheHoTen(don.getHoTenNguoiNhan()),
                        cheSoDienThoai(don.getSoDienThoai()),
                        don.getTenTinhSnapshot() == null || don.getTenTinhSnapshot().isBlank()
                                ? "Chưa cập nhật tỉnh/thành" : don.getTenTinhSnapshot()))
                .toList();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(PhanHoiApi.thanhCong(ketQua));
    }

    private String cheHoTen(String hoTen) {
        if (hoTen == null || hoTen.isBlank()) return "***";
        String[] cacTu = hoTen.trim().split("\\s+");
        if (cacTu.length == 1) {
            String tuCuoi = cacTu[0];
            return tuCuoi.length() <= 2 ? "***" : "***" + tuCuoi.substring(tuCuoi.length() - 2);
        }
        java.util.Arrays.fill(cacTu, 0, cacTu.length - 1, "***");
        return String.join(" ", cacTu);
    }

    private String cheSoDienThoai(String soDienThoai) {
        if (soDienThoai == null || soDienThoai.length() < 4) return "***";
        return "***" + soDienThoai.substring(soDienThoai.length() - 4);
    }
}
