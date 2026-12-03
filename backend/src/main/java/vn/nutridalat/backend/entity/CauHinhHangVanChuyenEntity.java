package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "cau_hinh_hang_van_chuyen")
public class CauHinhHangVanChuyenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_hang", nullable = false, unique = true, length = 32)
    private String maHang;

    @Column(name = "ten_hang", nullable = false, length = 120)
    private String tenHang;

    @Column(name = "dang_bat", nullable = false)
    private Boolean dangBat = false;

    @Column(name = "mac_dinh", nullable = false)
    private Boolean macDinh = false;

    @Column(name = "che_do_sandbox", nullable = false)
    private Boolean cheDoSandbox = true;

    @Column(name = "ho_tro_cod", nullable = false)
    private Boolean hoTroCod = true;

    @Column(name = "ma_dich_vu_mac_dinh", length = 64)
    private String maDichVuMacDinh;

    @Column(name = "ten_dich_vu_mac_dinh", length = 120)
    private String tenDichVuMacDinh;

    @Column(name = "thu_tu", nullable = false)
    private Integer thuTu = 0;

    @Column(name = "ghi_chu_cau_hinh", columnDefinition = "text")
    private String ghiChuCauHinh;

    @Column(name = "actor_cap_nhat_id")
    private Long actorCapNhatId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public CauHinhHangVanChuyenEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMaHang() { return maHang; }
    public void setMaHang(String maHang) { this.maHang = maHang; }

    public String getTenHang() { return tenHang; }
    public void setTenHang(String tenHang) { this.tenHang = tenHang; }

    public Boolean getDangBat() { return dangBat; }
    public void setDangBat(Boolean dangBat) { this.dangBat = dangBat; }

    public Boolean getMacDinh() { return macDinh; }
    public void setMacDinh(Boolean macDinh) { this.macDinh = macDinh; }

    public Boolean getCheDoSandbox() { return cheDoSandbox; }
    public void setCheDoSandbox(Boolean cheDoSandbox) { this.cheDoSandbox = cheDoSandbox; }

    public Boolean getHoTroCod() { return hoTroCod; }
    public void setHoTroCod(Boolean hoTroCod) { this.hoTroCod = hoTroCod; }

    public String getMaDichVuMacDinh() { return maDichVuMacDinh; }
    public void setMaDichVuMacDinh(String maDichVuMacDinh) { this.maDichVuMacDinh = maDichVuMacDinh; }

    public String getTenDichVuMacDinh() { return tenDichVuMacDinh; }
    public void setTenDichVuMacDinh(String tenDichVuMacDinh) { this.tenDichVuMacDinh = tenDichVuMacDinh; }

    public Integer getThuTu() { return thuTu; }
    public void setThuTu(Integer thuTu) { this.thuTu = thuTu; }

    public String getGhiChuCauHinh() { return ghiChuCauHinh; }
    public void setGhiChuCauHinh(String ghiChuCauHinh) { this.ghiChuCauHinh = ghiChuCauHinh; }

    public Long getActorCapNhatId() { return actorCapNhatId; }
    public void setActorCapNhatId(Long actorCapNhatId) { this.actorCapNhatId = actorCapNhatId; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
