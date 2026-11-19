package vn.nutridalat.backend.dto.donhang;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DongHangHoanRequest(
    @NotNull Long chiTietDonHangId,
    @NotNull Long bienTheId,
    @NotNull @Min(0) Integer soLuongThucNhan,
    @NotNull @Min(0) Integer soLuongDatChuan,
    @NotNull @Min(0) Integer soLuongKhongDat,
    String lyDoPhanLoai
) {}
