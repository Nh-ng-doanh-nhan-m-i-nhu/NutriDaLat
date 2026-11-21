package vn.nutridalat.backend.dto.taikhoan;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CapNhatVaiTroRequest(
        @NotEmpty(message = "Danh sách vai trò không được rỗng")
        List<Long> vaiTroIds
) {}
