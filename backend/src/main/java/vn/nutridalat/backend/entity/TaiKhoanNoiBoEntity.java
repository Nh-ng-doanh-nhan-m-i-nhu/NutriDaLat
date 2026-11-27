package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tai_khoan_noi_bo")
public class TaiKhoanNoiBoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_dang_nhap", nullable = false, unique = true, length = 120)
    private String tenDangNhap;

    @Column(name = "mat_khau_hash", nullable = false, columnDefinition = "text")
    private String matKhauHash;

    @Column(name = "ho_ten", nullable = false, length = 180)
    private String hoTen;

    @Column(unique = true, length = 254)
    private String email;

    @Column(name = "so_dien_thoai", length = 30)
    private String soDienThoai;

    @Column(name = "dang_hoat_dong", nullable = false)
    private Boolean dangHoatDong = true;

    @Column(name = "doi_mat_khau_lan_dau", nullable = false)
    private Boolean doiMatKhauLanDau = false;

    @Column(name = "lan_dang_nhap_cuoi")
    private OffsetDateTime lanDangNhapCuoi;

    @Column(name = "disabled_at")
    private OffsetDateTime disabledAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "tai_khoan_vai_tro",
        joinColumns = @JoinColumn(name = "tai_khoan_id"),
        inverseJoinColumns = @JoinColumn(name = "vai_tro_id")
    )
    private Set<VaiTroEntity> vaiTros = new HashSet<>();

    public TaiKhoanNoiBoEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getMatKhauHash() { return matKhauHash; }
    public void setMatKhauHash(String matKhauHash) { this.matKhauHash = matKhauHash; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public Boolean getDangHoatDong() { return dangHoatDong; }
    public void setDangHoatDong(Boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }

    public Boolean getDoiMatKhauLanDau() { return doiMatKhauLanDau; }
    public void setDoiMatKhauLanDau(Boolean doiMatKhauLanDau) { this.doiMatKhauLanDau = doiMatKhauLanDau; }

    public OffsetDateTime getLanDangNhapCuoi() { return lanDangNhapCuoi; }
    public void setLanDangNhapCuoi(OffsetDateTime lanDangNhapCuoi) { this.lanDangNhapCuoi = lanDangNhapCuoi; }

    public OffsetDateTime getDisabledAt() { return disabledAt; }
    public void setDisabledAt(OffsetDateTime disabledAt) { this.disabledAt = disabledAt; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public void danhDauThayDoiTaiKhoan() {
        long now = System.currentTimeMillis();
        long truocDo = updatedAt == null ? 0 : updatedAt.toInstant().toEpochMilli();
        updatedAt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(Math.max(now, truocDo + 1)), ZoneOffset.UTC);
    }

    public Set<VaiTroEntity> getVaiTros() { return vaiTros; }
    public void setVaiTros(Set<VaiTroEntity> vaiTros) { this.vaiTros = vaiTros; }
}
