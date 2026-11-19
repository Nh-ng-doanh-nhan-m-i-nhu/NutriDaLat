package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lien_he")
public class LienHeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ho_ten", nullable = false, length = 180)
    private String hoTen;

    @Column(name = "thong_tin_lien_he", nullable = false, length = 254)
    private String thongTinLienHe;

    @Column(name = "chu_de", nullable = false, length = 200)
    private String chuDe;

    @Column(nullable = false, columnDefinition = "text")
    private String noiDung;

    @Column(nullable = false, length = 24)
    private String trangThai = "CHO_XU_LY"; // 'CHO_XU_LY', 'DANG_XU_LY', 'DA_XU_LY'

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "ghi_chu_xu_ly", columnDefinition = "text")
    private String ghiChuXuLy;

    @Column(name = "resolved_at")
    private OffsetDateTime resolvedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to", insertable = false, updatable = false)
    private TaiKhoanNoiBoEntity nhanVienXuLy;

    public LienHeEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getThongTinLienHe() { return thongTinLienHe; }
    public void setThongTinLienHe(String thongTinLienHe) { this.thongTinLienHe = thongTinLienHe; }

    public String getChuDe() { return chuDe; }
    public void setChuDe(String chuDe) { this.chuDe = chuDe; }

    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public Long getAssignedTo() { return assignedTo; }
    public void setAssignedTo(Long assignedTo) { this.assignedTo = assignedTo; }

    public String getGhiChuXuLy() { return ghiChuXuLy; }
    public void setGhiChuXuLy(String ghiChuXuLy) { this.ghiChuXuLy = ghiChuXuLy; }

    public OffsetDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(OffsetDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public TaiKhoanNoiBoEntity getNhanVienXuLy() { return nhanVienXuLy; }
    public void setNhanVienXuLy(TaiKhoanNoiBoEntity nhanVienXuLy) { this.nhanVienXuLy = nhanVienXuLy; }
}
