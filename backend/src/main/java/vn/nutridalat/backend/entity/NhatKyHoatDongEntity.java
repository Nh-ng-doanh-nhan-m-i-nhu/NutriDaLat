package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;

@Entity
@Table(name = "nhat_ky_hoat_dong")
public class NhatKyHoatDongEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actor_tai_khoan_id")
    private Long actorTaiKhoanId;

    @Column(name = "loai_su_kien", nullable = false, length = 80)
    private String loaiSuKien;

    @Column(nullable = false, length = 80)
    private String doiTuong;

    @Column(name = "doi_tuong_id", length = 100)
    private String doiTuongId;

    @Column(name = "request_id", length = 100)
    private String requestId;

    @Column(nullable = false, length = 24)
    private String ketQua;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private String metadata = "{}";

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_tai_khoan_id", insertable = false, updatable = false)
    private TaiKhoanNoiBoEntity actor;

    public NhatKyHoatDongEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getActorTaiKhoanId() { return actorTaiKhoanId; }
    public void setActorTaiKhoanId(Long actorTaiKhoanId) { this.actorTaiKhoanId = actorTaiKhoanId; }

    public String getLoaiSuKien() { return loaiSuKien; }
    public void setLoaiSuKien(String loaiSuKien) { this.loaiSuKien = loaiSuKien; }

    public String getDoiTuong() { return doiTuong; }
    public void setDoiTuong(String doiTuong) { this.doiTuong = doiTuong; }

    public String getDoiTuongId() { return doiTuongId; }
    public void setDoiTuongId(String doiTuongId) { this.doiTuongId = doiTuongId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getKetQua() { return ketQua; }
    public void setKetQua(String ketQua) { this.ketQua = ketQua; }

    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public TaiKhoanNoiBoEntity getActor() { return actor; }
    public void setActor(TaiKhoanNoiBoEntity actor) { this.actor = actor; }
}
