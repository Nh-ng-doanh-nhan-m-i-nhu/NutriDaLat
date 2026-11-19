package vn.nutridalat.backend.dto.sanpham;

import java.util.List;

public record SanPhamChiTietResponse(
    Long id,
    Long danhMucId,
    String danhMucTen,
    String danhMucSlug,
    String ten,
    String slug,
    String moTaNgan,
    String moTa,
    boolean conHang,
    List<BienTheCongKhaiResponse> bienThes,
    List<AnhSanPhamResponse> danhSachAnh
) {}
