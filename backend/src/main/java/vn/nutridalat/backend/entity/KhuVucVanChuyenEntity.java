package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "khu_vuc_van_chuyen")
public class KhuVucVanChuyenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_vung", nullable = false, unique = true, length = 32)
    private String maVung;

    @Column(name = "ten_vung", nullable = false, length = 120)
    private String tenVung;

    @Column(name = "mo_ta", length = 255)
    private String moTa;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public KhuVucVanChuyenEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMaVung() { return maVung; }
    public void setMaVung(String maVung) { this.maVung = maVung; }

    public String getTenVung() { return tenVung; }
    public void setTenVung(String tenVung) { this.tenVung = tenVung; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
