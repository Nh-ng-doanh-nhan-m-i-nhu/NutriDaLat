package vn.nutridalat.backend.dto.khuyenmai;

import java.math.BigDecimal;

public record KiemTraKhuyenMaiResponse(
        boolean hopLe,
        String thongBao,
        String maKhuyenMai,
        String tenKhuyenMai,
        BigDecimal phanTramGiam,
        BigDecimal soTienGiam,
        BigDecimal donToiThieu,
        BigDecimal giamToiDa,
        BigDecimal tienGiamThucTe,
        BigDecimal tongTienSauGiam
) {
    public static KiemTraKhuyenMaiResponse thatBai(String thongBao) {
        return new KiemTraKhuyenMaiResponse(
                false, thongBao, null, null, null, null, null, null,
                BigDecimal.ZERO, BigDecimal.ZERO
        );
    }
}
