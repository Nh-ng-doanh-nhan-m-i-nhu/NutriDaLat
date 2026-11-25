package vn.nutridalat.backend.dto.taikhoan;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record CapNhatQuyenVaiTroRequest(
        List<@NotNull @Positive Long> quyenIds
) {}
