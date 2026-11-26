package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bai_viet")
public class BaiVietEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 250)
    private String tieuDe;

    @Column(nullable = false, unique = true, length = 280)
    private String slug;

    @Column(name = "mo_ta_ngan", length = 500)
    private String moTaNgan;

    @Column(nullable = false, columnDefinition = "text")
    private String noiDung;

    @Column(name = "anh_dai_dien_key", columnDefinition = "text")
    private String anhDaiDienKey;

    @Column(nullable = false, length = 24)
    private String trangThai; // 'BAN_NHAP', 'XUAT_BAN', 'AN'

    @Column(name = "published_at")
    private OffsetDateTime publishedAt;

    @Column(name = "tac_gia_id")
    private Long tacGiaId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tac_gia_id", insertable = false, updatable = false)
    private TaiKhoanNoiBoEntity tacGia;

    public BaiVietEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getMoTaNgan() { return moTaNgan; }
    public void setMoTaNgan(String moTaNgan) { this.moTaNgan = moTaNgan; }

    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }

    public String getAnhDaiDienKey() { return anhDaiDienKey; }
    public void setAnhDaiDienKey(String anhDaiDienKey) { this.anhDaiDienKey = anhDaiDienKey; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public OffsetDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(OffsetDateTime publishedAt) { this.publishedAt = publishedAt; }

    public Long getTacGiaId() { return tacGiaId; }
    public void setTacGiaId(Long tacGiaId) { this.tacGiaId = tacGiaId; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public TaiKhoanNoiBoEntity getTacGia() { return tacGia; }
    public void setTacGia(TaiKhoanNoiBoEntity tacGia) { this.tacGia = tacGia; }
}
