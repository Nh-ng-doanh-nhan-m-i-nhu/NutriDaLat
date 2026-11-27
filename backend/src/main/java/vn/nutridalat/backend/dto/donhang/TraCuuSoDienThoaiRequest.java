package vn.nutridalat.backend.dto.donhang;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TraCuuSoDienThoaiRequest(
        @NotBlank(message = "Vui lòng nhập số điện thoại đặt hàng")
        @Size(max = 30, message = "Số điện thoại không hợp lệ")
        String soDienThoai
) {}
