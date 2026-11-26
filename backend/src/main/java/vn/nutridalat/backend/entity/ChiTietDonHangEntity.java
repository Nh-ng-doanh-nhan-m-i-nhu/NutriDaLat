package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "chi_tiet_don_hang")
public class ChiTietDonHangEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "don_hang_id", nullable = false)
    private Long donHangId;

    @Column(name = "bien_the_san_pham_id", nullable = false)
    private Long bienTheSanPhamId;

    @Column(name = "ten_san_pham_snapshot", nullable = false, length = 250)
    private String tenSanPhamSnapshot;

    @Column(name = "ten_bien_the_snapshot", nullable = false, length = 180)
    private String tenBienTheSnapshot;

    @Column(name = "sku_snapshot", nullable = false, length = 80)
    private String skuSnapshot;

    @Column(name = "quy_cach_snapshot", length = 180)
    private String quyCachSnapshot;

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong;

    @Column(name = "don_gia", nullable = false, precision = 14, scale = 0)
    private BigDecimal donGia;

    @Column(name = "thanh_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal thanhTien;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_hang_id", insertable = false, updatable = false)
    private DonHangEntity donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_the_san_pham_id", insertable = false, updatable = false)
    private BienTheSanPhamEntity bienTheSanPham;

    public ChiTietDonHangEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonHangId() { return donHangId; }
    public void setDonHangId(Long donHangId) { this.donHangId = donHangId; }

    public Long getBienTheSanPhamId() { return bienTheSanPhamId; }
    public void setBienTheSanPhamId(Long bienTheSanPhamId) { this.bienTheSanPhamId = bienTheSanPhamId; }

    public String getTenSanPhamSnapshot() { return tenSanPhamSnapshot; }
    public void setTenSanPhamSnapshot(String tenSanPhamSnapshot) { this.tenSanPhamSnapshot = tenSanPhamSnapshot; }

    public String getTenBienTheSnapshot() { return tenBienTheSnapshot; }
    public void setTenBienTheSnapshot(String tenBienTheSnapshot) { this.tenBienTheSnapshot = tenBienTheSnapshot; }

    public String getSkuSnapshot() { return skuSnapshot; }
    public void setSkuSnapshot(String skuSnapshot) { this.skuSnapshot = skuSnapshot; }

    public String getQuyCachSnapshot() { return quyCachSnapshot; }
    public void setQuyCachSnapshot(String quyCachSnapshot) { this.quyCachSnapshot = quyCachSnapshot; }

    public Integer getSoLuong() { return soLuong; }
    public void setSoLuong(Integer soLuong) { this.soLuong = soLuong; }

    public BigDecimal getDonGia() { return donGia; }
    public void setDonGia(BigDecimal donGia) { this.donGia = donGia; }

    public BigDecimal getThanhTien() { return thanhTien; }
    public void setThanhTien(BigDecimal thanhTien) { this.thanhTien = thanhTien; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public DonHangEntity getDonHang() { return donHang; }
    public void setDonHang(DonHangEntity donHang) { this.donHang = donHang; }

    public BienTheSanPhamEntity getBienTheSanPham() { return bienTheSanPham; }
    public void setBienTheSanPham(BienTheSanPhamEntity bienTheSanPham) { this.bienTheSanPham = bienTheSanPham; }
}
