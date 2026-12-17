package vn.nutridalat.backend.dto.donhang;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record DonHangQuanTriDto(
    Long id,
    String maDonHang,
    String hoTenNguoiNhan,
    String soDienThoai,
    String diaChiChiTiet,
    String tenPhuongXa,
    String tenTinhThanh,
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
    OffsetDateTime confirmedAt,
    OffsetDateTime handedToCarrierAt,
    OffsetDateTime deliveredAt,
    OffsetDateTime cancelledAt,
    List<DongHangDto> danhSachDongHang,
    List<LichSuDto> lichSuThaoTac,
    String maHangVanChuyen,
    String tenHangVanChuyen,
    String maDichVuVanChuyen,
    String tenDichVuVanChuyen,
    String maVanDonDoiTac,
    String trangThaiVanDonDoiTac,
    String duongDanInNhan,
    Integer khoiLuongGram,
    OffsetDateTime thoiGianGiaoDuKien,
    boolean vietQrThuNghiem,
    String tenHangTrenBienNhan,
    String maVanDonTrenBienNhan,
    OffsetDateTime ghiNhanVanDonAt,
    OffsetDateTime thoiDiemXacNhanThanhToan,
    TongHopHoanDto tongHopHangHoan
) {
    public DonHangQuanTriDto(
            Long id, String maDonHang, String hoTenNguoiNhan, String soDienThoai,
            String diaChiChiTiet, String tenPhuongXa, String tenTinhThanh, String ghiChuGiaoHang,
            String trangThai, BigDecimal tienHang, String maKhuyenMai, BigDecimal tienGiamGia,
            BigDecimal phiVanChuyen, BigDecimal tongCod, String phuongThucThanhToan,
            String trangThaiThanhToan, Short soNgayGiaoMin, Short soNgayGiaoMax,
            OffsetDateTime createdAt, OffsetDateTime confirmedAt, OffsetDateTime handedToCarrierAt,
            OffsetDateTime deliveredAt, OffsetDateTime cancelledAt,
            List<DongHangDto> danhSachDongHang, List<LichSuDto> lichSuThaoTac
    ) {
        this(id, maDonHang, hoTenNguoiNhan, soDienThoai, diaChiChiTiet, tenPhuongXa, tenTinhThanh,
                ghiChuGiaoHang, trangThai, tienHang, maKhuyenMai, tienGiamGia, phiVanChuyen, tongCod,
                phuongThucThanhToan, trangThaiThanhToan, soNgayGiaoMin, soNgayGiaoMax,
                createdAt, confirmedAt, handedToCarrierAt, deliveredAt, cancelledAt,
                danhSachDongHang, lichSuThaoTac,
                "NOI_BO", null, null, null, null, null, null, null, null, false, null, null, null, null, null);
    }

    public record TongHopHoanDto(long soLuongThucNhan, long soLuongDatChuan, long soLuongKhongDat) {}

    public record DongHangDto(
        Long id,
        Long bienTheId,
        String tenSanPham,
        String tenBienThe,
        String sku,
        String quyCach,
        Integer soLuong,
        BigDecimal donGia,
        BigDecimal thanhTien
    ) {}

    public record LichSuDto(
        Long id,
        String trangThaiCu,
        String trangThaiMoi,
        String hanhDong,
        String lyDo,
        String nguonThaoTac,
        Long actorTaiKhoanId,
        OffsetDateTime createdAt
    ) {}
}
