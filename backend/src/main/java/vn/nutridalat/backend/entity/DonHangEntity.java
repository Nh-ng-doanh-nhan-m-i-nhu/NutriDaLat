package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "don_hang", uniqueConstraints = @UniqueConstraint(name = "uq_don_hang_giao_dich_vietqr",
        columnNames = {"vietqr_so_tai_khoan", "vietqr_ma_giao_dich"}))
public class DonHangEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tai_khoan_khach_hang_id",
            foreignKey = @ForeignKey(name = "fk_don_hang_tai_khoan_khach_hang"))
    private TaiKhoanKhachHangEntity taiKhoanKhachHang;

    @Column(name = "ma_don_hang", nullable = false, unique = true, length = 32)
    private String maDonHang;

    @Column(name = "khoa_idempotency", nullable = false, unique = true, length = 128)
    private String khoaIdempotency;

    @Column(name = "hash_yeu_cau", nullable = false, length = 128)
    private String hashYeuCau;

    @Column(name = "trang_thai", nullable = false, length = 32)
    private String trangThai; // CHO_XAC_NHAN, DANG_CHUAN_BI, DANG_GIAO, GIAO_THANH_CONG, GIAO_THAT_BAI, CHO_HOAN_HANG, DA_HOAN_HANG, DA_HUY

    @Column(name = "ho_ten_nguoi_nhan", nullable = false, length = 180)
    private String hoTenNguoiNhan;

    @Column(name = "so_dien_thoai", nullable = false, length = 30)
    private String soDienThoai;

    @Column(name = "tinh_thanh_id", nullable = false)
    private Long tinhThanhId;

    @Column(name = "phuong_xa_id", nullable = false)
    private Long phuongXaId;

    @Column(name = "ma_tinh_snapshot", length = 30)
    private String maTinhSnapshot;

    @Column(name = "ten_tinh_snapshot", nullable = false, length = 180)
    private String tenTinhSnapshot;

    @Column(name = "ma_phuong_xa_snapshot", length = 30)
    private String maPhuongXaSnapshot;

    @Column(name = "ten_phuong_xa_snapshot", nullable = false, length = 180)
    private String tenPhuongXaSnapshot;

    @Column(name = "dia_chi_chi_tiet", nullable = false, length = 500)
    private String diaChiChiTiet;

    @Column(name = "ghi_chu_giao_hang", length = 1000)
    private String ghiChuGiaoHang;

    @Column(name = "bang_phi_van_chuyen_id")
    private Long bangPhiVanChuyenId;

    @Column(name = "loai_quy_tac_phi", nullable = false, length = 16)
    private String loaiQuyTacPhi; // 'KM_STEP', 'FALLBACK_ZONE', 'HANG_VAN_CHUYEN'

    @Column(name = "khoang_cach_km", precision = 8, scale = 3)
    private BigDecimal khoangCachKm;

    @Column(name = "nguon_khoang_cach", nullable = false, length = 30)
    private String nguonKhoangCach; // 'GEOAPIFY_PRECISE', 'GEOAPIFY_STREET', 'GEOAPIFY_CENTROID', 'FALLBACK', 'API_HANG'

    @Column(name = "phuong_thuc_tinh_phi", nullable = false, length = 30)
    private String phuongThucTinhPhi; // 'GEOAPIFY_KM', 'FALLBACK_ZONE', 'HANG_VAN_CHUYEN'

    @Column(name = "khu_vuc_van_chuyen_snapshot", nullable = false, length = 40)
    private String khuVucVanChuyenSnapshot;

    @Column(name = "ma_hang_van_chuyen", nullable = false, length = 32)
    private String maHangVanChuyen = "NOI_BO";

    @Column(name = "ten_hang_van_chuyen", length = 120)
    private String tenHangVanChuyen;

    @Column(name = "ma_dich_vu_van_chuyen", length = 64)
    private String maDichVuVanChuyen;

    @Column(name = "ten_dich_vu_van_chuyen", length = 120)
    private String tenDichVuVanChuyen;

    @Column(name = "ten_hang_tren_bien_nhan", length = 120)
    private String tenHangTrenBienNhan;

    @Column(name = "ma_van_don_tren_bien_nhan", length = 80)
    private String maVanDonTrenBienNhan;

    @Column(name = "ghi_nhan_van_don_at")
    private OffsetDateTime ghiNhanVanDonAt;

    @Column(name = "ma_van_don_doi_tac", length = 80)
    private String maVanDonDoiTac;

    @Column(name = "trang_thai_van_don_doi_tac", length = 40)
    private String trangThaiVanDonDoiTac;

    @Column(name = "duong_dan_in_nhan", columnDefinition = "text")
    private String duongDanInNhan;

    @Column(name = "khoi_luong_gram")
    private Integer khoiLuongGram;

    @Column(name = "thoi_gian_giao_du_kien")
    private OffsetDateTime thoiGianGiaoDuKien;

    @Column(name = "phi_van_chuyen_doi_tac", precision = 14, scale = 0)
    private BigDecimal phiVanChuyenDoiTac;

    @Column(name = "tien_hang", nullable = false, precision = 14, scale = 0)
    private BigDecimal tienHang;

    @Column(name = "ma_khuyen_mai", length = 50)
    private String maKhuyenMai;

    @Column(name = "tien_giam_gia", nullable = false, precision = 14, scale = 0)
    private BigDecimal tienGiamGia = BigDecimal.ZERO;

    @Column(name = "phi_van_chuyen", nullable = false, precision = 14, scale = 0)
    private BigDecimal phiVanChuyen;

    @Column(name = "tong_cod", nullable = false, precision = 14, scale = 0)
    private BigDecimal tongCod;

    @Column(name = "phuong_thuc_thanh_toan", nullable = false, length = 16)
    private String phuongThucThanhToan = "COD";

    // Đọc trạng thái của đơn cũ đã được lưu trước khi ngừng tích hợp.
    @Column(name = "trang_thai_vnpay", length = 20, insertable = false, updatable = false)
    private String trangThaiVnpay;

    @Column(name = "vietqr_so_tai_khoan", length = 19)
    private String vietqrSoTaiKhoan;

    @Column(name = "vietqr_ngan_hang", length = 8)
    private String vietqrNganHang;

    @Column(name = "vietqr_ten_tai_khoan", length = 180)
    private String vietqrTenTaiKhoan;

    @Column(name = "vietqr_ma_giao_dich", length = 64)
    private String vietqrMaGiaoDich;

    @Column(name = "vietqr_xac_nhan_at")
    private OffsetDateTime vietqrXacNhanAt;

    @Column(name = "vietqr_ma_thanh_toan", length = 25, unique = true, updatable = false)
    private String vietqrMaThanhToan;

    @Column(name = "vietqr_phat_hanh_at", updatable = false)
    private OffsetDateTime vietqrPhatHanhAt;

    @Column(name = "vietqr_so_tien_yeu_cau", precision = 14, scale = 0, updatable = false)
    private BigDecimal vietqrSoTienYeuCau;

    @Column(name = "vietqr_tien_te", length = 3, updatable = false)
    private String vietqrTienTe;

    @Column(name = "vietqr_sepay_giao_dich_id", unique = true)
    private UUID vietqrSepayGiaoDichId;

    @Column(name = "thanh_toan_ma_phien", length = 48)
    private String thanhToanMaPhien;

    @Column(name = "thanh_toan_lien_ket", length = 2048)
    private String thanhToanLienKet;

    @Column(name = "thanh_toan_het_han_at")
    private OffsetDateTime thanhToanHetHanAt;

    public OffsetDateTime getThanhToanHetHanAt() { return thanhToanHetHanAt; }
    public void setThanhToanHetHanAt(OffsetDateTime value) { thanhToanHetHanAt = value; }

    @Column(name = "thanh_toan_trang_thai", length = 20)
    private String thanhToanTrangThai;

    @Column(name = "thanh_toan_ma_giao_dich", length = 64)
    private String thanhToanMaGiaoDich;

    @Column(name = "thanh_toan_xac_nhan_at")
    private OffsetDateTime thanhToanXacNhanAt;

    @Column(name = "so_ngay_giao_min", nullable = false)
    private Short soNgayGiaoMin;

    @Column(name = "so_ngay_giao_max", nullable = false)
    private Short soNgayGiaoMax;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "confirmed_at")
    private OffsetDateTime confirmedAt;

    @Column(name = "handed_to_carrier_at")
    private OffsetDateTime handedToCarrierAt;

    @Column(name = "dat_khi_dang_nhap", nullable = false)
    private boolean datKhiDangNhap;

    public boolean isDatKhiDangNhap() { return datKhiDangNhap; }
    public void setDatKhiDangNhap(boolean datKhiDangNhap) { this.datKhiDangNhap = datKhiDangNhap; }

    @Column(name = "delivered_at")
    private OffsetDateTime deliveredAt;

    @Column(name = "cancelled_at")
    private OffsetDateTime cancelledAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @OneToMany(mappedBy = "donHang", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietDonHangEntity> chiTiets = new ArrayList<>();

    @OneToMany(mappedBy = "donHang", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LichSuDonHangEntity> lichSus = new ArrayList<>();

    public DonHangEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TaiKhoanKhachHangEntity getTaiKhoanKhachHang() { return taiKhoanKhachHang; }
    public void setTaiKhoanKhachHang(TaiKhoanKhachHangEntity taiKhoanKhachHang) {
        this.taiKhoanKhachHang = taiKhoanKhachHang;
    }

    public String getMaDonHang() { return maDonHang; }
    public void setMaDonHang(String maDonHang) { this.maDonHang = maDonHang; }

    public String getKhoaIdempotency() { return khoaIdempotency; }
    public void setKhoaIdempotency(String khoaIdempotency) { this.khoaIdempotency = khoaIdempotency; }

    public String getHashYeuCau() { return hashYeuCau; }
    public void setHashYeuCau(String hashYeuCau) { this.hashYeuCau = hashYeuCau; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getHoTenNguoiNhan() { return hoTenNguoiNhan; }
    public void setHoTenNguoiNhan(String hoTenNguoiNhan) { this.hoTenNguoiNhan = hoTenNguoiNhan; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public Long getTinhThanhId() { return tinhThanhId; }
    public void setTinhThanhId(Long tinhThanhId) { this.tinhThanhId = tinhThanhId; }

    public Long getPhuongXaId() { return phuongXaId; }
    public void setPhuongXaId(Long phuongXaId) { this.phuongXaId = phuongXaId; }

    public String getMaTinhSnapshot() { return maTinhSnapshot; }
    public void setMaTinhSnapshot(String maTinhSnapshot) { this.maTinhSnapshot = maTinhSnapshot; }

    public String getTenTinhSnapshot() { return tenTinhSnapshot; }
    public void setTenTinhSnapshot(String tenTinhSnapshot) { this.tenTinhSnapshot = tenTinhSnapshot; }

    public String getMaPhuongXaSnapshot() { return maPhuongXaSnapshot; }
    public void setMaPhuongXaSnapshot(String maPhuongXaSnapshot) { this.maPhuongXaSnapshot = maPhuongXaSnapshot; }

    public String getTenPhuongXaSnapshot() { return tenPhuongXaSnapshot; }
    public void setTenPhuongXaSnapshot(String tenPhuongXaSnapshot) { this.tenPhuongXaSnapshot = tenPhuongXaSnapshot; }

    public String getDiaChiChiTiet() { return diaChiChiTiet; }
    public void setDiaChiChiTiet(String diaChiChiTiet) { this.diaChiChiTiet = diaChiChiTiet; }

    public String getGhiChuGiaoHang() { return ghiChuGiaoHang; }
    public void setGhiChuGiaoHang(String ghiChuGiaoHang) { this.ghiChuGiaoHang = ghiChuGiaoHang; }

    public Long getBangPhiVanChuyenId() { return bangPhiVanChuyenId; }
    public void setBangPhiVanChuyenId(Long bangPhiVanChuyenId) { this.bangPhiVanChuyenId = bangPhiVanChuyenId; }

    public String getLoaiQuyTacPhi() { return loaiQuyTacPhi; }
    public void setLoaiQuyTacPhi(String loaiQuyTacPhi) { this.loaiQuyTacPhi = loaiQuyTacPhi; }

    public BigDecimal getKhoangCachKm() { return khoangCachKm; }
    public void setKhoangCachKm(BigDecimal khoangCachKm) { this.khoangCachKm = khoangCachKm; }

    public String getNguonKhoangCach() { return nguonKhoangCach; }
    public void setNguonKhoangCach(String nguonKhoangCach) { this.nguonKhoangCach = nguonKhoangCach; }

    public String getPhuongThucTinhPhi() { return phuongThucTinhPhi; }
    public void setPhuongThucTinhPhi(String phuongThucTinhPhi) { this.phuongThucTinhPhi = phuongThucTinhPhi; }

    public String getKhuVucVanChuyenSnapshot() { return khuVucVanChuyenSnapshot; }
    public void setKhuVucVanChuyenSnapshot(String khuVucVanChuyenSnapshot) { this.khuVucVanChuyenSnapshot = khuVucVanChuyenSnapshot; }

    public String getMaHangVanChuyen() { return maHangVanChuyen; }
    public void setMaHangVanChuyen(String maHangVanChuyen) { this.maHangVanChuyen = maHangVanChuyen; }

    public String getTenHangVanChuyen() { return tenHangVanChuyen; }
    public void setTenHangVanChuyen(String tenHangVanChuyen) { this.tenHangVanChuyen = tenHangVanChuyen; }

    public String getMaDichVuVanChuyen() { return maDichVuVanChuyen; }
    public void setMaDichVuVanChuyen(String maDichVuVanChuyen) { this.maDichVuVanChuyen = maDichVuVanChuyen; }

    public String getTenDichVuVanChuyen() { return tenDichVuVanChuyen; }
    public void setTenDichVuVanChuyen(String tenDichVuVanChuyen) { this.tenDichVuVanChuyen = tenDichVuVanChuyen; }

    public String getTenHangTrenBienNhan() { return tenHangTrenBienNhan; }
    public String getMaVanDonTrenBienNhan() { return maVanDonTrenBienNhan; }
    public OffsetDateTime getGhiNhanVanDonAt() { return ghiNhanVanDonAt; }

    public void ghiNhanVanDon(String tenHang, String maVanDon, OffsetDateTime thoiGian) {
        this.tenHangTrenBienNhan = tenHang;
        this.maVanDonTrenBienNhan = maVanDon;
        this.ghiNhanVanDonAt = thoiGian;
    }

    public String getMaVanDonDoiTac() { return maVanDonDoiTac; }
    public void setMaVanDonDoiTac(String maVanDonDoiTac) { this.maVanDonDoiTac = maVanDonDoiTac; }

    public String getTrangThaiVanDonDoiTac() { return trangThaiVanDonDoiTac; }
    public void setTrangThaiVanDonDoiTac(String trangThaiVanDonDoiTac) { this.trangThaiVanDonDoiTac = trangThaiVanDonDoiTac; }

    public String getDuongDanInNhan() { return duongDanInNhan; }
    public void setDuongDanInNhan(String duongDanInNhan) { this.duongDanInNhan = duongDanInNhan; }

    public Integer getKhoiLuongGram() { return khoiLuongGram; }
    public void setKhoiLuongGram(Integer khoiLuongGram) { this.khoiLuongGram = khoiLuongGram; }

    public OffsetDateTime getThoiGianGiaoDuKien() { return thoiGianGiaoDuKien; }
    public void setThoiGianGiaoDuKien(OffsetDateTime thoiGianGiaoDuKien) { this.thoiGianGiaoDuKien = thoiGianGiaoDuKien; }

    public BigDecimal getPhiVanChuyenDoiTac() { return phiVanChuyenDoiTac; }
    public void setPhiVanChuyenDoiTac(BigDecimal phiVanChuyenDoiTac) { this.phiVanChuyenDoiTac = phiVanChuyenDoiTac; }

    public BigDecimal getTienHang() { return tienHang; }
    public void setTienHang(BigDecimal tienHang) { this.tienHang = tienHang; }

    public String getMaKhuyenMai() { return maKhuyenMai; }
    public void setMaKhuyenMai(String maKhuyenMai) { this.maKhuyenMai = maKhuyenMai; }

    public BigDecimal getTienGiamGia() { return tienGiamGia; }
    public void setTienGiamGia(BigDecimal tienGiamGia) { this.tienGiamGia = tienGiamGia; }

    @Transient
    public String getTrangThaiThanhToan() {
        if (thanhToanTrangThai != null) {
            return thanhToanTrangThai;
        }
        if ("VNPAY".equals(phuongThucThanhToan)) {
            return trangThaiVnpay;
        }
        if ("VIETQR".equals(phuongThucThanhToan)) {
            return vietqrXacNhanAt == null ? "CHO_THANH_TOAN" : "DA_THANH_TOAN";
        }
        return deliveredAt == null ? "CHUA_THANH_TOAN" : "DA_THANH_TOAN";
    }

    @Transient
    public OffsetDateTime getThoiDiemXacNhanThanhToan() {
        if (!"DA_THANH_TOAN".equals(getTrangThaiThanhToan())) {
            return null;
        }
        if ("VIETQR".equals(phuongThucThanhToan)) {
            return vietqrXacNhanAt;
        }
        if (phuongThucThanhToan == null || "COD".equals(phuongThucThanhToan)) {
            return deliveredAt;
        }
        return thanhToanXacNhanAt;
    }

    public BigDecimal getPhiVanChuyen() { return phiVanChuyen; }
    public void setPhiVanChuyen(BigDecimal phiVanChuyen) { this.phiVanChuyen = phiVanChuyen; }

    public BigDecimal getTongCod() { return tongCod; }
    public void setTongCod(BigDecimal tongCod) { this.tongCod = tongCod; }

    public String getPhuongThucThanhToan() { return phuongThucThanhToan; }
    public void setPhuongThucThanhToan(String phuongThucThanhToan) { this.phuongThucThanhToan = phuongThucThanhToan; }

    public String getVietqrSoTaiKhoan() { return vietqrSoTaiKhoan; }
    public void setVietqrSoTaiKhoan(String vietqrSoTaiKhoan) { this.vietqrSoTaiKhoan = vietqrSoTaiKhoan; }
    public String getVietqrNganHang() { return vietqrNganHang; }
    public void setVietqrNganHang(String vietqrNganHang) { this.vietqrNganHang = vietqrNganHang; }
    public String getVietqrTenTaiKhoan() { return vietqrTenTaiKhoan; }
    public void setVietqrTenTaiKhoan(String vietqrTenTaiKhoan) { this.vietqrTenTaiKhoan = vietqrTenTaiKhoan; }
    public String getVietqrMaGiaoDich() { return vietqrMaGiaoDich; }
    public void setVietqrMaGiaoDich(String vietqrMaGiaoDich) { this.vietqrMaGiaoDich = vietqrMaGiaoDich; }
    public void setVietqrXacNhanAt(OffsetDateTime vietqrXacNhanAt) { this.vietqrXacNhanAt = vietqrXacNhanAt; }

    public void khoiTaoVietqrIntent(String ma, BigDecimal soTien, OffsetDateTime phatHanhAt) {
        if (vietqrMaThanhToan != null) throw new IllegalStateException("Mã thanh toán đã được tạo.");
        this.vietqrMaThanhToan = ma;
        this.vietqrSoTienYeuCau = soTien;
        this.vietqrPhatHanhAt = phatHanhAt;
        this.vietqrTienTe = "VND";
    }
    public String getVietqrMaThanhToan() { return vietqrMaThanhToan; }
    public OffsetDateTime getVietqrPhatHanhAt() { return vietqrPhatHanhAt; }
    public BigDecimal getVietqrSoTienYeuCau() { return vietqrSoTienYeuCau; }
    public String getVietqrTienTe() { return vietqrTienTe; }
    public UUID getVietqrSepayGiaoDichId() { return vietqrSepayGiaoDichId; }
    public void setVietqrSepayGiaoDichId(UUID id) { this.vietqrSepayGiaoDichId = id; }

    public String getThanhToanMaPhien() { return thanhToanMaPhien; }
    public void setThanhToanMaPhien(String value) { this.thanhToanMaPhien = value; }
    public String getThanhToanLienKet() { return thanhToanLienKet; }
    public void setThanhToanLienKet(String value) { this.thanhToanLienKet = value; }
    public void setThanhToanTrangThai(String value) { this.thanhToanTrangThai = value; }
    public String getThanhToanMaGiaoDich() { return thanhToanMaGiaoDich; }
    public void setThanhToanMaGiaoDich(String value) { this.thanhToanMaGiaoDich = value; }
    public void setThanhToanXacNhanAt(OffsetDateTime value) { this.thanhToanXacNhanAt = value; }

    public Short getSoNgayGiaoMin() { return soNgayGiaoMin; }
    public void setSoNgayGiaoMin(Short soNgayGiaoMin) { this.soNgayGiaoMin = soNgayGiaoMin; }

    public Short getSoNgayGiaoMax() { return soNgayGiaoMax; }
    public void setSoNgayGiaoMax(Short soNgayGiaoMax) { this.soNgayGiaoMax = soNgayGiaoMax; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(OffsetDateTime confirmedAt) { this.confirmedAt = confirmedAt; }

    public OffsetDateTime getHandedToCarrierAt() { return handedToCarrierAt; }
    public void setHandedToCarrierAt(OffsetDateTime handedToCarrierAt) { this.handedToCarrierAt = handedToCarrierAt; }

    public OffsetDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(OffsetDateTime deliveredAt) { this.deliveredAt = deliveredAt; }

    public OffsetDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(OffsetDateTime cancelledAt) { this.cancelledAt = cancelledAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<ChiTietDonHangEntity> getChiTiets() { return chiTiets; }
    public void setChiTiets(List<ChiTietDonHangEntity> chiTiets) { this.chiTiets = chiTiets; }

    public List<LichSuDonHangEntity> getLichSus() { return lichSus; }
    public void setLichSus(List<LichSuDonHangEntity> lichSus) { this.lichSus = lichSus; }
}
