package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "anh_nhan_xet")
public class AnhNhanXetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nhan_xet_id", nullable = false)
    private Long nhanXetId;

    @Column(name = "object_key", nullable = false, columnDefinition = "text")
    private String objectKey;

    @Column(name = "thu_tu", nullable = false)
    private Short thuTu;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "kich_thuoc_bytes", nullable = false)
    private Long kichThuocBytes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nhan_xet_id", insertable = false, updatable = false)
    private NhanXetSanPhamEntity nhanXet;

    public AnhNhanXetEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getNhanXetId() { return nhanXetId; }
    public void setNhanXetId(Long nhanXetId) { this.nhanXetId = nhanXetId; }

    public String getObjectKey() { return objectKey; }
    public void setObjectKey(String objectKey) { this.objectKey = objectKey; }

    public Short getThuTu() { return thuTu; }
    public void setThuTu(Short thuTu) { this.thuTu = thuTu; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public Long getKichThuocBytes() { return kichThuocBytes; }
    public void setKichThuocBytes(Long kichThuocBytes) { this.kichThuocBytes = kichThuocBytes; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public NhanXetSanPhamEntity getNhanXet() { return nhanXet; }
    public void setNhanXet(NhanXetSanPhamEntity nhanXet) { this.nhanXet = nhanXet; }
}
