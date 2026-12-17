package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "khuyen_mai")
public class KhuyenMaiEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_khuyen_mai", nullable = false, unique = true, length = 50)
    private String maKhuyenMai;

    @Column(name = "ten_khuyen_mai", nullable = false, length = 180)
    private String tenKhuyenMai;

    @Column(name = "mo_ta", length = 500)
    private String moTa;

    @Column(name = "phan_tram_giam", precision = 5, scale = 2)
    private BigDecimal phanTramGiam;

    @Column(name = "so_tien_giam", precision = 14, scale = 0)
    private BigDecimal soTienGiam;

    @Column(name = "don_toi_thieu", nullable = false, precision = 14, scale = 0)
    private BigDecimal donToiThieu = BigDecimal.ZERO;

    @Column(name = "giam_toi_da", precision = 14, scale = 0)
    private BigDecimal giamToiDa;

    @Column(name = "ngay_bat_dau", nullable = false)
    private OffsetDateTime ngayBatDau;

    @Column(name = "ngay_ket_thuc", nullable = false)
    private OffsetDateTime ngayKetThuc;

    @Column(name = "kich_hoat", nullable = false)
    private Boolean kichHoat = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "chi_thanh_vien", nullable = false)
    private boolean chiThanhVien;

    public boolean isChiThanhVien() { return chiThanhVien; }
    public void setChiThanhVien(boolean chiThanhVien) { this.chiThanhVien = chiThanhVien; }

    public KhuyenMaiEntity() {}

    public KhuyenMaiEntity(String maKhuyenMai, String tenKhuyenMai, String moTa,
                           BigDecimal phanTramGiam, BigDecimal soTienGiam,
                           BigDecimal donToiThieu, BigDecimal giamToiDa,
                           OffsetDateTime ngayBatDau, OffsetDateTime ngayKetThuc, Boolean kichHoat) {
        this.maKhuyenMai = maKhuyenMai;
        this.tenKhuyenMai = tenKhuyenMai;
        this.moTa = moTa;
        this.phanTramGiam = phanTramGiam;
        this.soTienGiam = soTienGiam;
        this.donToiThieu = donToiThieu != null ? donToiThieu : BigDecimal.ZERO;
        this.giamToiDa = giamToiDa;
        this.ngayBatDau = ngayBatDau;
        this.ngayKetThuc = ngayKetThuc;
        this.kichHoat = kichHoat != null ? kichHoat : true;
        this.createdAt = OffsetDateTime.now();
    }

    @Transient
    public boolean isHieuLuc() {
        if (!Boolean.TRUE.equals(kichHoat) || ngayBatDau == null || ngayKetThuc == null) {
            return false;
        }
        OffsetDateTime now = OffsetDateTime.now();
        return !now.isBefore(ngayBatDau) && now.isBefore(ngayKetThuc);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMaKhuyenMai() { return maKhuyenMai; }
    public void setMaKhuyenMai(String maKhuyenMai) { this.maKhuyenMai = maKhuyenMai; }

    public String getTenKhuyenMai() { return tenKhuyenMai; }
    public void setTenKhuyenMai(String tenKhuyenMai) { this.tenKhuyenMai = tenKhuyenMai; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public BigDecimal getPhanTramGiam() { return phanTramGiam; }
    public void setPhanTramGiam(BigDecimal phanTramGiam) { this.phanTramGiam = phanTramGiam; }

    public BigDecimal getSoTienGiam() { return soTienGiam; }
    public void setSoTienGiam(BigDecimal soTienGiam) { this.soTienGiam = soTienGiam; }

    public BigDecimal getDonToiThieu() { return donToiThieu; }
    public void setDonToiThieu(BigDecimal donToiThieu) { this.donToiThieu = donToiThieu; }

    public BigDecimal getGiamToiDa() { return giamToiDa; }
    public void setGiamToiDa(BigDecimal giamToiDa) { this.giamToiDa = giamToiDa; }

    public OffsetDateTime getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(OffsetDateTime ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public OffsetDateTime getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(OffsetDateTime ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }

    public Boolean getKichHoat() { return kichHoat; }
    public void setKichHoat(Boolean kichHoat) { this.kichHoat = kichHoat; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
