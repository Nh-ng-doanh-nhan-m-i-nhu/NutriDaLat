package vn.nutridalat.backend.dto.khuyenmai;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record LuuKhuyenMaiRequest(
        Long id,
        @NotBlank(message = "Mã khuyến mãi không được để trống")
        @Size(max = 50) String maKhuyenMai,
        @NotBlank(message = "Tên khuyến mãi không được để trống")
        @Size(max = 180) String tenKhuyenMai,
        @Size(max = 500) String moTa,
        @DecimalMin("0.01") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal phanTramGiam,
        @DecimalMin("1") @Digits(integer = 14, fraction = 0) BigDecimal soTienGiam,
        @DecimalMin("0") @Digits(integer = 14, fraction = 0) BigDecimal donToiThieu,
        @DecimalMin("1") @Digits(integer = 14, fraction = 0) BigDecimal giamToiDa,
        @NotNull(message = "Ngày bắt đầu không được để trống")
        OffsetDateTime ngayBatDau,
        @NotNull(message = "Ngày kết thúc không được để trống")
        OffsetDateTime ngayKetThuc,
        Boolean kichHoat,
        Boolean chiThanhVien
) {
    public LuuKhuyenMaiRequest(Long id, String ma, String ten, String moTa, BigDecimal phanTram, BigDecimal soTien,
                              BigDecimal toiThieu, BigDecimal toiDa, OffsetDateTime batDau, OffsetDateTime ketThuc,
                              Boolean kichHoat) {
        this(id, ma, ten, moTa, phanTram, soTien, toiThieu, toiDa, batDau, ketThuc, kichHoat, null);
    }
}
