package vn.nutridalat.backend.dto.taikhoan;

import java.util.List;

public record CapNhatQuyenVaiTroRequest(
        List<Long> quyenIds
) {}
