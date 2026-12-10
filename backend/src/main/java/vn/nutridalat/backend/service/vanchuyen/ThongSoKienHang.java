package vn.nutridalat.backend.service.vanchuyen;

import java.math.BigDecimal;
import java.util.List;

public record ThongSoKienHang(
        int tongKhoiLuongGram,
        int chieuDaiCm,
        int chieuRongCm,
        int chieuCaoCm,
        BigDecimal giaTriKhaiGia,
        List<SanPhamKienHang> chiTiet
) {
    public record SanPhamKienHang(
            String tenSanPham,
            String sku,
            int soLuong,
            int khoiLuongGram,
            BigDecimal donGia
    ) {}
}
