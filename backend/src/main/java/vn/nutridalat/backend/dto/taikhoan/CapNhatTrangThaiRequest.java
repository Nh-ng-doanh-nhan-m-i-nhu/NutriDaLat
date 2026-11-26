package vn.nutridalat.backend.dto.taikhoan;

import jakarta.validation.constraints.NotNull;

public record CapNhatTrangThaiRequest(
        @NotNull(message = "Trạng thái hoạt động không được null")
        Boolean dangHoatDong
) {}
