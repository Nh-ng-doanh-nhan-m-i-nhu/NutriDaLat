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
import vn.nutridalat.backend.dto.auth.DoiMatKhauRequest;
import vn.nutridalat.backend.entity.QuyenEntity;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.entity.VaiTroEntity;
import vn.nutridalat.backend.repository.QuyenRepository;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;
import vn.nutridalat.backend.repository.VaiTroRepository;

import java.util.HashSet;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class XacThucControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaiKhoanNoiBoRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private QuyenRepository quyenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setupData() {
        QuyenEntity qTaoDanhMuc = quyenRepository.findByMa("DANH_MUC_TAO").orElseGet(QuyenEntity::new);
        qTaoDanhMuc.setMa("DANH_MUC_TAO");
        qTaoDanhMuc.setTen("Tạo danh mục");
        quyenRepository.save(qTaoDanhMuc);

        QuyenEntity qXemTonKho = quyenRepository.findByMa("TON_KHO_XEM").orElseGet(QuyenEntity::new);
        qXemTonKho.setMa("TON_KHO_XEM");
        qXemTonKho.setTen("Xem tồn kho");
        quyenRepository.save(qXemTonKho);

        QuyenEntity qQuanLyTaiKhoan = quyenRepository.findByMa("TAI_KHOAN_QUAN_LY").orElseGet(QuyenEntity::new);
        qQuanLyTaiKhoan.setMa("TAI_KHOAN_QUAN_LY");
        qQuanLyTaiKhoan.setTen("Quản lý tài khoản");
        quyenRepository.save(qQuanLyTaiKhoan);

        VaiTroEntity vtAdmin = vaiTroRepository.findByMa("ADMIN").orElseGet(VaiTroEntity::new);
        vtAdmin.setMa("ADMIN");
        vtAdmin.setTen("Quản trị viên");
        vtAdmin.setQuyens(new HashSet<>(Set.of(qTaoDanhMuc, qXemTonKho, qQuanLyTaiKhoan)));
        vaiTroRepository.save(vtAdmin);

        VaiTroEntity vtNhanVien = vaiTroRepository.findByMa("NHAN_VIEN_KHO").orElseGet(VaiTroEntity::new);
        vtNhanVien.setMa("NHAN_VIEN_KHO");
        vtNhanVien.setTen("Nhân viên kho");
        vtNhanVien.setQuyens(new HashSet<>(Set.of(qXemTonKho))); // Không có DANH_MUC_TAO
        vaiTroRepository.save(vtNhanVien);

        TaiKhoanNoiBoEntity tkAdmin = new TaiKhoanNoiBoEntity();
        tkAdmin.setTenDangNhap("admin_test");
        tkAdmin.setMatKhauHash(passwordEncoder.encode("Admin@123"));
        tkAdmin.setHoTen("Admin Test");
        tkAdmin.setEmail("admin_test@nutridalat.vn");
        tkAdmin.setDangHoatDong(true);
        tkAdmin.setVaiTros(new HashSet<>(Set.of(vtAdmin)));
        taiKhoanRepository.save(tkAdmin);

        TaiKhoanNoiBoEntity tkStaff = new TaiKhoanNoiBoEntity();
        tkStaff.setTenDangNhap("staff_test");
        tkStaff.setMatKhauHash(passwordEncoder.encode("NhanVien@123"));
        tkStaff.setHoTen("Staff Test");
        tkStaff.setEmail("staff_test@nutridalat.vn");
        tkStaff.setDangHoatDong(true);
        tkStaff.setVaiTros(new HashSet<>(Set.of(vtNhanVien)));
        taiKhoanRepository.save(tkStaff);
    }

    @Test
    void tcAuth001_khachChuaDangNhapGoiApiQuanTriPhaiTraVe401() throws Exception {
        mockMvc.perform(get("/api/v1/quan-tri/ton-kho"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void dangNhapHopLeTraVe200VaTokenJwt() throws Exception {
        DangNhapRequest req = new DangNhapRequest("admin_test", "Admin@123");

        mockMvc.perform(post("/api/v1/xac-thuc/dang-nhap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.token").isNotEmpty())
                .andExpect(jsonPath("$.duLieu.tenDangNhap").value("admin_test"))
                .andExpect(jsonPath("$.duLieu.vaiTros[0]").value("ADMIN"));
    }

    @Test
    void dangNhapSaiMatKhauPhaiTraVe401() throws Exception {
        DangNhapRequest req = new DangNhapRequest("admin_test", "SaiMatKhau123");

        mockMvc.perform(post("/api/v1/xac-thuc/dang-nhap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void layThongTinCaNhanVoiTokenHopLe() throws Exception {
        String token = layJwtToken("admin_test", "Admin@123");

        mockMvc.perform(get("/api/v1/xac-thuc/thong-tin-ca-nhan")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.tenDangNhap").value("admin_test"))
                .andExpect(jsonPath("$.duLieu.hoTen").value("Admin Test"));
    }

    @Test
    void nhanVienChiCapNhatHoSoCuaMinhVaKhongTheTuGanVaiTro() throws Exception {
        String token = layJwtToken("staff_test", "NhanVien@123");

        mockMvc.perform(put("/api/v1/xac-thuc/thong-tin-ca-nhan")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hoTen":"Nhân viên mới","email":"STAFF_TEST@NUTRIDALAT.VN",
                                 "soDienThoai":" 0901234567 ","vaiTroIds":[1],"id":1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.tenDangNhap").value("staff_test"))
                .andExpect(jsonPath("$.duLieu.hoTen").value("Nhân viên mới"))
                .andExpect(jsonPath("$.duLieu.email").value("staff_test@nutridalat.vn"))
                .andExpect(jsonPath("$.duLieu.soDienThoai").value("0901234567"))
                .andExpect(jsonPath("$.duLieu.vaiTros[0]").value("NHAN_VIEN_KHO"));

        mockMvc.perform(get("/api/v1/xac-thuc/thong-tin-ca-nhan")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.hoTen").value("Nhân viên mới"));

        TaiKhoanNoiBoEntity admin = taiKhoanRepository.findByTenDangNhap("admin_test").orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("Admin Test", admin.getHoTen());
        org.junit.jupiter.api.Assertions.assertTrue(admin.getVaiTros().stream().anyMatch(v -> "ADMIN".equals(v.getMa())));
    }

    @Test
    void capNhatHoSoTuChoiEmailCuaTaiKhoanKhacKhongDoiDuLieu() throws Exception {
        String token = layJwtToken("staff_test", "NhanVien@123");

        mockMvc.perform(put("/api/v1/xac-thuc/thong-tin-ca-nhan")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hoTen":"Không được lưu","email":"ADMIN_TEST@NUTRIDALAT.VN","soDienThoai":"0901111222"}
                                """))
                .andExpect(status().isBadRequest());

        TaiKhoanNoiBoEntity staff = taiKhoanRepository.findByTenDangNhap("staff_test").orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("Staff Test", staff.getHoTen());
        org.junit.jupiter.api.Assertions.assertEquals("staff_test@nutridalat.vn", staff.getEmail());
    }

    @Test
    void doiMatKhauSaiMatKhauHienTaiBiTuChoi() throws Exception {
        String token = layJwtToken("staff_test", "NhanVien@123");
        mockMvc.perform(put("/api/v1/xac-thuc/doi-mat-khau")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DoiMatKhauRequest("SaiMatKhau@123", "KhacMoi@123"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void doiMatKhauLanDauCapNhatTokenVaThuHoiPhienCu() throws Exception {
        TaiKhoanNoiBoEntity staff = taiKhoanRepository.findByTenDangNhap("staff_test").orElseThrow();
        staff.setDoiMatKhauLanDau(true);
        taiKhoanRepository.save(staff);
        String tokenCu = layJwtToken("staff_test", "NhanVien@123");

        MvcResult ketQua = mockMvc.perform(put("/api/v1/xac-thuc/doi-mat-khau")
                        .header("Authorization", "Bearer " + tokenCu)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DoiMatKhauRequest("NhanVien@123", "NhanVienMoi@456"))))
                .andExpect(status().isOk())
                .andReturn();
        String tokenMoi = objectMapper.readTree(ketQua.getResponse().getContentAsString())
                .path("duLieu").path("token").asText();

        mockMvc.perform(get("/api/v1/xac-thuc/thong-tin-ca-nhan")
                        .header("Authorization", "Bearer " + tokenCu))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/xac-thuc/thong-tin-ca-nhan")
                        .header("Authorization", "Bearer " + tokenMoi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.doiMatKhauLanDau").value(false));
    }

    @Test
    void tcAuth002_nhanVienThieuQuyenGoiApiQuanTriPhaiTraVe403() throws Exception {
        // Staff chỉ có TON_KHO_XEM, không có DANH_MUC_TAO
        String staffToken = layJwtToken("staff_test", "NhanVien@123");

        QuanTriSanPhamController.TaoDanhMucRequest req =
                new QuanTriSanPhamController.TaoDanhMucRequest("Danh mục mới", "danh-muc-moi", "Mô tả", 1);

        mockMvc.perform(post("/api/v1/quan-tri/danh-muc")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    void nhanVienKhongDuocTruyCapApiQuanLyTaiKhoan() throws Exception {
        String staffToken = layJwtToken("staff_test", "NhanVien@123");

        mockMvc.perform(get("/api/v1/quan-tri/tai-khoan")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void khongChoTaoTaiKhoanVoiEmailDaTonTaiKhongPhanBietHoaThuong() throws Exception {
        String adminToken = layJwtToken("admin_test", "Admin@123");
        Long vaiTroId = vaiTroRepository.findByMa("NHAN_VIEN_KHO").orElseThrow().getId();
        var request = new vn.nutridalat.backend.dto.taikhoan.TaoTaiKhoanRequest(
                "staff_duplicate", "MatKhau@123", "Nhân viên trùng email",
                "STAFF_TEST@NUTRIDALAT.VN", null, java.util.List.of(vaiTroId));

        mockMvc.perform(post("/api/v1/quan-tri/tai-khoan")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @org.springframework.security.test.context.support.WithMockUser(
            authorities = {"ROLE_ADMIN", "TAI_KHOAN_QUAN_LY", "PHAN_QUYEN_QUAN_LY"})
    void tuChoiIdVaiTroVaQuyenKhongHopLe() throws Exception {
        mockMvc.perform(put("/api/v1/quan-tri/tai-khoan/{id}/vai-tro", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vaiTroIds":[0]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("DU_LIEU_KHONG_HOP_LE"));

        mockMvc.perform(put("/api/v1/quan-tri/vai-tro/{id}/quyen", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quyenIds":[null]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("DU_LIEU_KHONG_HOP_LE"));
    }

    @Test
    void khongChoKhoaAdminHoatDongCuoiCung() throws Exception {
        TaiKhoanNoiBoEntity adminCuoi = taiKhoanRepository.findByTenDangNhap("admin_test").orElseThrow();
        taiKhoanRepository.findAll().stream()
                .filter(tk -> !tk.getId().equals(adminCuoi.getId()))
                .filter(tk -> tk.getVaiTros().stream().anyMatch(vt -> "ADMIN".equalsIgnoreCase(vt.getMa())))
                .forEach(tk -> tk.setDangHoatDong(false));

        String adminToken = layJwtToken("admin_test", "Admin@123");
        var request = new vn.nutridalat.backend.dto.taikhoan.CapNhatTrangThaiRequest(false);

        mockMvc.perform(put("/api/v1/quan-tri/tai-khoan/{id}/trang-thai", adminCuoi.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminCoQuyenGoiApiQuanTriThanhCong200() throws Exception {
        String adminToken = layJwtToken("admin_test", "Admin@123");

        QuanTriSanPhamController.TaoDanhMucRequest req =
                new QuanTriSanPhamController.TaoDanhMucRequest("Trà Đặc Sản", "tra-dac-san-test", "Mô tả", 1);

        mockMvc.perform(post("/api/v1/quan-tri/danh-muc")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.slug").value("tra-dac-san-test"));
    }

    @Test
    void doiMatKhauThanhCongVaDangNhapLaiVoiMatKhauMoi() throws Exception {
        String token = layJwtToken("staff_test", "NhanVien@123");

        DoiMatKhauRequest reqDoi = new DoiMatKhauRequest("NhanVien@123", "NhanVienMoi@456");

        mockMvc.perform(put("/api/v1/xac-thuc/doi-mat-khau")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqDoi)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true));

        // Đổi mật khẩu phải thu hồi token đang dùng trước đó.
        mockMvc.perform(get("/api/v1/xac-thuc/thong-tin-ca-nhan")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());

        // Đăng nhập lại bằng mật khẩu mới
        DangNhapRequest reqMoi = new DangNhapRequest("staff_test", "NhanVienMoi@456");
        mockMvc.perform(post("/api/v1/xac-thuc/dang-nhap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqMoi)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true));
    }

    private String layJwtToken(String username, String password) throws Exception {
        DangNhapRequest req = new DangNhapRequest(username, password);
        MvcResult result = mockMvc.perform(post("/api/v1/xac-thuc/dang-nhap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        return objectMapper.readTree(responseBody).path("duLieu").path("token").asText();
    }
}
