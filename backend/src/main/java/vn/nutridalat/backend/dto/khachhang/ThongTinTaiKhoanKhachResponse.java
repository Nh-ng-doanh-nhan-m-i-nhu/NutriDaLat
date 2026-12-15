package vn.nutridalat.backend.dto.khachhang;

import java.time.OffsetDateTime;

public record ThongTinTaiKhoanKhachResponse(
        Long id,
        String email,
        String soDienThoai,
        String hoTen,
        boolean emailDaXacMinh,
        boolean soDienThoaiDaXacMinh,
        OffsetDateTime createdAt
) {}
