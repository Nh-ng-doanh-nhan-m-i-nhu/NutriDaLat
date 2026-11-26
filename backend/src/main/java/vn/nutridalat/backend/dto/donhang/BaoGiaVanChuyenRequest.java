package vn.nutridalat.backend.dto.donhang;

import jakarta.validation.constraints.NotNull;

public record BaoGiaVanChuyenRequest(
    @NotNull(message = "Tỉnh/thành không được để trống")
    Long tinhThanhId,

    @NotNull(message = "Phường/xã không được để trống")
    Long phuongXaId,

    String diaChiChiTiet
) {}
