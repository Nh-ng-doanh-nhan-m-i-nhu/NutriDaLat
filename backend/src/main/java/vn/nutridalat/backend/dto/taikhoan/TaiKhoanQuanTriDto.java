package vn.nutridalat.backend.dto.taikhoan;

import java.time.OffsetDateTime;
import java.util.List;

public record TaiKhoanQuanTriDto(
        Long id,
        String tenDangNhap,
        String hoTen,
        String email,
        String soDienThoai,
        Boolean dangHoatDong,
        Boolean doiMatKhauLanDau,
        OffsetDateTime lanDangNhapCuoi,
        OffsetDateTime createdAt,
        List<VaiTroDto> vaiTros
) {
    public record VaiTroDto(
            Long id,
            String ma,
            String ten
    ) {}
}
