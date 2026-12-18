package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "anh_xa_dia_gioi_van_chuyen",
    uniqueConstraints = @UniqueConstraint(name = "uq_axdg_phuong_hang", columnNames = {"phuong_xa_id", "ma_hang"})
)
public class AnhXaDiaGioiVanChuyenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phuong_xa_id", nullable = false)
    private Long phuongXaId;

    @Column(name = "ma_hang", nullable = false, length = 32)
    private String maHang;

    @Column(name = "ma_tinh_doi_tac", length = 64)
    private String maTinhDoiTac;

    @Column(name = "ten_tinh_doi_tac", length = 180)
    private String tenTinhDoiTac;

    @Column(name = "ma_huyen_doi_tac", length = 64)
    private String maHuyenDoiTac;

    @Column(name = "ten_huyen_doi_tac", length = 180)
    private String tenHuyenDoiTac;

    @Column(name = "ma_xa_doi_tac", length = 64)
    private String maXaDoiTac;

    @Column(name = "ten_xa_doi_tac", length = 180)
    private String tenXaDoiTac;

    @Column(name = "che_do_2_cap", nullable = false)
    private Boolean cheDo2Cap = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "du_lieu_goc", columnDefinition = "jsonb")
    private String duLieuGoc;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public AnhXaDiaGioiVanChuyenEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPhuongXaId() { return phuongXaId; }
    public void setPhuongXaId(Long phuongXaId) { this.phuongXaId = phuongXaId; }

    public String getMaHang() { return maHang; }
    public void setMaHang(String maHang) { this.maHang = maHang; }

    public String getMaTinhDoiTac() { return maTinhDoiTac; }
    public void setMaTinhDoiTac(String maTinhDoiTac) { this.maTinhDoiTac = maTinhDoiTac; }

    public String getTenTinhDoiTac() { return tenTinhDoiTac; }
    public void setTenTinhDoiTac(String tenTinhDoiTac) { this.tenTinhDoiTac = tenTinhDoiTac; }

    public String getMaHuyenDoiTac() { return maHuyenDoiTac; }
    public void setMaHuyenDoiTac(String maHuyenDoiTac) { this.maHuyenDoiTac = maHuyenDoiTac; }

    public String getTenHuyenDoiTac() { return tenHuyenDoiTac; }
    public void setTenHuyenDoiTac(String tenHuyenDoiTac) { this.tenHuyenDoiTac = tenHuyenDoiTac; }

    public String getMaXaDoiTac() { return maXaDoiTac; }
    public void setMaXaDoiTac(String maXaDoiTac) { this.maXaDoiTac = maXaDoiTac; }

    public String getTenXaDoiTac() { return tenXaDoiTac; }
    public void setTenXaDoiTac(String tenXaDoiTac) { this.tenXaDoiTac = tenXaDoiTac; }

    public Boolean getCheDo2Cap() { return cheDo2Cap; }
    public void setCheDo2Cap(Boolean cheDo2Cap) { this.cheDo2Cap = cheDo2Cap; }

    public String getDuLieuGoc() { return duLieuGoc; }
    public void setDuLieuGoc(String duLieuGoc) { this.duLieuGoc = duLieuGoc; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
