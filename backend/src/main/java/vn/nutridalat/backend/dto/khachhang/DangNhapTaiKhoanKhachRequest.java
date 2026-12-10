package vn.nutridalat.backend.dto.khachhang;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DangNhapTaiKhoanKhachRequest(
        @NotBlank @Size(max = 254) String dinhDanh,
        @NotBlank @Size(max = 72) String matKhau
) {}
