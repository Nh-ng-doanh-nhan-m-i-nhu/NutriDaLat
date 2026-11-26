package vn.nutridalat.backend.dto.khuyenmai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record LuuKhuyenMaiRequest(
        Long id,
        @NotBlank(message = "Mã khuyến mãi không được để trống")
        String maKhuyenMai,
        @NotBlank(message = "Tên khuyến mãi không được để trống")
        String tenKhuyenMai,
        String moTa,
        BigDecimal phanTramGiam,
        BigDecimal soTienGiam,
        BigDecimal donToiThieu,
        BigDecimal giamToiDa,
        @NotNull(message = "Ngày bắt đầu không được để trống")
        OffsetDateTime ngayBatDau,
        @NotNull(message = "Ngày kết thúc không được để trống")
        OffsetDateTime ngayKetThuc,
        Boolean kichHoat
) {}
