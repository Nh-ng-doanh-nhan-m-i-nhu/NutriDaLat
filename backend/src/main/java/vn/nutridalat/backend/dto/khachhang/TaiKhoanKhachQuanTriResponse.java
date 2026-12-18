package vn.nutridalat.backend.dto.khachhang;

import java.time.OffsetDateTime;

public record TaiKhoanKhachQuanTriResponse(
        Long id,
        String hoTen,
        String email,
        String soDienThoai,
        boolean daXacMinh,
        boolean dangHoatDong,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {}
