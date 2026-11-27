package vn.nutridalat.backend.dto.donhang;

import java.math.BigDecimal;

public record VietQrResponse(
        String thuongHieu,
        String nganHang,
        String soTaiKhoan,
        String tenChuTaiKhoan,
        BigDecimal soTien,
        String noiDungChuyenKhoan,
        String anhQr,
        boolean moPhong
) {}
