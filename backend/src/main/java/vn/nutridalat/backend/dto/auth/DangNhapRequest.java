package vn.nutridalat.backend.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record DangNhapRequest(
    @NotBlank(message = "Tên đăng nhập không được để trống")
    @jakarta.validation.constraints.Size(max = 254) String tenDangNhap,

    @NotBlank(message = "Mật khẩu không được để trống")
    @jakarta.validation.constraints.Size(max = 100) String matKhau
) {}
