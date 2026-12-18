package vn.nutridalat.backend.dto.donhang;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

public record BaoGiaVanChuyenResponse(
    BigDecimal phiVanChuyen,
    String phuongThucTinhPhi,
    BigDecimal khoangCachKm,
    String nguonKhoangCach,
    Short soNgayMin,
    Short soNgayMax,
    String quoteToken,
    String thongBaoGeoapify,
    String maHangVanChuyen,
    String tenHangVanChuyen,
    String maDichVuVanChuyen,
    String tenDichVuVanChuyen,
    Integer khoiLuongGram,
    OffsetDateTime thoiGianGiaoDuKien,
    List<LuaChonDichVuVanChuyenDto> danhSachLuaChon,
    List<HangKhongKhaDungDto> hangKhongKhaDung
) {
    public BaoGiaVanChuyenResponse(
            BigDecimal phiVanChuyen,
            String phuongThucTinhPhi,
            BigDecimal khoangCachKm,
            String nguonKhoangCach,
            Short soNgayMin,
            Short soNgayMax,
            String quoteToken,
            String thongBaoGeoapify
    ) {
        this(phiVanChuyen, phuongThucTinhPhi, khoangCachKm, nguonKhoangCach,
                soNgayMin, soNgayMax, quoteToken, thongBaoGeoapify,
                "NOI_BO", "Giao hàng nội bộ NutriDaLat", "TIEU_CHUAN",
                "Giao hàng tiêu chuẩn NutriDaLat", null, null,
                Collections.emptyList(), Collections.emptyList());
    }
}
