package vn.nutridalat.backend.service.vanchuyen;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ChuanHoaDiaGioiHelper {

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern MULTI_SPACES = Pattern.compile("\\s+");

    private ChuanHoaDiaGioiHelper() {}

    public static String chuanHoaKhongDau(String input) {
        if (input == null) {
            return "";
        }
        String nfd = Normalizer.normalize(input, Normalizer.Form.NFD);
        String noAccent = COMBINING_MARKS.matcher(nfd).replaceAll("")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .trim();
        return MULTI_SPACES.matcher(noAccent).replaceAll(" ");
    }

    public static String rutGonTenTinh(String tenTinh) {
        String s = chuanHoaKhongDau(tenTinh);
        s = s.replaceFirst("^(thanh pho|tp\\.?|tinh)\\s+", "");
        if ("ho chi minh".equals(s) || "tp ho chi minh".equals(s) || "tphcm".equals(s)) {
            return "ho chi minh";
        }
        return s.trim();
    }

    public static String rutGonTenPhuongXa(String tenXa) {
        String s = chuanHoaKhongDau(tenXa);
        s = s.replaceAll("\\s*\\([^)]*\\)", "");
        s = s.replaceFirst("^(phuong|xa|thi tran|dac khu)\\s+", "");
        return s.trim();
    }

    public static boolean khopTenTinh(String tenNoiBo, String tenDoiTac) {
        String a = rutGonTenTinh(tenNoiBo);
        String b = rutGonTenTinh(tenDoiTac);
        return !a.isEmpty() && !b.isEmpty() && (a.equals(b) || a.contains(b) || b.contains(a));
    }

    public static boolean khopTenPhuongXa(String tenNoiBo, String tenDoiTac) {
        String a = rutGonTenPhuongXa(tenNoiBo);
        String b = rutGonTenPhuongXa(tenDoiTac);
        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }
        return a.equals(b) || chuanHoaKhongDau(tenNoiBo).equals(chuanHoaKhongDau(tenDoiTac));
    }
}
