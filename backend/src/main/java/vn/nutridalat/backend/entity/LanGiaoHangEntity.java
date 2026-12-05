package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lan_giao_hang")
public class LanGiaoHangEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "don_hang_id", nullable = false)
    private Long donHangId;

    @Column(name = "lan_thu", nullable = false)
    private Short lanThu;

    @Column(name = "ket_qua", nullable = false, length = 24)
    private String ketQua; // 'DANG_XU_LY', 'THANH_CONG', 'THAT_BAI'

    @Column(name = "thoi_diem_ban_giao")
    private OffsetDateTime thoiDiemBanGiao;

    @Column(name = "thoi_diem_ket_thuc")
    private OffsetDateTime thoiDiemKetThuc;

    @Column(name = "ly_do_that_bai", columnDefinition = "text")
    private String lyDoThatBai;

    @Column(name = "actor_tai_khoan_id")
    private Long actorTaiKhoanId;

    @Column(name = "ma_hang_van_chuyen", nullable = false, length = 32)
    private String maHangVanChuyen = "NOI_BO";

    @Column(name = "ma_dich_vu_van_chuyen", length = 64)
    private String maDichVuVanChuyen;

    @Column(name = "ma_van_don_doi_tac", length = 80)
    private String maVanDonDoiTac;

    @Column(name = "trang_thai_doi_tac", length = 40)
    private String trangThaiDoiTac;

    @Column(name = "duong_dan_in_nhan", columnDefinition = "text")
    private String duongDanInNhan;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "du_lieu_doi_tac", columnDefinition = "jsonb")
    private String duLieuDoiTac;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_hang_id", insertable = false, updatable = false)
    private DonHangEntity donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_tai_khoan_id", insertable = false, updatable = false)
    private TaiKhoanNoiBoEntity actor;

    public LanGiaoHangEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonHangId() { return donHangId; }
    public void setDonHangId(Long donHangId) { this.donHangId = donHangId; }

    public Short getLanThu() { return lanThu; }
    public void setLanThu(Short lanThu) { this.lanThu = lanThu; }

    public String getKetQua() { return ketQua; }
    public void setKetQua(String ketQua) { this.ketQua = ketQua; }

    public OffsetDateTime getThoiDiemBanGiao() { return thoiDiemBanGiao; }
    public void setThoiDiemBanGiao(OffsetDateTime thoiDiemBanGiao) { this.thoiDiemBanGiao = thoiDiemBanGiao; }

    public OffsetDateTime getThoiDiemKetThuc() { return thoiDiemKetThuc; }
    public void setThoiDiemKetThuc(OffsetDateTime thoiDiemKetThuc) { this.thoiDiemKetThuc = thoiDiemKetThuc; }

    public String getLyDoThatBai() { return lyDoThatBai; }
    public void setLyDoThatBai(String lyDoThatBai) { this.lyDoThatBai = lyDoThatBai; }

    public Long getActorTaiKhoanId() { return actorTaiKhoanId; }
    public void setActorTaiKhoanId(Long actorTaiKhoanId) { this.actorTaiKhoanId = actorTaiKhoanId; }

    public String getMaHangVanChuyen() { return maHangVanChuyen; }
    public void setMaHangVanChuyen(String maHangVanChuyen) { this.maHangVanChuyen = maHangVanChuyen; }

    public String getMaDichVuVanChuyen() { return maDichVuVanChuyen; }
    public void setMaDichVuVanChuyen(String maDichVuVanChuyen) { this.maDichVuVanChuyen = maDichVuVanChuyen; }

    public String getMaVanDonDoiTac() { return maVanDonDoiTac; }
    public void setMaVanDonDoiTac(String maVanDonDoiTac) { this.maVanDonDoiTac = maVanDonDoiTac; }

    public String getTrangThaiDoiTac() { return trangThaiDoiTac; }
    public void setTrangThaiDoiTac(String trangThaiDoiTac) { this.trangThaiDoiTac = trangThaiDoiTac; }

    public String getDuongDanInNhan() { return duongDanInNhan; }
    public void setDuongDanInNhan(String duongDanInNhan) { this.duongDanInNhan = duongDanInNhan; }

    public String getDuLieuDoiTac() { return duLieuDoiTac; }
    public void setDuLieuDoiTac(String duLieuDoiTac) { this.duLieuDoiTac = duLieuDoiTac; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public DonHangEntity getDonHang() { return donHang; }
    public void setDonHang(DonHangEntity donHang) { this.donHang = donHang; }

    public TaiKhoanNoiBoEntity getActor() { return actor; }
    public void setActor(TaiKhoanNoiBoEntity actor) { this.actor = actor; }
}
