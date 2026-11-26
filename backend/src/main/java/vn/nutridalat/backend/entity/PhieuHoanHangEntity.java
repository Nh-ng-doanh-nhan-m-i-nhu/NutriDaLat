package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "phieu_hoan_hang")
public class PhieuHoanHangEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "don_hang_id", nullable = false, unique = true)
    private Long donHangId; // D-06: mỗi đơn tối đa 1 phiếu hoàn tổng hợp

    @Column(name = "lan_giao_hang_id", unique = true)
    private Long lanGiaoHangId;

    @Column(nullable = false, length = 24)
    private String trangThai; // 'CHO_TIEP_NHAN', 'DA_TIEP_NHAN_KIEM_TRA', 'HOAN_TAT'

    @Column(columnDefinition = "text")
    private String lyDo;

    @Column(name = "thoi_diem_xac_nhan_nhan")
    private OffsetDateTime thoiDiemXacNhanNhan;

    @Column(name = "actor_tiep_nhan_id")
    private Long actorTiepNhanId;

    @Column(name = "ghi_chu_kiem_tra", columnDefinition = "text")
    private String ghiChuKiemTra;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_hang_id", insertable = false, updatable = false)
    private DonHangEntity donHang;

    @OneToMany(mappedBy = "phieuHoanHang", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietHangHoanEntity> chiTiets = new ArrayList<>();

    public PhieuHoanHangEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonHangId() { return donHangId; }
    public void setDonHangId(Long donHangId) { this.donHangId = donHangId; }

    public Long getLanGiaoHangId() { return lanGiaoHangId; }
    public void setLanGiaoHangId(Long lanGiaoHangId) { this.lanGiaoHangId = lanGiaoHangId; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }

    public OffsetDateTime getThoiDiemXacNhanNhan() { return thoiDiemXacNhanNhan; }
    public void setThoiDiemXacNhanNhan(OffsetDateTime thoiDiemXacNhanNhan) { this.thoiDiemXacNhanNhan = thoiDiemXacNhanNhan; }

    public Long getActorTiepNhanId() { return actorTiepNhanId; }
    public void setActorTiepNhanId(Long actorTiepNhanId) { this.actorTiepNhanId = actorTiepNhanId; }

    public String getGhiChuKiemTra() { return ghiChuKiemTra; }
    public void setGhiChuKiemTra(String ghiChuKiemTra) { this.ghiChuKiemTra = ghiChuKiemTra; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public DonHangEntity getDonHang() { return donHang; }
    public void setDonHang(DonHangEntity donHang) { this.donHang = donHang; }

    public List<ChiTietHangHoanEntity> getChiTiets() { return chiTiets; }
    public void setChiTiets(List<ChiTietHangHoanEntity> chiTiets) { this.chiTiets = chiTiets; }
}
