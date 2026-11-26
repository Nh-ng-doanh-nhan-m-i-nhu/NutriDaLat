package vn.nutridalat.backend.dto.donhang;

import java.math.BigDecimal;

public record BaoGiaVanChuyenResponse(
    BigDecimal phiVanChuyen,
    String phuongThucTinhPhi,
    BigDecimal khoangCachKm,
    String nguonKhoangCach,
    Short soNgayMin,
    Short soNgayMax,
    String quoteToken,
    String thongBaoGeoapify
) {}
