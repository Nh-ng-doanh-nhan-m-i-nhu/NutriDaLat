package vn.nutridalat.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Dòng hàng của đơn: lưu lại tên + giá tại thời điểm đặt, nên xóa/sửa sản phẩm không ảnh hưởng đơn cũ. */
@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long productId;
    public String productName;
    public Long unitPrice;
    public Integer quantity;
}
