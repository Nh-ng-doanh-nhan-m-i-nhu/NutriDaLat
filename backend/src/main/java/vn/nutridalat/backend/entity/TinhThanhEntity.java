package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tinh_thanh")
public class TinhThanhEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String ma;

    @Column(nullable = false, length = 150)
    private String ten;

    @Column(name = "dang_hieu_luc", nullable = false)
    private Boolean dangHieuLuc = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @OneToMany(mappedBy = "tinhThanh")
    private List<PhuongXaEntity> phuongXas = new ArrayList<>();

    public TinhThanhEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = ma; }

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }

    public Boolean getDangHieuLuc() { return dangHieuLuc; }
    public void setDangHieuLuc(Boolean dangHieuLuc) { this.dangHieuLuc = dangHieuLuc; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<PhuongXaEntity> getPhuongXas() { return phuongXas; }
    public void setPhuongXas(List<PhuongXaEntity> phuongXas) { this.phuongXas = phuongXas; }
}
