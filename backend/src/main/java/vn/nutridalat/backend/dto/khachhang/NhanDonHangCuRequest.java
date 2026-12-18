package vn.nutridalat.backend.dto.khachhang;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NhanDonHangCuRequest(
        @NotBlank @Size(max = 32) String maDonHang,
        @NotBlank @Size(max = 256) String tokenBill
) {}
