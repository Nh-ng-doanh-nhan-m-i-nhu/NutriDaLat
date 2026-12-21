package vn.nutridalat.backend.service;

import java.math.BigDecimal;
import java.net.URI;
import java.text.NumberFormat;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class GuiXacNhanDonHang {
    private static final Logger log = LoggerFactory.getLogger(GuiXacNhanDonHang.class);
    private final GuiEmailHeThong email;
    private final URI cuaHang;

    public GuiXacNhanDonHang(GuiEmailHeThong email, @Value("${nutridalat.cua-hang.url:}") String urlCuaHang) {
        this.email = email;
        this.cuaHang = docUrlCuaHang(urlCuaHang);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void guiSauKhiLuuDon(DonVuaDat don) {
        if (cuaHang == null || !email.coTheGuiDonHang(don.diaChiNhan())) {
            return;
        }
        String duongDan = don.thanhVien()
                ? "/tra-cuu-don-hang?donCuaToi=" + don.maDonHang()
                : "/tra-cuu-don-hang";
        boolean online = !"COD".equals(don.phuongThuc());
        String phuongThuc = online ? "Thanh toán online · Chờ thanh toán" : "Thanh toán khi nhận hàng (COD)";
        String trangThai = online ? "Đã nhận yêu cầu đặt hàng. Đơn đang chờ thanh toán và chưa được xác nhận giao hàng."
                : "Đã nhận đơn hàng. Cửa hàng sẽ liên hệ để xác nhận giao hàng.";
        String noiDung = """
                NutriDaLat · %s
                Mã đơn: %s

                Số lượng sản phẩm: %d
                Tiền hàng: %s
                Giảm giá: %s
                Phí giao hàng: %s
                Tổng tiền: %s
                Phương thức: %s

                Theo dõi đơn hàng: %s
                %s
                """.formatted(trangThai, don.maDonHang(), don.soLuong(), tien(don.tienHang()), tien(don.giamGia()),
                        tien(don.phiGiao()), tien(don.tongTien()), phuongThuc, cuaHang.resolve(duongDan),
                        don.thanhVien() ? "Đăng nhập bằng tài khoản đã đặt đơn."
                                : "Dùng tra cứu bằng số điện thoại hoặc liên kết hóa đơn đã lưu khi đặt hàng.");
        if (!email.guiDonHang(don.diaChiNhan(), "NutriDaLat · " + (online ? "Chờ thanh toán " : "Đã nhận đơn ") + don.maDonHang(), noiDung,
                "xac-nhan-don/" + don.id())) {
            log.warn("Chưa gửi được email xác nhận đơn hàng.");
        }
    }

    private static String tien(BigDecimal soTien) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN")).format(soTien);
    }

    private static URI docUrlCuaHang(String cauHinh) {
        try {
            URI url = URI.create(cauHinh.strip());
            String host = url.getHost();
            return "https".equalsIgnoreCase(url.getScheme()) && host != null
                    && host.matches("(?i)[a-z0-9-]+(?:\\.[a-z0-9-]+)*\\.[a-z][a-z0-9-]*")
                    && !host.toLowerCase(Locale.ROOT).endsWith(".localhost")
                    && url.getUserInfo() == null && url.getQuery() == null && url.getFragment() == null
                    && (url.getPath().isEmpty() || "/".equals(url.getPath())) ? url : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public record DonVuaDat(Long id, String maDonHang, String diaChiNhan, boolean thanhVien, String phuongThuc,
                            long soLuong, BigDecimal tienHang, BigDecimal giamGia, BigDecimal phiGiao, BigDecimal tongTien) {}
}
