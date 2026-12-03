package vn.nutridalat.backend.dto.donhang;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record BaoGiaVanChuyenRequest(
    @NotNull(message = "Tỉnh/thành không được để trống")
    Long tinhThanhId,

    @NotNull(message = "Phường/xã không được để trống")
    Long phuongXaId,

    String diaChiChiTiet,

    String maHangVanChuyen,

    String maDichVuVanChuyen,

    String phuongThucThanhToan,

    @Valid
    List<TaoDonHangRequest.DongHangDatDto> danhSachDongHang
) {
    public BaoGiaVanChuyenRequest(Long tinhThanhId, Long phuongXaId, String diaChiChiTiet) {
        this(tinhThanhId, phuongXaId, diaChiChiTiet, null, null, "COD", null);
    }
}
