package vn.nutridalat.backend.dto.sanpham;

import java.util.List;

public record TrangChuResponse(
    List<BannerDto> banners,
    List<DanhMucResponse> danhMucs,
    List<SanPhamTomTatResponse> sanPhamNoiBat,
    Object cauHinhGiaoDien
) {
    public record BannerDto(
        Long id,
        String ten,
        String imageKey,
        String altText,
        String linkUrl,
        Integer thuTu
    ) {}
}
