package vn.nutridalat.backend.dto.lienhe;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GuiLienHeRequest(
        @NotBlank(message = "Vui lòng nhập họ tên")
        @Size(max = 180, message = "Họ tên tối đa 180 ký tự")
        String hoTen,

        @NotBlank(message = "Vui lòng nhập thông tin liên hệ")
        @Size(max = 254, message = "Thông tin liên hệ tối đa 254 ký tự")
        String thongTinLienHe,

        @NotBlank(message = "Vui lòng nhập chủ đề")
        @Size(max = 200, message = "Chủ đề tối đa 200 ký tự")
        String chuDe,

        @NotBlank(message = "Vui lòng nhập nội dung liên hệ")
        @Size(max = 5000, message = "Nội dung tối đa 5000 ký tự")
        String noiDung
) {
}
