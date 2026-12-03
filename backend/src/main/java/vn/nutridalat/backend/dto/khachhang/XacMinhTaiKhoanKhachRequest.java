package vn.nutridalat.backend.dto.khachhang;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record XacMinhTaiKhoanKhachRequest(
        @NotBlank @Size(max = 254) String dinhDanh,
        @NotBlank @Pattern(regexp = "\\d{6}") String maXacMinh,
        @NotBlank @Pattern(regexp = "EMAIL|SO_DIEN_THOAI") String kenh
) {}
