package vn.nutridalat.backend.dto.khachhang;

public record KetQuaXacThucKhachResponse(
        String thongBao,
        String token,
        String loaiToken,
        long thoiHanGiay,
        ThongTinTaiKhoanKhachResponse taiKhoan
) {}
