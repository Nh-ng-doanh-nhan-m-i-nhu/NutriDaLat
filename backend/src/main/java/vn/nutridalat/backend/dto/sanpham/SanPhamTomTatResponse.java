package vn.nutridalat.backend.dto.sanpham;

import java.math.BigDecimal;

public record SanPhamTomTatResponse(
    Long id,
    String ten,
    String slug,
    String moTaNgan,
    String danhMucTen,
    String danhMucSlug,
    BigDecimal giaThapNhat,
    String anhDaiDien,
    boolean conHang
) {}
