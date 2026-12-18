package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bien_the_san_pham")
public class BienTheSanPhamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "san_pham_id", nullable = false)
    private Long sanPhamId;

    @Column(nullable = false, unique = true, length = 80)
    private String sku;

    @Column(name = "ten_bien_the", nullable = false, length = 180)
    private String tenBienThe;

    @Column(name = "quy_cach", length = 180)
    private String quyCach;

    @Column(name = "gia_ban", nullable = false, precision = 14, scale = 0)
    private BigDecimal giaBan;

    @Column(name = "so_luong_ton", nullable = false)
    private Integer soLuongTon = 0;

    @Column(name = "dang_kinh_doanh", nullable = false)
    private Boolean dangKinhDoanh = true;

    @Column(name = "khoi_luong_gram", nullable = false)
    private Integer khoiLuongGram = 250;

    @Column(name = "chieu_dai_cm", nullable = false)
    private Integer chieuDaiCm = 15;

    @Column(name = "chieu_rong_cm", nullable = false)
    private Integer chieuRongCm = 12;

    @Column(name = "chieu_cao_cm", nullable = false)
    private Integer chieuCaoCm = 8;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "san_pham_id", insertable = false, updatable = false)
    private SanPhamEntity sanPham;

    public BienTheSanPhamEntity() {}

    /**
     * Quy tắc nghiệp vụ BR-011: Tồn > 10 là CON_HANG, còn lại là TAM_HET_HANG
     */
    public boolean isConHang() {
        return Boolean.TRUE.equals(dangKinhDoanh) && deletedAt == null && soLuongTon != null && soLuongTon > 10;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSanPhamId() { return sanPhamId; }
    public void setSanPhamId(Long sanPhamId) { this.sanPhamId = sanPhamId; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getTenBienThe() { return tenBienThe; }
    public void setTenBienThe(String tenBienThe) { this.tenBienThe = tenBienThe; }

    public String getQuyCach() { return quyCach; }
    public void setQuyCach(String quyCach) { this.quyCach = quyCach; }

    public BigDecimal getGiaBan() { return giaBan; }
    public void setGiaBan(BigDecimal giaBan) { this.giaBan = giaBan; }

    public Integer getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(Integer soLuongTon) { this.soLuongTon = soLuongTon; }

    public Boolean getDangKinhDoanh() { return dangKinhDoanh; }
    public void setDangKinhDoanh(Boolean dangKinhDoanh) { this.dangKinhDoanh = dangKinhDoanh; }

    public Integer getKhoiLuongGram() { return khoiLuongGram; }
    public void setKhoiLuongGram(Integer khoiLuongGram) { this.khoiLuongGram = khoiLuongGram; }

    public Integer getChieuDaiCm() { return chieuDaiCm; }
    public void setChieuDaiCm(Integer chieuDaiCm) { this.chieuDaiCm = chieuDaiCm; }

    public Integer getChieuRongCm() { return chieuRongCm; }
    public void setChieuRongCm(Integer chieuRongCm) { this.chieuRongCm = chieuRongCm; }

    public Integer getChieuCaoCm() { return chieuCaoCm; }
    public void setChieuCaoCm(Integer chieuCaoCm) { this.chieuCaoCm = chieuCaoCm; }

    public OffsetDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(OffsetDateTime deletedAt) { this.deletedAt = deletedAt; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public SanPhamEntity getSanPham() { return sanPham; }
    public void setSanPham(SanPhamEntity sanPham) { this.sanPham = sanPham; }
}
