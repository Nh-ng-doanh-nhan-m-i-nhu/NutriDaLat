package vn.nutridalat.backend.dto.auth;

import java.util.List;

public record DangNhapResponse(
    String token,
    String loaiToken,
    Long thoiHanGiay,
    Long id,
    String tenDangNhap,
    String hoTen,
    String email,
    List<String> vaiTros,
    List<String> quyens,
    boolean doiMatKhauLanDau
) {}
