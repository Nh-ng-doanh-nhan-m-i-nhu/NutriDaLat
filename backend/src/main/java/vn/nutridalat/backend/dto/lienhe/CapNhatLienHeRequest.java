package vn.nutridalat.backend.dto.lienhe;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CapNhatLienHeRequest(
        @NotBlank(message = "Vui lòng chọn trạng thái xử lý")
        @Pattern(regexp = "CHO_XU_LY|DANG_XU_LY|DA_XU_LY", message = "Trạng thái xử lý không hợp lệ")
        String trangThai,

        @Size(max = 3000, message = "Ghi chú xử lý tối đa 3000 ký tự")
        String ghiChuXuLy,

        Long assignedTo
) {
}
