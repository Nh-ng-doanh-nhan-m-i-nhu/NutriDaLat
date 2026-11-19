package vn.nutridalat.backend.dto.auth;

import java.util.List;

public record ThongTinNguoiDungResponse(
    Long id,
    String tenDangNhap,
    String hoTen,
    String email,
    String soDienThoai,
    List<String> vaiTros,
    List<String> quyens,
    boolean doiMatKhauLanDau
) {}
