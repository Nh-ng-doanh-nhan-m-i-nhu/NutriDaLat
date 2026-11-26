package vn.nutridalat.backend.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DoiMatKhauRequest(
    @NotBlank(message = "Mật khẩu cũ không được để trống")
    String matKhauCu,

    @NotBlank(message = "Mật khẩu mới không được để trống")
    @Size(min = 8, message = "Mật khẩu mới phải có tối thiểu 8 ký tự")
    String matKhauMoi
) {}
