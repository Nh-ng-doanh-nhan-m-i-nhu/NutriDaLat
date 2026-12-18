package vn.nutridalat.backend.dto.donhang;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record TraCuuBillResponse(
    String maDonHang,
    String hoTenNguoiNhan,
    String soDienThoaiMasked, // D-02: Che số điện thoại 098***1234
    String diaChiDayDu,
    String ghiChuGiaoHang,
    String trangThai,
    BigDecimal tienHang,
    String maKhuyenMai,
    BigDecimal tienGiamGia,
    BigDecimal phiVanChuyen,
    BigDecimal tongCod,
    String phuongThucThanhToan,
    String trangThaiThanhToan,
    Short soNgayGiaoMin,
    Short soNgayGiaoMax,
    OffsetDateTime createdAt,
    OffsetDateTime deliveredAt,
    List<DongHangChiTietDto> danhSachDongHang,
    String maHangVanChuyen,
    String tenHangVanChuyen,
    String tenDichVuVanChuyen,
    String maVanDonDoiTac,
    String trangThaiVanDonDoiTac,
    OffsetDateTime thoiGianGiaoDuKien,
    boolean vietQrThuNghiem,
    String tenHangTrenBienNhan,
    String maVanDonTrenBienNhan,
    OffsetDateTime ghiNhanVanDonAt,
    OffsetDateTime thoiDiemXacNhanThanhToan,
    List<MocDonHangDto> lichSuXuLy
) {
    public TraCuuBillResponse(
            String maDonHang, String hoTenNguoiNhan, String soDienThoaiMasked,
            String diaChiDayDu, String ghiChuGiaoHang, String trangThai,
            BigDecimal tienHang, String maKhuyenMai, BigDecimal tienGiamGia,
            BigDecimal phiVanChuyen, BigDecimal tongCod, String phuongThucThanhToan,
            String trangThaiThanhToan, Short soNgayGiaoMin, Short soNgayGiaoMax,
            OffsetDateTime createdAt, OffsetDateTime deliveredAt,
            List<DongHangChiTietDto> danhSachDongHang
    ) {
        this(maDonHang, hoTenNguoiNhan, soDienThoaiMasked, diaChiDayDu, ghiChuGiaoHang, trangThai,
                tienHang, maKhuyenMai, tienGiamGia, phiVanChuyen, tongCod, phuongThucThanhToan,
                trangThaiThanhToan, soNgayGiaoMin, soNgayGiaoMax, createdAt, deliveredAt, danhSachDongHang,
                "NOI_BO", null, null, null, null, null, false, null, null, null, null, List.of());
    }

    public record MocDonHangDto(String trangThai, OffsetDateTime thoiDiem) {}

    public record DongHangChiTietDto(
        Long chiTietDonHangId,
        String tenSanPham,
        String tenBienThe,
        String sku,
        String quyCach,
        Integer soLuong,
        BigDecimal donGia,
        BigDecimal thanhTien,
        String reviewToken // Chỉ hiển thị khi đơn GIAO_THANH_CONG và trong vòng 24h
    ) {}
}
