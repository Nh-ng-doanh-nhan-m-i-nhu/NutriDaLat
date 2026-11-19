package vn.nutridalat.backend.dto.sanpham;

public record AnhSanPhamResponse(
    Long id,
    String objectKey,
    String altText,
    Integer thuTu,
    Boolean laAnhDaiDien
) {}
