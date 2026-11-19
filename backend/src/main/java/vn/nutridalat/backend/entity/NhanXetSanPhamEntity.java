package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "nhan_xet_san_pham")
public class NhanXetSanPhamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chi_tiet_don_hang_id", nullable = false, unique = true)
    private Long chiTietDonHangId;

    @Column(name = "quyen_truy_cap_don_hang_id", nullable = false, unique = true)
    private Long quyenTruyCapDonHangId;

    @Column(name = "noi_dung", nullable = false, columnDefinition = "text")
    private String noiDung;

    @Column(nullable = false, length = 20)
    private String trangThai = "CHO_DUYET"; // 'CHO_DUYET', 'DA_DUYET', 'TU_CHOI'

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;

    @Column(name = "reviewer_tai_khoan_id")
    private Long reviewerTaiKhoanId;

    @Column(name = "ly_do_tu_choi", columnDefinition = "text")
    private String lyDoTuChoi;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chi_tiet_don_hang_id", insertable = false, updatable = false)
    private ChiTietDonHangEntity chiTietDonHang;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quyen_truy_cap_don_hang_id", insertable = false, updatable = false)
    private QuyenTruyCapDonHangEntity quyenTruyCap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_tai_khoan_id", insertable = false, updatable = false)
    private TaiKhoanNoiBoEntity reviewer;

    @OneToMany(mappedBy = "nhanXet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AnhNhanXetEntity> danhSachAnh = new ArrayList<>();

    public NhanXetSanPhamEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getChiTietDonHangId() { return chiTietDonHangId; }
    public void setChiTietDonHangId(Long chiTietDonHangId) { this.chiTietDonHangId = chiTietDonHangId; }

    public Long getQuyenTruyCapDonHangId() { return quyenTruyCapDonHangId; }
    public void setQuyenTruyCapDonHangId(Long quyenTruyCapDonHangId) { this.quyenTruyCapDonHangId = quyenTruyCapDonHangId; }

    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(OffsetDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

    public Long getReviewerTaiKhoanId() { return reviewerTaiKhoanId; }
    public void setReviewerTaiKhoanId(Long reviewerTaiKhoanId) { this.reviewerTaiKhoanId = reviewerTaiKhoanId; }

    public String getLyDoTuChoi() { return lyDoTuChoi; }
    public void setLyDoTuChoi(String lyDoTuChoi) { this.lyDoTuChoi = lyDoTuChoi; }

    public ChiTietDonHangEntity getChiTietDonHang() { return chiTietDonHang; }
    public void setChiTietDonHang(ChiTietDonHangEntity chiTietDonHang) { this.chiTietDonHang = chiTietDonHang; }

    public QuyenTruyCapDonHangEntity getQuyenTruyCap() { return quyenTruyCap; }
    public void setQuyenTruyCap(QuyenTruyCapDonHangEntity quyenTruyCap) { this.quyenTruyCap = quyenTruyCap; }

    public TaiKhoanNoiBoEntity getReviewer() { return reviewer; }
    public void setReviewer(TaiKhoanNoiBoEntity reviewer) { this.reviewer = reviewer; }

    public List<AnhNhanXetEntity> getDanhSachAnh() { return danhSachAnh; }
    public void setDanhSachAnh(List<AnhNhanXetEntity> danhSachAnh) { this.danhSachAnh = danhSachAnh; }
}
