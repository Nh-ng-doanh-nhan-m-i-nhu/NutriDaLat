package vn.nutridalat.backend.dto.taikhoan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DatLaiMatKhauAdminRequest(
        @NotBlank(message = "Mật khẩu mới không được để trống")
        @Size(min = 6, max = 100, message = "Mật khẩu mới tối thiểu 6 ký tự")
        String matKhauMoi
) {}
