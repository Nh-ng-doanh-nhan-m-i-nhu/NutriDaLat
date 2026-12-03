package vn.nutridalat.backend.dto.donhang;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record XacNhanVietQrRequest(
        @NotNull @Positive @Digits(integer = 9, fraction = 0)
        BigDecimal soTienThucNhan
) {}
