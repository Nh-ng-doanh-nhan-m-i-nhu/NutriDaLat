package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "san_pham")
public class SanPhamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "danh_muc_id", nullable = false)
    private Long danhMucId;

    @Column(nullable = false, length = 250)
    private String ten;

    @Column(nullable = false, unique = true, length = 280)
    private String slug;

    @Column(name = "mo_ta_ngan", length = 500)
    private String moTaNgan;

    @Column(columnDefinition = "text")
    private String moTa;

    @Column(name = "trang_thai", nullable = false, length = 24)
    private String trangThai = "CONG_KHAI";

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "danh_muc_id", insertable = false, updatable = false)
    private DanhMucEntity danhMuc;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "sanPham", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AnhSanPhamEntity> danhSachAnh = new ArrayList<>();

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "sanPham", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BienTheSanPhamEntity> bienThes = new ArrayList<>();

    public SanPhamEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDanhMucId() { return danhMucId; }
    public void setDanhMucId(Long danhMucId) { this.danhMucId = danhMucId; }

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getMoTaNgan() { return moTaNgan; }
    public void setMoTaNgan(String moTaNgan) { this.moTaNgan = moTaNgan; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public OffsetDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(OffsetDateTime deletedAt) { this.deletedAt = deletedAt; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public DanhMucEntity getDanhMuc() { return danhMuc; }
    public void setDanhMuc(DanhMucEntity danhMuc) { this.danhMuc = danhMuc; }

    public List<AnhSanPhamEntity> getDanhSachAnh() { return danhSachAnh; }
    public void setDanhSachAnh(List<AnhSanPhamEntity> danhSachAnh) { this.danhSachAnh = danhSachAnh; }

    public List<BienTheSanPhamEntity> getBienThes() { return bienThes; }
    public void setBienThes(List<BienTheSanPhamEntity> bienThes) { this.bienThes = bienThes; }
}
