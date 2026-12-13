package vn.nutridalat.backend.dto.khachhang;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record DonHangKhachHangResponse(
        Long id,
        String maDonHang,
        String trangThai,
        String trangThaiVanChuyen,
        String trangThaiThanhToan,
        BigDecimal tienHang,
        BigDecimal tienGiamGia,
        BigDecimal phiVanChuyen,
        BigDecimal tongThanhToan,
        String phuongThucThanhToan,
        Short soNgayGiaoMin,
        Short soNgayGiaoMax,
        OffsetDateTime createdAt,
        OffsetDateTime deliveredAt,
        List<DongHang> danhSachDongHang
) {
    public record DongHang(Long id, String tenSanPham, String quyCach, Integer soLuong,
                           BigDecimal donGia, BigDecimal thanhTien) {}
}
