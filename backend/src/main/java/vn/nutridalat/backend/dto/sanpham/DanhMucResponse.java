package vn.nutridalat.backend.dto.sanpham;

public record DanhMucResponse(
    Long id,
    String ten,
    String slug,
    String moTa,
    Integer thuTu
) {}
