package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bien_dong_ton_kho")
public class BienDongTonKhoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bien_the_san_pham_id", nullable = false)
    private Long bienTheSanPhamId;

    @Column(name = "chi_tiet_don_hang_id")
    private Long chiTietDonHangId;

    @Column(name = "chi_tiet_hang_hoan_id")
    private Long chiTietHangHoanId;

    @Column(name = "loai_bien_dong", nullable = false, length = 32)
    private String loaiBienDong; // 'XUAT_BAN_DON', 'HOAN_TRA_DON_HUY', 'NHAP_HANG_HOAN_DAT_CHUAN', 'NHAP_KHO_MOI', 'XUAT_HU_HONG', 'DIEU_CHINH_KIEM_KE'

    @Column(name = "so_luong_thay_doi", nullable = false)
    private Integer soLuongThayDoi;

    @Column(name = "ton_truoc", nullable = false)
    private Integer tonTruoc;

    @Column(name = "ton_sau", nullable = false)
    private Integer tonSau;

    @Column(name = "khoa_idempotency", nullable = false, unique = true, length = 160)
    private String khoaIdempotency;

    @Column(columnDefinition = "text")
    private String lyDo;

    @Column(name = "actor_tai_khoan_id")
    private Long actorTaiKhoanId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_the_san_pham_id", insertable = false, updatable = false)
    private BienTheSanPhamEntity bienTheSanPham;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chi_tiet_don_hang_id", insertable = false, updatable = false)
    private ChiTietDonHangEntity chiTietDonHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_tai_khoan_id", insertable = false, updatable = false)
    private TaiKhoanNoiBoEntity actor;

    public BienDongTonKhoEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBienTheSanPhamId() { return bienTheSanPhamId; }
    public void setBienTheSanPhamId(Long bienTheSanPhamId) { this.bienTheSanPhamId = bienTheSanPhamId; }

    public Long getChiTietDonHangId() { return chiTietDonHangId; }
    public void setChiTietDonHangId(Long chiTietDonHangId) { this.chiTietDonHangId = chiTietDonHangId; }

    public Long getChiTietHangHoanId() { return chiTietHangHoanId; }
    public void setChiTietHangHoanId(Long chiTietHangHoanId) { this.chiTietHangHoanId = chiTietHangHoanId; }

    public String getLoaiBienDong() { return loaiBienDong; }
    public void setLoaiBienDong(String loaiBienDong) { this.loaiBienDong = loaiBienDong; }

    public Integer getSoLuongThayDoi() { return soLuongThayDoi; }
    public void setSoLuongThayDoi(Integer soLuongThayDoi) { this.soLuongThayDoi = soLuongThayDoi; }

    public Integer getTonTruoc() { return tonTruoc; }
    public void setTonTruoc(Integer tonTruoc) { this.tonTruoc = tonTruoc; }

    public Integer getTonSau() { return tonSau; }
    public void setTonSau(Integer tonSau) { this.tonSau = tonSau; }

    public String getKhoaIdempotency() { return khoaIdempotency; }
    public void setKhoaIdempotency(String khoaIdempotency) { this.khoaIdempotency = khoaIdempotency; }

    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }

    public Long getActorTaiKhoanId() { return actorTaiKhoanId; }
    public void setActorTaiKhoanId(Long actorTaiKhoanId) { this.actorTaiKhoanId = actorTaiKhoanId; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public BienTheSanPhamEntity getBienTheSanPham() { return bienTheSanPham; }
    public void setBienTheSanPham(BienTheSanPhamEntity bienTheSanPham) { this.bienTheSanPham = bienTheSanPham; }

    public ChiTietDonHangEntity getChiTietDonHang() { return chiTietDonHang; }
    public void setChiTietDonHang(ChiTietDonHangEntity chiTietDonHang) { this.chiTietDonHang = chiTietDonHang; }

    public TaiKhoanNoiBoEntity getActor() { return actor; }
    public void setActor(TaiKhoanNoiBoEntity actor) { this.actor = actor; }
}
