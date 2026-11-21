package vn.nutridalat.backend.dto.taikhoan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
        String hoTen,

        String email,
        String soDienThoai,

        @NotEmpty(message = "Cần gán ít nhất một vai trò")
        List<Long> vaiTroIds
) {}
