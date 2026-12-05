package vn.nutridalat.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tai_khoan_khach_hang")
public class TaiKhoanKhachHangEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", length = 254)
    private String email;

    @Column(name = "so_dien_thoai", length = 30)
    private String soDienThoai;

    @Column(name = "mat_khau_hash", nullable = false, columnDefinition = "text")
    private String matKhauHash;

    @Column(name = "ho_ten", nullable = false, length = 180)
    private String hoTen;

    @Column(name = "email_da_xac_minh_at")
    private OffsetDateTime emailDaXacMinhAt;

    @Column(name = "so_dien_thoai_da_xac_minh_at")
    private OffsetDateTime soDienThoaiDaXacMinhAt;

    @Column(name = "dang_hoat_dong", nullable = false)
    private Boolean dangHoatDong = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public TaiKhoanKhachHangEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getMatKhauHash() { return matKhauHash; }
    public void setMatKhauHash(String matKhauHash) { this.matKhauHash = matKhauHash; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public OffsetDateTime getEmailDaXacMinhAt() { return emailDaXacMinhAt; }
    public void setEmailDaXacMinhAt(OffsetDateTime emailDaXacMinhAt) {
        this.emailDaXacMinhAt = emailDaXacMinhAt;
    }

    public OffsetDateTime getSoDienThoaiDaXacMinhAt() { return soDienThoaiDaXacMinhAt; }
    public void setSoDienThoaiDaXacMinhAt(OffsetDateTime soDienThoaiDaXacMinhAt) {
        this.soDienThoaiDaXacMinhAt = soDienThoaiDaXacMinhAt;
    }

    public Boolean getDangHoatDong() { return dangHoatDong; }
    public void setDangHoatDong(Boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}