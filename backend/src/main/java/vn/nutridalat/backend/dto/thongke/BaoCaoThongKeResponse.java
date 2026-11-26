package vn.nutridalat.backend.dto.thongke;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record BaoCaoThongKeResponse(
        String kyBaoCao,
        String tuNgay,
        String denNgay,
        long tongDonHang,
        BigDecimal tongDoanhThu,
        long tongSanPhamDaBan,
        long soKhachHang,
        long donChoXacNhan,
        long donDangXuLy,
        long donHoanThanh,
        long donDaHuy,
        BigDecimal doanhThuCaoNhatNgay,
        List<DoanhThuNgayDto> bieuDoDoanhThu,
        List<SanPhamBanChayDto> topSanPham,
        List<DonHangGanDayDto> donHangGanDay
) {
    public record DoanhThuNgayDto(
            String ngay,
            BigDecimal doanhThu,
            long soDonHang,
            int phanTramCot
    ) {}

    public record SanPhamBanChayDto(
            Long sanPhamId,
            String tenSanPham,
            String quyCach,
            long soLuongBan,
            BigDecimal doanhThu
    ) {}

    public record DonHangGanDayDto(
            Long id,
            String maDonHang,
            String hoTenNguoiNhan,
            String soDienThoai,
            BigDecimal tongCod,
            String trangThai,
            String trangThaiThanhToan,
            OffsetDateTime createdAt
    ) {}
}
