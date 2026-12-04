package vn.nutridalat.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "xac_thuc_tai_khoan_khach")
public class XacThucTaiKhoanKhachEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tai_khoan_khach_hang_id", nullable = false)
    private TaiKhoanKhachHangEntity taiKhoanKhachHang;

    @Column(name = "muc_dich", nullable = false, length = 32)
    private String mucDich;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    @Column(name = "consumed_at")
    private OffsetDateTime consumedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public Long getId() { return id; }
    public TaiKhoanKhachHangEntity getTaiKhoanKhachHang() { return taiKhoanKhachHang; }
    public void setTaiKhoanKhachHang(TaiKhoanKhachHangEntity value) { taiKhoanKhachHang = value; }
    public String getMucDich() { return mucDich; }
    public void setMucDich(String value) { mucDich = value; }
    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String value) { tokenHash = value; }
    public OffsetDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(OffsetDateTime value) { expiresAt = value; }
    public OffsetDateTime getConsumedAt() { return consumedAt; }
    public void setConsumedAt(OffsetDateTime value) { consumedAt = value; }
}
