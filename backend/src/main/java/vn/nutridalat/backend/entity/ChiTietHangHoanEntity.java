package vn.nutridalat.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "chi_tiet_hang_hoan")
public class ChiTietHangHoanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phieu_hoan_hang_id", nullable = false)
    private Long phieuHoanHangId;

    @Column(name = "chi_tiet_don_hang_id", nullable = false)
    private Long chiTietDonHangId;

    @Column(name = "bien_the_san_pham_id", nullable = false)
    private Long bienTheSanPhamId;

    @Column(name = "don_hang_id", nullable = false) // BLOCK-01 Option A
    private Long donHangId;

    @Column(name = "so_luong_thuc_nhan", nullable = false)
    private Integer soLuongThucNhan;

    @Column(name = "so_luong_dat_chuan", nullable = false)
    private Integer soLuongDatChuan;

    @Column(name = "so_luong_khong_dat", nullable = false)
    private Integer soLuongKhongDat;

    @Column(name = "ly_do_phan_loai", columnDefinition = "text")
    private String lyDoPhanLoai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phieu_hoan_hang_id", insertable = false, updatable = false)
    private PhieuHoanHangEntity phieuHoanHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chi_tiet_don_hang_id", insertable = false, updatable = false)
    private ChiTietDonHangEntity chiTietDonHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_the_san_pham_id", insertable = false, updatable = false)
    private BienTheSanPhamEntity bienTheSanPham;

    public ChiTietHangHoanEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPhieuHoanHangId() { return phieuHoanHangId; }
    public void setPhieuHoanHangId(Long phieuHoanHangId) { this.phieuHoanHangId = phieuHoanHangId; }

    public Long getChiTietDonHangId() { return chiTietDonHangId; }
    public void setChiTietDonHangId(Long chiTietDonHangId) { this.chiTietDonHangId = chiTietDonHangId; }

    public Long getBienTheSanPhamId() { return bienTheSanPhamId; }
    public void setBienTheSanPhamId(Long bienTheSanPhamId) { this.bienTheSanPhamId = bienTheSanPhamId; }

    public Long getDonHangId() { return donHangId; }
    public void setDonHangId(Long donHangId) { this.donHangId = donHangId; }

    public Integer getSoLuongThucNhan() { return soLuongThucNhan; }
    public void setSoLuongThucNhan(Integer soLuongThucNhan) { this.soLuongThucNhan = soLuongThucNhan; }

    public Integer getSoLuongDatChuan() { return soLuongDatChuan; }
    public void setSoLuongDatChuan(Integer soLuongDatChuan) { this.soLuongDatChuan = soLuongDatChuan; }

    public Integer getSoLuongKhongDat() { return soLuongKhongDat; }
    public void setSoLuongKhongDat(Integer soLuongKhongDat) { this.soLuongKhongDat = soLuongKhongDat; }

    public String getLyDoPhanLoai() { return lyDoPhanLoai; }
    public void setLyDoPhanLoai(String lyDoPhanLoai) { this.lyDoPhanLoai = lyDoPhanLoai; }

    public PhieuHoanHangEntity getPhieuHoanHang() { return phieuHoanHang; }
    public void setPhieuHoanHang(PhieuHoanHangEntity phieuHoanHang) { this.phieuHoanHang = phieuHoanHang; }

    public ChiTietDonHangEntity getChiTietDonHang() { return chiTietDonHang; }
    public void setChiTietDonHang(ChiTietDonHangEntity chiTietDonHang) { this.chiTietDonHang = chiTietDonHang; }

    public BienTheSanPhamEntity getBienTheSanPham() { return bienTheSanPham; }
    public void setBienTheSanPham(BienTheSanPhamEntity bienTheSanPham) { this.bienTheSanPham = bienTheSanPham; }
}
