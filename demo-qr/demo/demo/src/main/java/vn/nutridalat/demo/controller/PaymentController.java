package vn.nutridalat.demo.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import vn.nutridalat.demo.model.Order;
import vn.nutridalat.demo.repository.OrderRepository;

/**
 * Thanh toán QR (VietQR) + nhận webhook SePay.
 * Luồng: khách quét QR (nội dung CK = mã đơn) -> tiền vào MB -> SePay gọi webhook -> đơn thành PAID.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    /** Mã đơn dạng ND + 5 ký tự (xem OrderController.newCode). Ngân hàng có thể bỏ dấu cách/ký tự lạ nên tìm trong nội dung. */
    private static final Pattern CODE = Pattern.compile("ND[A-HJ-NP-Z2-9]{5}");

    private final OrderRepository orders;

    @Value("${payment.bank:MB}")
    private String bank;
    @Value("${payment.account:}")
    private String account;
    @Value("${payment.account-name:}")
    private String accountName;
    @Value("${payment.sepay-key:}")
    private String sepayKey;

    public PaymentController(OrderRepository orders) {
        this.orders = orders;
    }

    /** Thông tin để frontend dựng ảnh QR. Không có bí mật nào ở đây. */
    @GetMapping("/config")
    public Map<String, String> config() {
        return Map.of("bank", bank, "account", account, "accountName", accountName);
    }

    /** Webhook SePay: header "Authorization: Apikey <key>". Luôn trả 200 {"success":true} khi đã xử lý xong/bỏ qua hợp lệ. */
    @PostMapping("/sepay")
    @Transactional
    public Map<String, Object> sepay(@RequestHeader(value = "Authorization", required = false) String authz,
                                     @RequestBody Map<String, Object> b) {
        String expected = "Apikey " + sepayKey;
        boolean ok = !sepayKey.isBlank() && authz != null
                && MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                        authz.getBytes(StandardCharsets.UTF_8));
        if (!ok) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sai API key webhook");

        // Chỉ xử lý tiền VÀO đúng tài khoản của shop
        if (!"in".equalsIgnoreCase(str(b.get("transferType")))) return done();
        if (!account.equals(str(b.get("accountNumber")))) return done();

        String ref = str(b.get("id"));
        if (ref.isEmpty()) ref = str(b.get("referenceCode"));
        if (!ref.isEmpty() && orders.existsByPaymentRef(ref)) return done(); // SePay gửi lại -> bỏ qua

        String text = (str(b.get("content")) + " " + str(b.get("code")) + " " + str(b.get("description")))
                .toUpperCase().replaceAll("[^A-Z0-9]", " ");
        Matcher m = CODE.matcher(text);
        Order o = null;
        while (m.find() && o == null) o = orders.findByCode(m.group()).orElse(null);
        if (o == null) {
            log.warn("SePay: không tìm thấy mã đơn trong nội dung '{}'", text);
            return done();
        }
        if ("PAID".equals(o.paymentStatus)) return done();

        long amount;
        try {
            amount = Math.round(Double.parseDouble(str(b.get("transferAmount"))));
        } catch (NumberFormatException e) {
            return done();
        }
        if (!"QR".equals(o.paymentMethod) || o.total == null || amount < o.total) {
            // Sai phương thức hoặc chuyển thiếu: KHÔNG tự xác nhận, để admin xử lý tay
            log.warn("SePay: đơn {} nhận {} / cần {} -> cần admin kiểm tra", o.code, amount, o.total);
            return done();
        }
        o.paymentStatus = "PAID";
        o.paidAt = LocalDateTime.now();
        o.paymentRef = ref.isEmpty() ? "SEPAY-" + o.code : ref;
        orders.save(o);
        return done();
    }

    private static Map<String, Object> done() {
        return Map.of("success", true);
    }

    private static String str(Object v) {
        return v == null ? "" : String.valueOf(v).trim();
    }
}
