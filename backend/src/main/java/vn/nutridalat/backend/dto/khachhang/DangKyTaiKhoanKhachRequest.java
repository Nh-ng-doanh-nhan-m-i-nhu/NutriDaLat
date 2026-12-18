package vn.nutridalat.backend.dto.khachhang;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DangKyTaiKhoanKhachRequest(
        @Email @Size(max = 254) String email,
        @Size(max = 30) String soDienThoai,
        @NotBlank @Size(min = 12, max = 72) String matKhau,
        @NotBlank @Size(max = 180) String hoTen
) {}
