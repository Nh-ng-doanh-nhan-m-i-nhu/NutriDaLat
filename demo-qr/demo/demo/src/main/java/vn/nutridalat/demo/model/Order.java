package vn.nutridalat.demo.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders") // "order" là từ khóa SQL nên dùng "orders"
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String code;

    public String customerName;
    public String phone;
    public String address;

    @Column(length = 1000)
    public String note;

    public String voucher;
    /** COD hoặc QR */
    public String paymentMethod = "COD";

    /** UNPAID hoặc PAID (đơn cũ có thể null = chưa thanh toán online) */
    public String paymentStatus = "UNPAID";
    public LocalDateTime paidAt;
    /** Mã giao dịch ngân hàng/SePay, dùng chống xử lý trùng webhook */
    public String paymentRef;

    public Long subtotal;
    public Long discount;
    public Long shipping;
    public Long total;

    /** PENDING, CONFIRMED, SHIPPING, DELIVERED, CANCELLED */
    @Column(nullable = false)
    public String status = "PENDING";

    public LocalDateTime createdAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    public List<OrderItem> items = new ArrayList<>();
}
