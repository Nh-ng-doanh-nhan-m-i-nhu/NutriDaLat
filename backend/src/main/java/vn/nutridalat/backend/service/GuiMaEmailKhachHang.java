package vn.nutridalat.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GuiMaEmailKhachHang {
    private final GuiEmailHeThong email;

    public GuiMaEmailKhachHang(GuiEmailHeThong email) {
        this.email = email;
    }

    public boolean khaDung() {
        return email.daCauHinh();
    }

    public void gui(String diaChiNhan, String ma, String mucDich, String khoaGui) {
        String chuDe = "KHOI_PHUC_MAT_KHAU".equals(mucDich) ? "Khôi phục mật khẩu" : "Xác minh tài khoản";
        String noiDung = chuDe + " NutriDaLat\n\nMã của bạn: " + ma
                + "\nMã hết hạn sau 15 phút. Vui lòng giữ mã riêng tư.";
        if (!email.gui(diaChiNhan, "NutriDaLat · " + chuDe, noiDung, khoaGui)) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa gửi được mã qua email. Vui lòng thử lại.");
        }
    }
}
