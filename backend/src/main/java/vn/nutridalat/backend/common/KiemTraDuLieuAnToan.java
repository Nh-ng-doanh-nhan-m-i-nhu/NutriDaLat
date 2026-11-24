package vn.nutridalat.backend.common;

import java.net.URI;
import java.util.regex.Pattern;

/**
 * Tiện ích kiểm tra dữ liệu đầu vào an toàn (FR-018, FR-037, FR-038, SEC-008, SEC-010).
 */
public final class KiemTraDuLieuAnToan {

    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<\\s*/?\\s*[a-zA-Z!/?][^>]*>");
    private static final Pattern EVENT_HANDLER_PATTERN = Pattern.compile("(?i)\\bon[a-z]{2,20}\\s*=");
    private static final Pattern DANGEROUS_SCHEME_PATTERN = Pattern.compile("(?i)(javascript|vbscript|data\\s*:\\s*text/html)\\s*:");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE_PATTERN = Pattern.compile("(?:\\+?84|0)(?:[\\s.-]*\\d){8,10}");

    private KiemTraDuLieuAnToan() {
    }

    /**
     * Kiểm tra chuỗi văn bản không chứa thẻ HTML, script hoặc thuộc tính sự kiện nguy hiểm.
     */
    public static String kiemTraVanBanAnToan(String giaTri, String tenTruong) {
        if (giaTri == null) {
            return null;
        }
        String chuanHoa = giaTri.trim();
        if (chuanHoa.isEmpty()) {
            return null;
        }
        if (coDuLieuNguyHiem(chuanHoa)) {
            throw new IllegalArgumentException(tenTruong + " chứa ký tự hoặc mã định dạng không được phép.");
        }
        return chuanHoa;
    }

    public static boolean coDuLieuNguyHiem(String giaTri) {
        if (giaTri == null || giaTri.isBlank()) {
            return false;
        }
        if (giaTri.indexOf('\0') >= 0) {
            return true;
        }
        return HTML_TAG_PATTERN.matcher(giaTri).find()
                || EVENT_HANDLER_PATTERN.matcher(giaTri).find()
                || DANGEROUS_SCHEME_PATTERN.matcher(giaTri).find();
    }

    /**
     * Xác thực thông tin liên hệ chứa ít nhất một email hợp lệ hoặc số điện thoại hợp lệ.
     */
    public static String kiemTraThongTinLienHe(String giaTri) {
        String chuanHoa = kiemTraVanBanAnToan(giaTri, "Thông tin liên hệ");
        if (chuanHoa == null) {
            throw new IllegalArgumentException("Vui lòng nhập thông tin liên hệ (email hoặc số điện thoại).");
        }
        boolean coEmail = EMAIL_PATTERN.matcher(chuanHoa).find();
        boolean coSdt = PHONE_PATTERN.matcher(chuanHoa).find();
        if (!coEmail && !coSdt) {
            throw new IllegalArgumentException("Thông tin liên hệ phải bao gồm số điện thoại hoặc email hợp lệ.");
        }
        return chuanHoa;
    }

    /**
     * Kiểm tra đường dẫn nội bộ (/...) hoặc HTTPS hợp lệ (chống open-redirect / javascript: URI).
     */
    public static String kiemTraDuongDanAnToan(String duongDan) {
        if (duongDan == null || duongDan.isBlank()) {
            return null;
        }
        String giaTri = duongDan.trim();
        if (coDuLieuNguyHiem(giaTri)) {
            throw new IllegalArgumentException("Đường dẫn chứa nội dung không hợp lệ.");
        }
        try {
            URI uri = URI.create(giaTri);
            if (giaTri.startsWith("/") && !giaTri.startsWith("//") && !giaTri.startsWith("/\\")
                    && uri.getRawAuthority() == null) {
                return giaTri;
            }
            if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null) {
                return giaTri;
            }
        } catch (IllegalArgumentException ignored) {
            // Sẽ báo lỗi thống nhất bên dưới
        }
        throw new IllegalArgumentException("Dùng đường dẫn nội bộ bắt đầu bằng / hoặc địa chỉ HTTPS hợp lệ.");
    }
}
