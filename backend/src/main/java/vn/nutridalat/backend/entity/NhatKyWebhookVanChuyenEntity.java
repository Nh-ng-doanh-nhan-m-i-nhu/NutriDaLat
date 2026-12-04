package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "nhat_ky_webhook_van_chuyen",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_nkwh_su_kien",
        columnNames = {"ma_hang_van_chuyen", "ma_su_kien_ngoai"}
    )
)
public class NhatKyWebhookVanChuyenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_hang_van_chuyen", nullable = false, length = 32)
    private String maHangVanChuyen;

    @Column(name = "ma_su_kien_ngoai", length = 128)
    private String maSuKienNgoai;

    @Column(name = "ma_van_don_doi_tac", length = 80)
    private String maVanDonDoiTac;

    @Column(name = "don_hang_id")
    private Long donHangId;

    @Column(name = "trang_thai_doi_tac", length = 60)
    private String trangThaiDoiTac;

    @Column(name = "trang_thai_chuan", length = 40)
    private String trangThaiChuan;

    @Column(name = "noi_dung_tho", nullable = false, columnDefinition = "text")
    private String noiDungTho;

    @Column(name = "ket_qua_xu_ly", nullable = false, length = 32)
    private String ketQuaXuLy = "DA_NHAN";

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public NhatKyWebhookVanChuyenEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMaHangVanChuyen() { return maHangVanChuyen; }
    public void setMaHangVanChuyen(String maHangVanChuyen) { this.maHangVanChuyen = maHangVanChuyen; }

    public String getMaSuKienNgoai() { return maSuKienNgoai; }
    public void setMaSuKienNgoai(String maSuKienNgoai) { this.maSuKienNgoai = maSuKienNgoai; }

    public String getMaVanDonDoiTac() { return maVanDonDoiTac; }
    public void setMaVanDonDoiTac(String maVanDonDoiTac) { this.maVanDonDoiTac = maVanDonDoiTac; }

    public Long getDonHangId() { return donHangId; }
    public void setDonHangId(Long donHangId) { this.donHangId = donHangId; }

    public String getTrangThaiDoiTac() { return trangThaiDoiTac; }
    public void setTrangThaiDoiTac(String trangThaiDoiTac) { this.trangThaiDoiTac = trangThaiDoiTac; }

    public String getTrangThaiChuan() { return trangThaiChuan; }
    public void setTrangThaiChuan(String trangThaiChuan) { this.trangThaiChuan = trangThaiChuan; }

    public String getNoiDungTho() { return noiDungTho; }
    public void setNoiDungTho(String noiDungTho) { this.noiDungTho = noiDungTho; }

    public String getKetQuaXuLy() { return ketQuaXuLy; }
    public void setKetQuaXuLy(String ketQuaXuLy) { this.ketQuaXuLy = ketQuaXuLy; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
