package vn.nutridalat.backend.dto.donhang;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record XacNhanVietQrRequest(
        @NotNull @Positive @Digits(integer = 9, fraction = 0)
        BigDecimal soTienThucNhan,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._/-]{1,64}",
                message = "Mã giao dịch ngân hàng không hợp lệ")
        String maGiaoDich
) {}
