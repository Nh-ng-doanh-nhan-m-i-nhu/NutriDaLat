package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "quyen_truy_cap_don_hang")
public class QuyenTruyCapDonHangEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "don_hang_id", nullable = false)
    private Long donHangId;

    @Column(name = "chi_tiet_don_hang_id")
    private Long chiTietDonHangId;

    @Column(nullable = false, length = 24)
    private String mucDich; // 'XEM_DON', 'GUI_NHAN_XET'

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private OffsetDateTime issuedAt = OffsetDateTime.now();

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    @Column(name = "revoked_at")
    private OffsetDateTime revokedAt;

    @Column(name = "consumed_at")
    private OffsetDateTime consumedAt;

    @Column(name = "ly_do_thu_hoi", columnDefinition = "text")
    private String lyDoThuHoi;

    @Column(name = "actor_cap_id")
    private Long actorCapId;

    @Column(name = "actor_thu_hoi_id")
    private Long actorThuHoiId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_hang_id", insertable = false, updatable = false)
    private DonHangEntity donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chi_tiet_don_hang_id", insertable = false, updatable = false)
    private ChiTietDonHangEntity chiTietDonHang;

    public QuyenTruyCapDonHangEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonHangId() { return donHangId; }
    public void setDonHangId(Long donHangId) { this.donHangId = donHangId; }

    public Long getChiTietDonHangId() { return chiTietDonHangId; }
    public void setChiTietDonHangId(Long chiTietDonHangId) { this.chiTietDonHangId = chiTietDonHangId; }

    public String getMucDich() { return mucDich; }
    public void setMucDich(String mucDich) { this.mucDich = mucDich; }

    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }

    public OffsetDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(OffsetDateTime issuedAt) { this.issuedAt = issuedAt; }

    public OffsetDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(OffsetDateTime expiresAt) { this.expiresAt = expiresAt; }

    public OffsetDateTime getRevokedAt() { return revokedAt; }
    public void setRevokedAt(OffsetDateTime revokedAt) { this.revokedAt = revokedAt; }

    public OffsetDateTime getConsumedAt() { return consumedAt; }
    public void setConsumedAt(OffsetDateTime consumedAt) { this.consumedAt = consumedAt; }

    public String getLyDoThuHoi() { return lyDoThuHoi; }
    public void setLyDoThuHoi(String lyDoThuHoi) { this.lyDoThuHoi = lyDoThuHoi; }

    public Long getActorCapId() { return actorCapId; }
    public void setActorCapId(Long actorCapId) { this.actorCapId = actorCapId; }

    public Long getActorThuHoiId() { return actorThuHoiId; }
    public void setActorThuHoiId(Long actorThuHoiId) { this.actorThuHoiId = actorThuHoiId; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public DonHangEntity getDonHang() { return donHang; }
    public void setDonHang(DonHangEntity donHang) { this.donHang = donHang; }

    public ChiTietDonHangEntity getChiTietDonHang() { return chiTietDonHang; }
    public void setChiTietDonHang(ChiTietDonHangEntity chiTietDonHang) { this.chiTietDonHang = chiTietDonHang; }
}
