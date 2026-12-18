package vn.nutridalat.backend.dto.donhang;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record LuaChonDichVuVanChuyenDto(
    String maHangVanChuyen,
    String tenHangVanChuyen,
    String maDichVuVanChuyen,
    String tenDichVuVanChuyen,
    BigDecimal phiVanChuyen,
    String phuongThucTinhPhi,
    BigDecimal khoangCachKm,
    String nguonKhoangCach,
    Short soNgayMin,
    Short soNgayMax,
    OffsetDateTime thoiGianGiaoDuKien,
    String quoteToken,
    String moTaDichVu
) {}
