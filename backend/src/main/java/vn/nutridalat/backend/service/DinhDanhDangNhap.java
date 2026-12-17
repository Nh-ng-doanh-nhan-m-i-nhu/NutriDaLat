package vn.nutridalat.backend.service;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import vn.nutridalat.backend.repository.TaiKhoanKhachHangRepository;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;

@Service
public class DinhDanhDangNhap {
    private final TaiKhoanNoiBoRepository noiBo;
    private final TaiKhoanKhachHangRepository khach;

    public DinhDanhDangNhap(TaiKhoanNoiBoRepository noiBo, TaiKhoanKhachHangRepository khach) {
        this.noiBo = noiBo;
        this.khach = khach;
    }

    public String chuanHoa(String ten) {
        String s = ten.strip().toLowerCase(Locale.ROOT);
        if (!s.matches("[+(0-9][0-9 ().-]+")) return s;
        String so = s.replaceAll("[^0-9]", "");
        if (so.length() < 9 || so.length() > 15) return s;
        return so.startsWith("84") && so.length() == 11 ? "0" + so.substring(2) : so;
    }

    public List<String> tenNoiBo(String ten) {
        if (ten.matches("[0-9]{9,15}")) {
            return noiBo.timTenDangNhapDangSo().stream()
                    .filter(t -> chuanHoa(t).equals(ten)).toList();
        }
        return noiBo.timTenDangNhapChuan(ten);
    }

    public boolean coKhach(String ten) {
        return ten.contains("@") ? khach.existsByEmailIgnoreCase(ten)
                : ten.matches("[0-9]{9,15}") && khach.existsBySoDienThoai(ten);
    }

    public boolean trungNoiBo(String email, String so) {
        return email != null && !tenNoiBo(email).isEmpty() || so != null && !tenNoiBo(so).isEmpty();
    }
}
