package vn.nutridalat.backend.dto.taikhoan;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CapNhatThongTinTaiKhoanRequest(
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 180, message = "Họ tên tối đa 180 ký tự")
        String hoTen,

        @Email(message = "Email không đúng định dạng")
        @Size(max = 254, message = "Email tối đa 254 ký tự")
        String email,

        @Size(max = 30, message = "Số điện thoại tối đa 30 ký tự")
        String soDienThoai
) {}
