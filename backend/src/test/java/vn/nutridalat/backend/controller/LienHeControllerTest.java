package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.auth.DangNhapRequest;
import vn.nutridalat.backend.dto.lienhe.CapNhatLienHeRequest;
import vn.nutridalat.backend.dto.lienhe.GuiLienHeRequest;
import vn.nutridalat.backend.entity.LienHeEntity;
import vn.nutridalat.backend.entity.NhatKyHoatDongEntity;
import vn.nutridalat.backend.entity.QuyenEntity;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.entity.VaiTroEntity;
import vn.nutridalat.backend.repository.LienHeRepository;
import vn.nutridalat.backend.repository.NhatKyHoatDongRepository;
import vn.nutridalat.backend.repository.QuyenRepository;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;
import vn.nutridalat.backend.repository.VaiTroRepository;
import vn.nutridalat.backend.service.GioiHanTanSuatService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LienHeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LienHeRepository lienHeRepository;

    @Autowired
    private TaiKhoanNoiBoRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private QuyenRepository quyenRepository;

    @Autowired
    private NhatKyHoatDongRepository nhatKyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private GioiHanTanSuatService gioiHanTanSuatService;

    private TaiKhoanNoiBoEntity tkAdmin;
    private TaiKhoanNoiBoEntity tkBanHangA;
    private TaiKhoanNoiBoEntity tkBanHangB;
    private TaiKhoanNoiBoEntity tkKho;

    private LienHeEntity lhChuaGan;
    private LienHeEntity lhCuaBanHangA;
    private LienHeEntity lhCuaBanHangB;

    @BeforeEach
    void thietLapDuLieuTest() {
        gioiHanTanSuatService.xoaBoDem();

        QuyenEntity qLienHeXem = taoQuyen("LIEN_HE_XEM", "Xem liên hệ");
        QuyenEntity qLienHeXuLy = taoQuyen("LIEN_HE_XU_LY", "Xử lý liên hệ");
        QuyenEntity qTonKhoXem = taoQuyen("TON_KHO_XEM", "Xem tồn kho");

        VaiTroEntity vtAdmin = taoVaiTro("ADMIN", "Quản trị viên", Set.of(qLienHeXem, qLienHeXuLy, qTonKhoXem));
        VaiTroEntity vtBanHang = taoVaiTro("NHAN_VIEN_BAN_HANG", "Nhân viên bán hàng", Set.of(qLienHeXem, qLienHeXuLy));
        VaiTroEntity vtKho = taoVaiTro("NHAN_VIEN_KHO", "Nhân viên kho", Set.of(qTonKhoXem));

        tkAdmin = taoTaiKhoan("admin_lh_test", "Admin@123", "Admin Test", vtAdmin);
        tkBanHangA = taoTaiKhoan("sales_a_test", "NhanVien@123", "Nhân Viên A", vtBanHang);
        tkBanHangB = taoTaiKhoan("sales_b_test", "NhanVien@123", "Nhân Viên B", vtBanHang);
        tkKho = taoTaiKhoan("kho_lh_test", "NhanVien@123", "Nhân Viên Kho", vtKho);

        lhChuaGan = taoLienHe("Khách Chưa Gán", "0911111111", "Tư vấn trà Atiso", "Cần tư vấn mua số lượng lớn", "CHO_XU_LY", null);
        lhCuaBanHangA = taoLienHe("Khách Của A", "khacha@example.com", "Khảo sát cước Cát Hải", "Báo cước về Cát Hải", "DANG_XU_LY", tkBanHangA.getId());
        lhCuaBanHangB = taoLienHe("Khách Của B", "0922222222", "Khiếu nại riêng tư", "Nội dung riêng của B", "DANG_XU_LY", tkBanHangB.getId());
    }

    @Test
    void guiLienHeHopLeTraVe201VaLuuDatabase() throws Exception {
        GuiLienHeRequest req = new GuiLienHeRequest(
                "Trần Thị Lan",
                "lan.tran@example.com hoặc 0912345678",
                "Hỗ trợ khảo sát cước Cát Hải",
                "Tôi muốn đặt 3 hộp hồng treo gió về đảo Cát Hải."
        );

        mockMvc.perform(post("/api/v1/cong-khai/lien-he")
                        .header("X-Forwarded-For", "198.51.100.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.id").isNumber())
                .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_XU_LY"))
                .andExpect(jsonPath("$.duLieu.thoiGianTiepNhan").isNotEmpty())
                .andExpect(jsonPath("$.duLieu.noiDung").doesNotExist());
    }

    @Test
    void guiLienHeThieuTruongHoacSaiDinhDangTraVe400() throws Exception {
        GuiLienHeRequest thieuTruong = new GuiLienHeRequest("", "", "", "");
        mockMvc.perform(post("/api/v1/cong-khai/lien-he")
                        .header("X-Forwarded-For", "198.51.100.11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(thieuTruong)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.thanhCong").value(false))
                .andExpect(jsonPath("$.maLoi").value("DU_LIEU_KHONG_HOP_LE"));

        GuiLienHeRequest saiThongTinLienHe = new GuiLienHeRequest(
                "Nguyễn Văn Test",
                "khong-phai-sdt-hay-email",
                "Chủ đề kiểm thử",
                "Nội dung kiểm thử hợp lệ"
        );
        mockMvc.perform(post("/api/v1/cong-khai/lien-he")
                        .header("X-Forwarded-For", "198.51.100.12")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saiThongTinLienHe)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.thanhCong").value(false))
                .andExpect(jsonPath("$.maLoi").value("THAM_SO_KHONG_HOP_LE"));

        mockMvc.perform(post("/api/v1/cong-khai/lien-he")
                        .header("X-Forwarded-For", "198.51.100.13")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{json-hong"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.thanhCong").value(false))
                .andExpect(jsonPath("$.maLoi").value("DU_LIEU_KHONG_HOP_LE"));
    }

    @Test
    void guiLienHeChuaDuLieuNguyHiemBiTuChoi400() throws Exception {
        long soLuongTruoc = lienHeRepository.count();

        GuiLienHeRequest chuaScript = new GuiLienHeRequest(
                "Khách XSS",
                "0987654321",
                "Thử nghiệm bảo mật",
                "Nội dung có mã độc <script>alert('xss')</script>"
        );

        mockMvc.perform(post("/api/v1/cong-khai/lien-he")
                        .header("X-Forwarded-For", "198.51.100.14")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(chuaScript)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.thanhCong").value(false))
                .andExpect(jsonPath("$.maLoi").value("THAM_SO_KHONG_HOP_LE"));

        assertEquals(soLuongTruoc, lienHeRepository.count());
    }

    @Test
    void guiLienHeHangLoatVuotNguongBiChan429() throws Exception {
        GuiLienHeRequest req = new GuiLienHeRequest(
                "Nguyễn Văn Spam",
                "0987654321",
                "Kiểm tra giới hạn tần suất",
                "Nội dung gửi liên tiếp"
        );
        String body = objectMapper.writeValueAsString(req);

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/cong-khai/lien-he")
                            .header("X-Forwarded-For", "203.0.113.99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/api/v1/cong-khai/lien-he")
                        .header("X-Forwarded-For", "203.0.113.99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.thanhCong").value(false))
                .andExpect(jsonPath("$.maLoi").value("GIOI_HAN_TAN_SUAT"));
    }

    @Test
    void truyCapLienHeKhiChuaDangNhapHoacThieuQuyenBiTuChoi() throws Exception {
        mockMvc.perform(get("/api/v1/quan-tri/lien-he"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhChuaGan.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"DANG_XU_LY\"}"))
                .andExpect(status().isUnauthorized());

        String tokenKho = layJwtToken("kho_lh_test", "NhanVien@123");

        mockMvc.perform(get("/api/v1/quan-tri/lien-he")
                        .header("Authorization", "Bearer " + tokenKho))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.maLoi").value("KHONG_CO_QUYEN"));

        mockMvc.perform(get("/api/v1/quan-tri/lien-he/" + lhChuaGan.getId())
                        .header("Authorization", "Bearer " + tokenKho))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhChuaGan.getId())
                        .header("Authorization", "Bearer " + tokenKho)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"DANG_XU_LY\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void nhanVienChiXemVaXuLyTrongPhamViCuaMinhKhongTruyCapDuocLienHeNguoiKhac() throws Exception {
        String tokenA = layJwtToken("sales_a_test", "NhanVien@123");

        // Danh sách của A chỉ thấy lhChuaGan và lhCuaBanHangA, không lộ lhCuaBanHangB
        mockMvc.perform(get("/api/v1/quan-tri/lien-he")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.content[*].id", hasItems(lhChuaGan.getId().intValue(), lhCuaBanHangA.getId().intValue())))
                .andExpect(jsonPath("$.duLieu.content[*].id", not(hasItem(lhCuaBanHangB.getId().intValue()))));

        // Truy cập trực tiếp liên hệ của B -> 403
        mockMvc.perform(get("/api/v1/quan-tri/lien-he/" + lhCuaBanHangB.getId())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.maLoi").value("KHONG_CO_QUYEN"));

        // Sửa liên hệ của B -> 403
        CapNhatLienHeRequest reqSuaCuaB = new CapNhatLienHeRequest("DA_XU_LY", "Cố sửa của B", null);
        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhCuaBanHangB.getId())
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqSuaCuaB)))
                .andExpect(status().isForbidden());

        // Nhân viên thường không được tự phân công liên hệ sang người khác -> 403
        CapNhatLienHeRequest reqGanChoB = new CapNhatLienHeRequest("DANG_XU_LY", "Chuyển cho B", tkBanHangB.getId());
        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhChuaGan.getId())
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqGanChoB)))
                .andExpect(status().isForbidden());

        // A tự tiếp nhận và xử lý hoàn tất lhChuaGan -> 200, tự gán assignedTo = A, có resolvedAt, ghi audit không lộ PII
        CapNhatLienHeRequest reqHoanTat = new CapNhatLienHeRequest("DA_XU_LY", "Đã gọi điện báo giá cho khách.", null);
        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhChuaGan.getId())
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqHoanTat)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.trangThai").value("DA_XU_LY"))
                .andExpect(jsonPath("$.duLieu.assignedTo").value(tkBanHangA.getId()))
                .andExpect(jsonPath("$.duLieu.resolvedAt").isNotEmpty());

        List<NhatKyHoatDongEntity> audits = nhatKyRepository.findAll();
        NhatKyHoatDongEntity logLienHe = audits.stream()
                .filter(nk -> "XU_LY_LIEN_HE".equals(nk.getLoaiSuKien()) && lhChuaGan.getId().toString().equals(nk.getDoiTuongId()))
                .findFirst()
                .orElse(null);
        assertNotNull(logLienHe);
        assertFalse(logLienHe.getMetadata().contains("0911111111"));
    }

    @Test
    void adminXemTatCaVaPhanCongChoNhanVienThanhCong() throws Exception {
        String tokenAdmin = layJwtToken("admin_lh_test", "Admin@123");

        mockMvc.perform(get("/api/v1/quan-tri/lien-he")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.content[*].id",
                        hasItems(lhChuaGan.getId().intValue(), lhCuaBanHangA.getId().intValue(), lhCuaBanHangB.getId().intValue())));

        CapNhatLienHeRequest reqPhanCong = new CapNhatLienHeRequest("DANG_XU_LY", "Giao cho nhân viên A xử lý", tkBanHangA.getId());
        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhChuaGan.getId())
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqPhanCong)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.assignedTo").value(tkBanHangA.getId()))
                .andExpect(jsonPath("$.duLieu.tenNhanVienXuLy").value("Nhân Viên A"));
    }

    @Test
    void khongChoPhepChuyenLuiTrangThaiHoacSuaSauKhiDaXuLy() throws Exception {
        String tokenAdmin = layJwtToken("admin_lh_test", "Admin@123");
        String tokenA = layJwtToken("sales_a_test", "NhanVien@123");

        // lhCuaBanHangA đang ở DANG_XU_LY -> không được lùi về CHO_XU_LY (cả nhân viên và admin)
        CapNhatLienHeRequest reqLuiChoXuLy = new CapNhatLienHeRequest("CHO_XU_LY", "Thử lùi trạng thái", null);
        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhCuaBanHangA.getId())
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqLuiChoXuLy)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("TRANG_THAI_KHONG_HOP_LE"));

        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhCuaBanHangA.getId())
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqLuiChoXuLy)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("TRANG_THAI_KHONG_HOP_LE"));

        // Cho phép cập nhật ghi chú khi giữ nguyên trạng thái DANG_XU_LY, sau đó tiến lên DA_XU_LY
        CapNhatLienHeRequest reqGiuNguyen = new CapNhatLienHeRequest("DANG_XU_LY", "Đã gọi lại lần 1", null);
        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhCuaBanHangA.getId())
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqGiuNguyen)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("DANG_XU_LY"));

        CapNhatLienHeRequest reqHoanTat = new CapNhatLienHeRequest("DA_XU_LY", "Khách đã chốt đơn", null);
        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhCuaBanHangA.getId())
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqHoanTat)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("DA_XU_LY"));

        // Sau khi DA_XU_LY -> khóa hoàn toàn (cả sửa ghi chú/phân công lẫn lùi trạng thái cho nhân viên và admin)
        CapNhatLienHeRequest reqSuaSauHoanTat = new CapNhatLienHeRequest("DA_XU_LY", "Cố sửa ghi chú sau hoàn tất", tkBanHangB.getId());
        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhCuaBanHangA.getId())
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqSuaSauHoanTat)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("TRANG_THAI_KHONG_HOP_LE"));

        CapNhatLienHeRequest reqMoLai = new CapNhatLienHeRequest("DANG_XU_LY", "Thử mở lại", null);
        mockMvc.perform(put("/api/v1/quan-tri/lien-he/" + lhCuaBanHangA.getId())
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqMoLai)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("TRANG_THAI_KHONG_HOP_LE"));
    }

    private QuyenEntity taoQuyen(String ma, String ten) {
        return quyenRepository.findByMa(ma).orElseGet(() -> {
            QuyenEntity q = new QuyenEntity();
            q.setMa(ma);
            q.setTen(ten);
            return quyenRepository.save(q);
        });
    }

    private VaiTroEntity taoVaiTro(String ma, String ten, Set<QuyenEntity> quyens) {
        VaiTroEntity vt = vaiTroRepository.findByMa(ma).orElseGet(() -> {
            VaiTroEntity moi = new VaiTroEntity();
            moi.setMa(ma);
            moi.setTen(ten);
            moi.setDangHoatDong(true);
            return moi;
        });
        if (vt.getQuyens() == null) {
            vt.setQuyens(new HashSet<>());
        }
        vt.getQuyens().addAll(quyens);
        return vaiTroRepository.save(vt);
    }

    private TaiKhoanNoiBoEntity taoTaiKhoan(String username, String password, String hoTen, VaiTroEntity vt) {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.findByTenDangNhap(username).orElseGet(() -> {
            TaiKhoanNoiBoEntity moi = new TaiKhoanNoiBoEntity();
            moi.setTenDangNhap(username);
            moi.setEmail(username + "@nutridalat.vn");
            return moi;
        });
        tk.setMatKhauHash(passwordEncoder.encode(password));
        tk.setHoTen(hoTen);
        tk.setDangHoatDong(true);
        if (tk.getVaiTros() == null) {
            tk.setVaiTros(new HashSet<>());
        }
        tk.getVaiTros().add(vt);
        return taiKhoanRepository.save(tk);
    }

    private LienHeEntity taoLienHe(String hoTen, String thongTin, String chuDe, String noiDung, String trangThai, Long assignedTo) {
        LienHeEntity lh = new LienHeEntity();
        lh.setHoTen(hoTen);
        lh.setThongTinLienHe(thongTin);
        lh.setChuDe(chuDe);
        lh.setNoiDung(noiDung);
        lh.setTrangThai(trangThai);
        lh.setAssignedTo(assignedTo);
        return lienHeRepository.save(lh);
    }

    private String layJwtToken(String username, String password) throws Exception {
        DangNhapRequest req = new DangNhapRequest(username, password);
        MvcResult result = mockMvc.perform(post("/api/v1/xac-thuc/dang-nhap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("duLieu").path("token").asText();
    }
}
