package vn.nutridalat.backend.dto.khuyenmai;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record KhuyenMaiDto(
        Long id,
        String maKhuyenMai,
        String tenKhuyenMai,
        String moTa,
        BigDecimal phanTramGiam,
        BigDecimal soTienGiam,
        BigDecimal donToiThieu,
        BigDecimal giamToiDa,
        OffsetDateTime ngayBatDau,
        OffsetDateTime ngayKetThuc,
        Boolean kichHoat,
        boolean hopLeHienTai,
        boolean chiThanhVien,
        OffsetDateTime createdAt
) {}
