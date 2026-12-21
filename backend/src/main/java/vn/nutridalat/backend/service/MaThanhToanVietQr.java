package vn.nutridalat.backend.service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Mã riêng 25 ký tự ASCII, tách biệt với mã đơn hàng hệ cũ. */
public final class MaThanhToanVietQr {
    private static final String TIEN_TO = "NDLP";
    private static final String BANG_CHU_CAI = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";
    private static final int DO_DAI_NGAU_NHIEN = 21;
    private static final Pattern MA_MOI = Pattern.compile(TIEN_TO + "[" + BANG_CHU_CAI + "]{21}");
    private static final Pattern NOI_DUNG = Pattern.compile(
            "(?<![A-Z0-9])(" + MA_MOI.pattern() + "|NDL-?([0-9]{6})-?([0-9]{5}))(?![A-Z0-9])");

    private MaThanhToanVietQr() {}

    static String sinh(SecureRandom random) {
        StringBuilder ma = new StringBuilder(TIEN_TO);
        for (int i = 0; i < DO_DAI_NGAU_NHIEN; i++) {
            ma.append(BANG_CHU_CAI.charAt(random.nextInt(BANG_CHU_CAI.length())));
        }
        return ma.toString();
    }

    public static boolean laMaMoi(String ma) {
        return ma != null && MA_MOI.matcher(ma).matches();
    }

    public static List<String> tachMa(String noiDung) {
        var ketQua = new ArrayList<String>(2);
        var match = NOI_DUNG.matcher(noiDung.toUpperCase(Locale.ROOT));
        while (match.find() && ketQua.size() < 2) {
            ketQua.add(match.group(2) == null ? match.group(1) : "NDL-" + match.group(2) + "-" + match.group(3));
        }
        return ketQua;
    }
}
