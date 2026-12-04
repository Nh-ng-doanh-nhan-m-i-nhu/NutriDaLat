package vn.nutridalat.backend.dto.khachhang;

public record CapNhatHoSoKhachResponse(
        ThongTinTaiKhoanKhachResponse taiKhoan,
        String token,
        String loaiToken,
        long thoiHanGiay
) {}
