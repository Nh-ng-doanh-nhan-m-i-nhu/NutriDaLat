package vn.nutridalat.backend.service.vanchuyen;

import java.util.Locale;
import java.util.Set;

/**
 * Chuẩn hóa trạng thái vận đơn giữa các hãng và bảo vệ thứ tự tiến triển trạng thái (không làm lùi trạng thái).
 */
public final class TrangThaiVanDonHelper {

    public static final String CHUA_TAO = "CHUA_TAO";
    public static final String DANG_XU_LY = "DANG_XU_LY";
    public static final String CHO_LAY_HANG = "CHO_LAY_HANG";
    public static final String DANG_LUAN_CHUYEN = "DANG_LUAN_CHUYEN";
    public static final String DANG_GIAO = "DANG_GIAO";
    public static final String GIAO_THAT_BAI = "GIAO_THAT_BAI";
    public static final String DANG_HOAN = "DANG_HOAN";
    public static final String GIAO_THANH_CONG = "GIAO_THANH_CONG";
    public static final String DA_HOAN = "DA_HOAN";
    public static final String DA_HUY = "DA_HUY";

    private static final Set<String> TRANG_THAI_CHUAN_HOP_LE = Set.of(
            CHUA_TAO, DANG_XU_LY, CHO_LAY_HANG, DANG_LUAN_CHUYEN,
            DANG_GIAO, GIAO_THAT_BAI, DANG_HOAN, GIAO_THANH_CONG, DA_HOAN, DA_HUY
    );

    private static final Set<String> TRANG_THAI_KET_THUC = Set.of(
            GIAO_THANH_CONG, DA_HOAN, DA_HUY
    );

    private TrangThaiVanDonHelper() {}

    public static String chuanHoa(String maHang, String trangThaiTho) {
        if (trangThaiTho == null || trangThaiTho.isBlank()) {
            return CHUA_TAO;
        }
        String chuan = trangThaiTho.trim().toUpperCase(Locale.ROOT);
        if ("DA_HOAN_HANG".equals(chuan)) {
            return DA_HOAN;
        }
        if ("CHO_HOAN_HANG".equals(chuan)) {
            return DANG_HOAN;
        }
        if ("HOAN_TAT".equals(chuan)) {
            return GIAO_THANH_CONG;
        }
        if (TRANG_THAI_CHUAN_HOP_LE.contains(chuan)) {
            return chuan;
        }

        String hang = maHang != null ? maHang.trim().toUpperCase(Locale.ROOT) : "";
        if ("GHN".equals(hang)) {
            return GhnCongVanChuyen.chuanHoaTrangThaiGhn(trangThaiTho);
        }
        if ("GHTK".equals(hang)) {
            try {
                int statusId = Integer.parseInt(trangThaiTho.trim());
                return GhtkCongVanChuyen.chuanHoaTrangThaiGhtk(statusId);
            } catch (NumberFormatException ignored) {
                // Fallback sang map chuỗi thông dụng bên dưới
            }
        }

        return switch (trangThaiTho.trim().toLowerCase(Locale.ROOT)) {
            case "ready_to_pick", "picking", "money_collect_picking" -> CHO_LAY_HANG;
            case "picked", "storing", "transporting", "sorting" -> DANG_LUAN_CHUYEN;
            case "delivering", "money_collect_delivering" -> DANG_GIAO;
            case "delivered" -> GIAO_THANH_CONG;
            case "delivery_fail" -> GIAO_THAT_BAI;
            case "waiting_to_return", "return", "return_transporting", "return_sorting", "returning" -> DANG_HOAN;
            case "returned" -> DA_HOAN;
            case "cancel", "cancelled" -> DA_HUY;
            default -> DANG_XU_LY;
        };
    }

    public static String chuanHoaTuTrangThaiDonHang(String trangThaiDon) {
        if (trangThaiDon == null || trangThaiDon.isBlank()) {
            return CHUA_TAO;
        }
        return switch (trangThaiDon.trim().toUpperCase(Locale.ROOT)) {
            case "GIAO_THANH_CONG" -> GIAO_THANH_CONG;
            case "DA_HOAN_HANG" -> DA_HOAN;
            case "DA_HUY" -> DA_HUY;
            case "CHO_HOAN_HANG" -> DANG_HOAN;
            case "GIAO_THAT_BAI" -> GIAO_THAT_BAI;
            case "DANG_GIAO" -> DANG_GIAO;
            default -> CHUA_TAO;
        };
    }

    public static boolean laTrangThaiKetThuc(String trangThaiChuan) {
        return trangThaiChuan != null && TRANG_THAI_KET_THUC.contains(trangThaiChuan);
    }

    public static int thuTu(String trangThaiChuan) {
        if (trangThaiChuan == null) {
            return 0;
        }
        return switch (trangThaiChuan) {
            case CHUA_TAO -> 0;
            case DANG_XU_LY -> 1;
            case CHO_LAY_HANG -> 2;
            case DANG_LUAN_CHUYEN -> 3;
            case DANG_GIAO -> 4;
            case GIAO_THAT_BAI -> 5;
            case DANG_HOAN -> 6;
            case GIAO_THANH_CONG, DA_HOAN, DA_HUY -> 10;
            default -> 1;
        };
    }

    /**
     * Trả về {@code true} nếu cập nhật sang {@code trangThaiDoiTacMoi} không làm lùi trạng thái vận đơn hiện tại.
     * Mọi trạng thái kết thúc (GIAO_THANH_CONG, DA_HOAN, DA_HUY) đều bất biến.
     */
    public static boolean choPhepChuyen(
            String maHang,
            String trangThaiDoiTacHienTai,
            String trangThaiDonHienTai,
            String trangThaiDoiTacMoi
    ) {
        String hienTaiDoiTac = chuanHoa(maHang, trangThaiDoiTacHienTai);
        String hienTaiDon = chuanHoaTuTrangThaiDonHang(trangThaiDonHienTai);

        String hienTaiHieuLuc = thuTu(hienTaiDon) > thuTu(hienTaiDoiTac) ? hienTaiDon : hienTaiDoiTac;
        if (laTrangThaiKetThuc(hienTaiDoiTac)) {
            hienTaiHieuLuc = hienTaiDoiTac;
        } else if (laTrangThaiKetThuc(hienTaiDon)) {
            hienTaiHieuLuc = hienTaiDon;
        }

        if (laTrangThaiKetThuc(hienTaiHieuLuc)) {
            return false;
        }

        String moiChuan = chuanHoa(maHang, trangThaiDoiTacMoi);
        return thuTu(moiChuan) >= thuTu(hienTaiHieuLuc);
    }
}
