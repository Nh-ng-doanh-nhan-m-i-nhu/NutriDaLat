package vn.nutridalat.backend.dto.lienhe;

import java.time.OffsetDateTime;

public record LienHeQuanTriDto(
        Long id,
        String hoTen,
        String thongTinLienHe,
        String chuDe,
        String noiDung,
        String trangThai,
        Long assignedTo,
        String tenNhanVienXuLy,
        String ghiChuXuLy,
        OffsetDateTime resolvedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
