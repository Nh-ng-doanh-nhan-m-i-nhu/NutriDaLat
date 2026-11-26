package vn.nutridalat.backend.dto.nhanxet;

import java.time.OffsetDateTime;

public record NhanXetQuanTriResponse(
        Long id,
        Long chiTietDonHangId,
        String noiDung,
        String trangThai,
        OffsetDateTime createdAt,
        OffsetDateTime reviewedAt,
        Long reviewerTaiKhoanId,
        String lyDoTuChoi,
        int soLuongAnh
) {
}