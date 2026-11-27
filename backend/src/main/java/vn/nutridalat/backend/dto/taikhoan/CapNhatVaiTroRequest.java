package vn.nutridalat.backend.dto.taikhoan;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record CapNhatVaiTroRequest(
        @NotEmpty(message = "Danh sách vai trò không được rỗng")
        List<@NotNull @Positive Long> vaiTroIds
) {}
