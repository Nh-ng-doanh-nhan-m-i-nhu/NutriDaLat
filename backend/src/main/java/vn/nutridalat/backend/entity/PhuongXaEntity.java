package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "phuong_xa")
public class PhuongXaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tinh_thanh_id", nullable = false)
    private Long tinhThanhId;

    @Column(name = "khu_vuc_van_chuyen_id", nullable = false)
    private Long khuVucVanChuyenId;

    @Column(nullable = false, unique = true, length = 30)
    private String ma;

    @Column(nullable = false, length = 180)
    private String ten;

    @Column(name = "dang_hieu_luc", nullable = false)
    private Boolean dangHieuLuc = true;

    @Column(name = "hieu_luc_tu")
    private LocalDate hieuLucTu;

    @Column(name = "hieu_luc_den")
    private LocalDate hieuLucDen;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tinh_thanh_id", insertable = false, updatable = false)
    private TinhThanhEntity tinhThanh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khu_vuc_van_chuyen_id", insertable = false, updatable = false)
    private KhuVucVanChuyenEntity khuVucVanChuyen;

    public PhuongXaEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTinhThanhId() { return tinhThanhId; }
    public void setTinhThanhId(Long tinhThanhId) { this.tinhThanhId = tinhThanhId; }

    public Long getKhuVucVanChuyenId() { return khuVucVanChuyenId; }
    public void setKhuVucVanChuyenId(Long khuVucVanChuyenId) { this.khuVucVanChuyenId = khuVucVanChuyenId; }

    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = ma; }

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }

    public Boolean getDangHieuLuc() { return dangHieuLuc; }
    public void setDangHieuLuc(Boolean dangHieuLuc) { this.dangHieuLuc = dangHieuLuc; }

    public LocalDate getHieuLucTu() { return hieuLucTu; }
    public void setHieuLucTu(LocalDate hieuLucTu) { this.hieuLucTu = hieuLucTu; }

    public LocalDate getHieuLucDen() { return hieuLucDen; }
    public void setHieuLucDen(LocalDate hieuLucDen) { this.hieuLucDen = hieuLucDen; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public TinhThanhEntity getTinhThanh() { return tinhThanh; }
    public void setTinhThanh(TinhThanhEntity tinhThanh) { this.tinhThanh = tinhThanh; }

    public KhuVucVanChuyenEntity getKhuVucVanChuyen() { return khuVucVanChuyen; }
    public void setKhuVucVanChuyen(KhuVucVanChuyenEntity khuVucVanChuyen) { this.khuVucVanChuyen = khuVucVanChuyen; }
}
