package vn.nutridalat.backend.dto.donhang;

import jakarta.validation.constraints.*;
import java.util.List;

public record GuiNhanXetRequest(
    @NotBlank(message = "Token nhận xét không được để trống")
    String tokenNhanXet,

    @NotNull(message = "Mã dòng chi tiết đơn hàng không được để trống")
    Long chiTietDonHangId,

    @NotBlank(message = "Số điện thoại đặt hàng không được để trống (D-03 Phương án 2)")
    @Pattern(regexp = "^(0|\\+84)[0-9]{9}$", message = "Số điện thoại không đúng định dạng 10 chữ số")
    String soDienThoai,

    @NotBlank(message = "Nội dung nhận xét không được để trống")
    @Size(min = 5, max = 2000, message = "Nội dung nhận xét từ 5 đến 2.000 ký tự")
    String noiDung,

    @Size(max = 3, message = "Tối đa 3 hình ảnh đính kèm (BR-023)")
    List<AnhNhanXetDto> danhSachAnh
) {
    public record AnhNhanXetDto(
        @NotBlank String objectKey,
        @Min(1) @Max(3) short thuTu,
        @NotBlank String mimeType,
        @Min(1) long kichThuocBytes
    ) {}
}
