package vn.nutridalat.backend.dto.taikhoan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.util.List;

public record TaoTaiKhoanRequest(
        @NotBlank(message = "Tên đăng nhập không được để trống")
        @Size(min = 3, max = 50, message = "Tên đăng nhập từ 3 đến 50 ký tự")
        String tenDangNhap,

        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(min = 6, max = 100, message = "Mật khẩu tối thiểu 6 ký tự")
        String matKhau,

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 180, message = "Họ tên tối đa 180 ký tự")
        String hoTen,

        @Email(message = "Email không đúng định dạng")
        @Size(max = 254, message = "Email tối đa 254 ký tự")
        String email,

        @Size(max = 30, message = "Số điện thoại tối đa 30 ký tự")
        String soDienThoai,

        @NotEmpty(message = "Cần gán ít nhất một vai trò")
        List<@NotNull @Positive Long> vaiTroIds
) {}
