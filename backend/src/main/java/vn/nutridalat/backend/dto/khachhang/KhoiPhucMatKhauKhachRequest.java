package vn.nutridalat.backend.dto.khachhang;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record KhoiPhucMatKhauKhachRequest(
        @NotBlank @Size(max = 254) String dinhDanh,
        @NotBlank @Pattern(regexp = "\\d{6}") String maXacMinh,
        @NotBlank @Size(min = 12, max = 72) String matKhauMoi
) {}
