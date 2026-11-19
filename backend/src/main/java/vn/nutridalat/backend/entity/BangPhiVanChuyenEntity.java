package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bang_phi_van_chuyen")
public class BangPhiVanChuyenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loai_quy_tac", nullable = false, length = 16)
    private String loaiQuyTac; // 'KM_STEP', 'FALLBACK_ZONE'

    @Column(length = 16)
    private String phamVi; // 'VUNG', 'TINH', 'PHUONG_XA'

    @Column(name = "khu_vuc_van_chuyen_id")
    private Long khuVucVanChuyenId;

    @Column(name = "tinh_thanh_id")
    private Long tinhThanhId;

    @Column(name = "phuong_xa_id")
    private Long phuongXaId;

    @Column(precision = 14, scale = 0)
    private BigDecimal phi;

    @Column(name = "cuc_ly_co_so_km", precision = 8, scale = 3)
    private BigDecimal cucLyCoSoKm;

    @Column(name = "buoc_nhay_km", precision = 8, scale = 3)
    private BigDecimal buocNhayKm;

    @Column(name = "phi_co_so", precision = 14, scale = 0)
    private BigDecimal phiCoSo;

    @Column(name = "phi_buoc_nhay", precision = 14, scale = 0)
    private BigDecimal phiBuocNhay;

    @Column(name = "phi_tran", precision = 14, scale = 0)
    private BigDecimal phiTran;

    @Column(name = "so_ngay_min", nullable = false)
    private Short soNgayMin;

    @Column(name = "so_ngay_max", nullable = false)
    private Short soNgayMax;

    @Column(name = "hieu_luc_tu", nullable = false)
    private OffsetDateTime hieuLucTu;

    @Column(name = "hieu_luc_den")
    private OffsetDateTime hieuLucDen;

    @Column(name = "dang_ap_dung", nullable = false)
    private Boolean dangApDung = true;

    @Column(name = "actor_cap_nhat_id")
    private Long actorCapNhatId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khu_vuc_van_chuyen_id", insertable = false, updatable = false)
    private KhuVucVanChuyenEntity khuVucVanChuyen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tinh_thanh_id", insertable = false, updatable = false)
    private TinhThanhEntity tinhThanh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phuong_xa_id", insertable = false, updatable = false)
    private PhuongXaEntity phuongXa;

    public BangPhiVanChuyenEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLoaiQuyTac() { return loaiQuyTac; }
    public void setLoaiQuyTac(String loaiQuyTac) { this.loaiQuyTac = loaiQuyTac; }

    public String getPhamVi() { return phamVi; }
    public void setPhamVi(String phamVi) { this.phamVi = phamVi; }

    public Long getKhuVucVanChuyenId() { return khuVucVanChuyenId; }
    public void setKhuVucVanChuyenId(Long khuVucVanChuyenId) { this.khuVucVanChuyenId = khuVucVanChuyenId; }

    public Long getTinhThanhId() { return tinhThanhId; }
    public void setTinhThanhId(Long tinhThanhId) { this.tinhThanhId = tinhThanhId; }

    public Long getPhuongXaId() { return phuongXaId; }
    public void setPhuongXaId(Long phuongXaId) { this.phuongXaId = phuongXaId; }

    public BigDecimal getPhi() { return phi; }
    public void setPhi(BigDecimal phi) { this.phi = phi; }

    public BigDecimal getCucLyCoSoKm() { return cucLyCoSoKm; }
    public void setCucLyCoSoKm(BigDecimal cucLyCoSoKm) { this.cucLyCoSoKm = cucLyCoSoKm; }

    public BigDecimal getBuocNhayKm() { return buocNhayKm; }
    public void setBuocNhayKm(BigDecimal buocNhayKm) { this.buocNhayKm = buocNhayKm; }

    public BigDecimal getPhiCoSo() { return phiCoSo; }
    public void setPhiCoSo(BigDecimal phiCoSo) { this.phiCoSo = phiCoSo; }

    public BigDecimal getPhiBuocNhay() { return phiBuocNhay; }
    public void setPhiBuocNhay(BigDecimal phiBuocNhay) { this.phiBuocNhay = phiBuocNhay; }

    public BigDecimal getPhiTran() { return phiTran; }
    public void setPhiTran(BigDecimal phiTran) { this.phiTran = phiTran; }

    public Short getSoNgayMin() { return soNgayMin; }
    public void setSoNgayMin(Short soNgayMin) { this.soNgayMin = soNgayMin; }

    public Short getSoNgayMax() { return soNgayMax; }
    public void setSoNgayMax(Short soNgayMax) { this.soNgayMax = soNgayMax; }

    public OffsetDateTime getHieuLucTu() { return hieuLucTu; }
    public void setHieuLucTu(OffsetDateTime hieuLucTu) { this.hieuLucTu = hieuLucTu; }

    public OffsetDateTime getHieuLucDen() { return hieuLucDen; }
    public void setHieuLucDen(OffsetDateTime hieuLucDen) { this.hieuLucDen = hieuLucDen; }

    public Boolean getDangApDung() { return dangApDung; }
    public void setDangApDung(Boolean dangApDung) { this.dangApDung = dangApDung; }

    public Long getActorCapNhatId() { return actorCapNhatId; }
    public void setActorCapNhatId(Long actorCapNhatId) { this.actorCapNhatId = actorCapNhatId; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public KhuVucVanChuyenEntity getKhuVucVanChuyen() { return khuVucVanChuyen; }
    public void setKhuVucVanChuyen(KhuVucVanChuyenEntity khuVucVanChuyen) { this.khuVucVanChuyen = khuVucVanChuyen; }

    public TinhThanhEntity getTinhThanh() { return tinhThanh; }
    public void setTinhThanh(TinhThanhEntity tinhThanh) { this.tinhThanh = tinhThanh; }

    public PhuongXaEntity getPhuongXa() { return phuongXa; }
    public void setPhuongXa(PhuongXaEntity phuongXa) { this.phuongXa = phuongXa; }
}
