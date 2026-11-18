package vn.nutridalat.demo.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import vn.nutridalat.demo.config.AdminAuth;
import vn.nutridalat.demo.model.Order;
import vn.nutridalat.demo.model.OrderItem;
import vn.nutridalat.demo.model.Product;
import vn.nutridalat.demo.repository.OrderRepository;
import vn.nutridalat.demo.repository.ProductRepository;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private static final long SHIP = 30000, FREE_FROM = 300000;
    private static final Pattern PHONE = Pattern.compile("^(0|\\+84)\\d{9}$");
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    /** Trạng thái hiện tại -> các trạng thái được phép chuyển tới. */
    private static final Map<String, Set<String>> NEXT = Map.of(
            "PENDING", Set.of("CONFIRMED", "CANCELLED"),
            "CONFIRMED", Set.of("SHIPPING", "CANCELLED"),
            "SHIPPING", Set.of("DELIVERED", "CANCELLED"),
            "DELIVERED", Set.of(),
            "CANCELLED", Set.of());

    private final OrderRepository orders;
    private final ProductRepository products;
    private final AdminAuth auth;

    public OrderController(OrderRepository orders, ProductRepository products, AdminAuth auth) {
        this.orders = orders;
        this.products = products;
        this.auth = auth;
    }

    public record ItemReq(Long productId, Integer quantity) {}

    public record OrderReq(String name, String phone, String address, String note,
                           String voucher, String paymentMethod, List<ItemReq> items) {}

    public record StatusReq(String status) {}

    private static ResponseStatusException bad(String m) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, m);
    }

    private static String s(String v) {
        return v == null ? "" : v.trim();
    }

    /** Khách đặt hàng (công khai). Giá luôn tính lại từ database, không tin giá do trình duyệt gửi. */
    @PostMapping
    @Transactional
    public Order create(@RequestBody OrderReq r) {
        String name = s(r.name()), phone = s(r.phone()).replaceAll("\\s", ""), address = s(r.address());
        if (name.length() < 2 || name.length() > 100) throw bad("Vui lòng nhập họ tên.");
        if (!PHONE.matcher(phone).matches()) throw bad("Số điện thoại cần 10 số, bắt đầu bằng 0.");
        if (address.length() < 8 || address.length() > 300) throw bad("Vui lòng nhập địa chỉ đầy đủ.");
        if (r.items() == null || r.items().isEmpty() || r.items().size() > 50) throw bad("Giỏ hàng trống.");

        Order o = new Order();
        long sub = 0;
        for (ItemReq it : r.items()) {
            int q = it.quantity() == null ? 0 : it.quantity();
            if (it.productId() == null || q < 1 || q > 99) throw bad("Số lượng không hợp lệ.");
            Product p = products.findById(it.productId())
                    .orElseThrow(() -> bad("Có sản phẩm trong giỏ không còn bán. Vui lòng tải lại trang."));
            OrderItem oi = new OrderItem();
            oi.productId = p.getId();
            oi.productName = p.getName();
            oi.unitPrice = Math.round(p.getPrice());
            oi.quantity = q;
            o.items.add(oi);
            sub += oi.unitPrice * q;
        }

        String v = s(r.voucher()).toUpperCase();
        long disc = 0;
        boolean freeShip = false;
        if (!v.isEmpty()) {
            switch (v) {
                case "GIAM10" -> disc = Math.round(sub * 0.1);
                case "FREESHIP" -> freeShip = true;
                default -> throw bad("Mã giảm giá không hợp lệ.");
            }
        }
        long ship = (sub >= FREE_FROM || freeShip) ? 0 : SHIP;

        o.customerName = name;
        o.phone = phone;
        o.address = address;
        String note = s(r.note());
        o.note = note.length() > 1000 ? note.substring(0, 1000) : note;
        o.voucher = v.isEmpty() ? null : v;
        o.subtotal = sub;
        o.discount = disc;
        o.shipping = ship;
        o.total = Math.max(0, sub - disc + ship);
        String pm = s(r.paymentMethod()).toUpperCase();
        if (pm.isEmpty()) pm = "COD";
        if (!pm.equals("COD") && !pm.equals("QR")) throw bad("Phương thức thanh toán không hợp lệ.");
        o.paymentMethod = pm;
        o.paymentStatus = "UNPAID";
        o.status = "PENDING";
        o.createdAt = LocalDateTime.now();
        o.code = newCode();
        return orders.save(o);
    }

    private String newCode() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int t = 0; t < 20; t++) {
            StringBuilder b = new StringBuilder("ND");
            for (int i = 0; i < 5; i++) b.append(CODE_CHARS.charAt(rnd.nextInt(CODE_CHARS.length())));
            if (!orders.existsByCode(b.toString())) return b.toString();
        }
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không tạo được mã đơn, thử lại.");
    }

    /** Khách tra cứu đơn bằng mã đơn + số điện thoại (công khai). */
    @GetMapping("/track")
    public Order track(@RequestParam String code, @RequestParam String phone) {
        return orders.findByCodeAndPhone(s(code).toUpperCase(), s(phone).replaceAll("\\s", ""))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy đơn khớp mã và số điện thoại này."));
    }

    // ---- Admin ----

    /** Admin xác nhận thủ công đã nhận tiền (dự phòng khi webhook chậm/lỗi). */
    @PatchMapping("/{id}/payment")
    @Transactional
    public Order markPaid(@RequestHeader(value = "X-Admin-Key", required = false) String key,
                          @PathVariable Long id) {
        auth.require(key);
        Order o = orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        if (!"PAID".equals(o.paymentStatus)) {
            o.paymentStatus = "PAID";
            o.paidAt = LocalDateTime.now();
            if (o.paymentRef == null) o.paymentRef = "MANUAL-" + o.code;
        }
        return orders.save(o);
    }

    @GetMapping
    public List<Order> list(@RequestHeader(value = "X-Admin-Key", required = false) String key) {
        auth.require(key);
        return orders.findAllByOrderByCreatedAtDesc();
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public Order updateStatus(@RequestHeader(value = "X-Admin-Key", required = false) String key,
                              @PathVariable Long id, @RequestBody StatusReq req) {
        auth.require(key);
        Order o = orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        String to = s(req.status()).toUpperCase();
        if (!NEXT.getOrDefault(o.status, Set.of()).contains(to))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Không thể chuyển từ " + o.status + " sang " + (to.isEmpty() ? "?" : to));
        o.status = to;
        return orders.save(o);
    }
}
