package vn.nutridalat.backend.dto.lienhe;

import java.time.OffsetDateTime;

public record GuiLienHeResponse(
        Long id,
        String trangThai,
        OffsetDateTime thoiGianTiepNhan
) {
}
