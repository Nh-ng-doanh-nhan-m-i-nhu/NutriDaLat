package vn.nutridalat.backend.dto.donhang;

import java.math.BigDecimal;

public record KetQuaDatHangResponse(
    String maDonHang,
    BigDecimal tienHang,
    BigDecimal phiVanChuyen,
    BigDecimal tongCod,
    String billToken,
    String duongDanBill,
    Short soNgayGiaoMin,
    Short soNgayGiaoMax,
    String duongDanThanhToan
) {
    public KetQuaDatHangResponse(String maDonHang, BigDecimal tienHang, BigDecimal phiVanChuyen,
                                 BigDecimal tongCod, String billToken, String duongDanBill,
                                 Short soNgayGiaoMin, Short soNgayGiaoMax) {
        this(maDonHang, tienHang, phiVanChuyen, tongCod, billToken, duongDanBill,
                soNgayGiaoMin, soNgayGiaoMax, null);
    }
}
