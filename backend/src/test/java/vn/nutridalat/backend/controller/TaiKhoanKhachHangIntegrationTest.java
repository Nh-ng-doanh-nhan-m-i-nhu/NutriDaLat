package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;
import vn.nutridalat.backend.repository.DonHangRepository;
import vn.nutridalat.backend.repository.TaiKhoanKhachHangRepository;
import vn.nutridalat.backend.service.DonHangCuaToiService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "nutridalat.khach-hang.test-channel.enabled=true")
@Transactional
class TaiKhoanKhachHangIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private TaiKhoanKhachHangRepository taiKhoanRepository;
    @Autowired private DonHangRepository donHangRepository;
    @Autowired private DonHangCuaToiService donHangCuaToiService;

    @Test
    @WithMockUser(authorities = {"ROLE_ADMIN", "TAI_KHOAN_QUAN_LY"})
    void quanTriTimLocKhachHangVaKhongLoThongTinBiMat() throws Exception {
        TaiKhoanKhachHangEntity khach = taoTaiKhoan("loc-duoc-" + UUID.randomUUID());
        khach.setHoTen("Khách hàng quản trị");
        khach.setSoDienThoai("0912345678");
        khach.setEmailDaXacMinhAt(java.time.OffsetDateTime.now());
        taiKhoanRepository.saveAndFlush(khach);

        JsonNode data = duLieu(mockMvc.perform(get("/api/v1/quan-tri/khach-hang")
                        .param("tuKhoa", "quản trị")
                        .param("trangThai", "ACTIVE")
                        .param("xacMinh", "VERIFIED"))
                .andExpect(status().isOk()).andReturn());
        JsonNode customer = data.path("noiDung").get(0);
        assertEquals("Khách hàng quản trị", customer.path("hoTen").asText());
        assertEquals(true, customer.path("daXacMinh").asBoolean());
        org.junit.jupiter.api.Assertions.assertFalse(customer.has("matKhauHash"));
        org.junit.jupiter.api.Assertions.assertFalse(customer.has("maXacMinh"));
        org.junit.jupiter.api.Assertions.assertFalse(customer.has("matKhau"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_ADMIN", "TAI_KHOAN_QUAN_LY"})
    void quanTriKhoaMoKhachHangVaTangPhienBanTaiKhoan() throws Exception {
        TaiKhoanKhachHangEntity khach = taoTaiKhoan("khoa-duoc-" + UUID.randomUUID());
        var updatedAtCu = khach.getUpdatedAt();
        JsonNode data = duLieu(mockMvc.perform(put("/api/v1/quan-tri/khach-hang/{id}/trang-thai", khach.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dangHoatDong\":false}"))
                .andExpect(status().isOk()).andReturn());
        assertEquals(false, data.path("dangHoatDong").asBoolean());
        assertEquals(true, taiKhoanRepository.findById(khach.getId()).orElseThrow().getUpdatedAt().isAfter(updatedAtCu));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void quanTriTaiKhoanThieuQuyenKhongDuocQuanLyKhachHang() throws Exception {
        mockMvc.perform(get("/api/v1/quan-tri/khach-hang"))
                .andExpect(status().isForbidden());
    }

    @Test
    void dangKyXacMinhDangNhapVaChanQuyenNoiBo() throws Exception {
        String email = "khach-" + UUID.randomUUID() + "@example.test";
        String matKhau = "MatKhauThuNghiem123";
        JsonNode dangKy = duLieu(mockMvc.perform(post("/api/v1/khach-hang/dang-ky")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","soDienThoai":"0901234567","matKhau":"%s","hoTen":"Khách kiểm thử"}
                        """.formatted(email, matKhau)))
                .andExpect(status().isCreated()).andReturn());

        assertNotNull(dangKy.path("maThuNghiem").asText(null));
        mockMvc.perform(post("/api/v1/khach-hang/xac-minh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "dinhDanh", email, "kenh", "EMAIL", "maXacMinh", dangKy.path("maThuNghiem").asText()))))
                .andExpect(status().isOk());

        JsonNode dangNhap = duLieu(mockMvc.perform(post("/api/v1/khach-hang/dang-nhap")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(java.util.Map.of("dinhDanh", email, "matKhau", matKhau))))
                .andExpect(status().isOk()).andReturn());
        String token = dangNhap.path("token").asText();
        assertNotNull(token);
        String authorization = "Bearer " + token;

        mockMvc.perform(get("/api/v1/khach-hang/ho-so").header("Authorization", authorization))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/khach-hang/don-hang").header("Authorization", authorization))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/quan-tri/don-hang").header("Authorization", authorization))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/quan-tri/khach-hang").header("Authorization", authorization))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/xac-thuc/thong-tin-ca-nhan").header("Authorization", authorization))
                .andExpect(status().isForbidden());

        JsonNode maKhoiPhuc = duLieu(mockMvc.perform(post("/api/v1/khach-hang/khoi-phuc/yeu-cau")
                .param("dinhDanh", email)).andExpect(status().isOk()).andReturn());
        String matKhauMoi = "MatKhauMoiThuNghiem456";
        mockMvc.perform(post("/api/v1/khach-hang/khoi-phuc/dat-lai")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "dinhDanh", email,
                                "maXacMinh", maKhoiPhuc.path("maThuNghiem").asText(),
                                "matKhauMoi", matKhauMoi))))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/khach-hang/ho-so").header("Authorization", authorization))
                .andExpect(status().isUnauthorized());

        JsonNode dangNhapLai = duLieu(mockMvc.perform(post("/api/v1/khach-hang/dang-nhap")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(java.util.Map.of("dinhDanh", email, "matKhau", matKhauMoi))))
                .andExpect(status().isOk()).andReturn());
        String tokenMoi = "Bearer " + dangNhapLai.path("token").asText();
        mockMvc.perform(post("/api/v1/khach-hang/dang-xuat").header("Authorization", tokenMoi))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/khach-hang/ho-so").header("Authorization", tokenMoi))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void moiTaiKhoanChiDocDuocDonGanVoiChinhNo() {
        TaiKhoanKhachHangEntity chuDon = taoTaiKhoan("chu-" + UUID.randomUUID());
        TaiKhoanKhachHangEntity nguoiKhac = taoTaiKhoan("khac-" + UUID.randomUUID());
        DonHangEntity don = new DonHangEntity();
        don.setTaiKhoanKhachHang(chuDon);
        don.setMaDonHang("NDL-" + UUID.randomUUID().toString().substring(0, 12));
        don.setKhoaIdempotency(UUID.randomUUID().toString());
        don.setHashYeuCau("test-hash");
        don.setTrangThai("CHO_XAC_NHAN");
        don.setHoTenNguoiNhan("Khách thử");
        don.setSoDienThoai("0901234567");
        don.setTinhThanhId(1L);
        don.setPhuongXaId(1L);
        don.setTenTinhSnapshot("Tỉnh thử");
        don.setTenPhuongXaSnapshot("Xã thử");
        don.setDiaChiChiTiet("Địa chỉ thử");
        don.setBangPhiVanChuyenId(1L);
        don.setLoaiQuyTacPhi("FALLBACK_ZONE");
        don.setNguonKhoangCach("FALLBACK");
        don.setPhuongThucTinhPhi("FALLBACK_ZONE");
        don.setKhuVucVanChuyenSnapshot("TEST");
        don.setTienHang(java.math.BigDecimal.valueOf(10000));
        don.setTienGiamGia(java.math.BigDecimal.ZERO);
        don.setPhiVanChuyen(java.math.BigDecimal.ZERO);
        don.setTongCod(java.math.BigDecimal.valueOf(10000));
        don.setPhuongThucThanhToan("COD");
        don.setSoNgayGiaoMin((short) 1);
        don.setSoNgayGiaoMax((short) 2);
        DonHangEntity saved = donHangRepository.saveAndFlush(don);

        assertEquals(1, donHangCuaToiService.danhSach(chuDon.getId(), PageRequest.of(0, 10)).getTotalElements());
        assertEquals(0, donHangCuaToiService.danhSach(nguoiKhac.getId(), PageRequest.of(0, 10)).getTotalElements());
        assertThrows(AccessDeniedException.class,
                () -> donHangCuaToiService.chiTiet(nguoiKhac.getId(), saved.getId()));
        assertEquals(saved.getMaDonHang(), donHangCuaToiService.chiTiet(chuDon.getId(), saved.getId()).maDonHang());
    }

    private TaiKhoanKhachHangEntity taoTaiKhoan(String email) {
        TaiKhoanKhachHangEntity tk = new TaiKhoanKhachHangEntity();
        tk.setEmail(email + "@example.test");
        tk.setMatKhauHash("test-hash");
        tk.setHoTen("Tài khoản thử");
        return taiKhoanRepository.saveAndFlush(tk);
    }

    private JsonNode duLieu(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("duLieu");
    }
}
