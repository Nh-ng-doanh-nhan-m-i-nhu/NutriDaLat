package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;

@Entity
@Table(name = "cau_hinh_trang_chu")
public class CauHinhTrangChuEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_cau_hinh", nullable = false, unique = true, length = 80)
    private String maCauHinh;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "du_lieu", nullable = false, columnDefinition = "jsonb")
    private String duLieu;

    @Column(nullable = false)
    private Integer version = 1;

    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public CauHinhTrangChuEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMaCauHinh() { return maCauHinh; }
    public void setMaCauHinh(String maCauHinh) { this.maCauHinh = maCauHinh; }

    public String getDuLieu() { return duLieu; }
    public void setDuLieu(String duLieu) { this.duLieu = duLieu; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public Long getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(Long updatedBy) { this.updatedBy = updatedBy; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
