package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lich_su_don_hang")
public class LichSuDonHangEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "don_hang_id", nullable = false)
    private Long donHangId;

    @Column(name = "trang_thai_cu", length = 32)
    private String trangThaiCu;

    @Column(name = "trang_thai_moi", nullable = false, length = 32)
    private String trangThaiMoi;

    @Column(name = "hanh_dong", nullable = false, length = 40)
    private String hanhDong;

    @Column(columnDefinition = "text")
    private String lyDo;

    @Column(name = "actor_tai_khoan_id")
    private Long actorTaiKhoanId;

    @Column(name = "nguon_thao_tac", nullable = false, length = 24)
    private String nguonThaoTac; // 'KHACH_HANG', 'NHAN_VIEN', 'ADMIN', 'HE_THONG'

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private String metadata = "{}";

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_hang_id", insertable = false, updatable = false)
    private DonHangEntity donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_tai_khoan_id", insertable = false, updatable = false)
    private TaiKhoanNoiBoEntity actor;

    public LichSuDonHangEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonHangId() { return donHangId; }
    public void setDonHangId(Long donHangId) { this.donHangId = donHangId; }

    public String getTrangThaiCu() { return trangThaiCu; }
    public void setTrangThaiCu(String trangThaiCu) { this.trangThaiCu = trangThaiCu; }

    public String getTrangThaiMoi() { return trangThaiMoi; }
    public void setTrangThaiMoi(String trangThaiMoi) { this.trangThaiMoi = trangThaiMoi; }

    public String getHanhDong() { return hanhDong; }
    public void setHanhDong(String hanhDong) { this.hanhDong = hanhDong; }

    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }

    public Long getActorTaiKhoanId() { return actorTaiKhoanId; }
    public void setActorTaiKhoanId(Long actorTaiKhoanId) { this.actorTaiKhoanId = actorTaiKhoanId; }

    public String getNguonThaoTac() { return nguonThaoTac; }
    public void setNguonThaoTac(String nguonThaoTac) { this.nguonThaoTac = nguonThaoTac; }

    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public DonHangEntity getDonHang() { return donHang; }
    public void setDonHang(DonHangEntity donHang) { this.donHang = donHang; }

    public TaiKhoanNoiBoEntity getActor() { return actor; }
    public void setActor(TaiKhoanNoiBoEntity actor) { this.actor = actor; }
}
