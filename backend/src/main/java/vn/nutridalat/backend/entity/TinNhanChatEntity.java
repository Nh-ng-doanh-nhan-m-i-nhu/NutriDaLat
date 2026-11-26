package vn.nutridalat.backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "tin_nhan_chat")
public class TinNhanChatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phien_chat_id", nullable = false, length = 64)
    private String phienChatId;

    @Column(name = "ten_nguoi_gui", nullable = false, length = 100)
    private String tenNguoiGui;

    @Column(name = "vai_tro_nguoi_gui", nullable = false, length = 32)
    private String vaiTroNguoiGui; // 'KHACH_HANG', 'TU_VAN_VIEN', 'TRO_LY_AI'

    @Column(name = "noi_dung", nullable = false, length = 2000)
    private String noiDung;

    @Column(name = "da_doc", nullable = false)
    private Boolean daDoc = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public TinNhanChatEntity() {}

    public TinNhanChatEntity(String phienChatId, String tenNguoiGui, String vaiTroNguoiGui, String noiDung) {
        this.phienChatId = phienChatId;
        this.tenNguoiGui = tenNguoiGui;
        this.vaiTroNguoiGui = vaiTroNguoiGui;
        this.noiDung = noiDung;
        this.daDoc = false;
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPhienChatId() { return phienChatId; }
    public void setPhienChatId(String phienChatId) { this.phienChatId = phienChatId; }

    public String getTenNguoiGui() { return tenNguoiGui; }
    public void setTenNguoiGui(String tenNguoiGui) { this.tenNguoiGui = tenNguoiGui; }

    public String getVaiTroNguoiGui() { return vaiTroNguoiGui; }
    public void setVaiTroNguoiGui(String vaiTroNguoiGui) { this.vaiTroNguoiGui = vaiTroNguoiGui; }

    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }

    public Boolean getDaDoc() { return daDoc; }
    public void setDaDoc(Boolean daDoc) { this.daDoc = daDoc; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
