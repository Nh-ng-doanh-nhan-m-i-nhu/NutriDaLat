package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.mockito.ArgumentCaptor;
import vn.nutridalat.backend.service.GuiMaEmailKhachHang;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TaiKhoanKhachHangIntegrationTest {
    @MockitoBean private GuiMaEmailKhachHang guiMaEmail;
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private TaiKhoanKhachHangRepository taiKhoanRepository;
    @Autowired private DonHangRepository donHangRepository;
    @Autowired private DonHangCuaToiService donHangCuaToiService;

    @Test
    void dangKyXacMinhDangNhapVaChanQuyenNoiBo() throws Exception {
        when(guiMaEmail.khaDung()).thenReturn(true);
        String email = "khach-" + UUID.randomUUID() + "@example.test";
        String matKhau = "MatKhauThuNghiem123";
        JsonNode dangKy = duLieu(mockMvc.perform(post("/api/v1/khach-hang/dang-ky")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","soDienThoai":"0901234567","matKhau":"%s","hoTen":"Khách kiểm thử"}
                        """.formatted(email, matKhau)))
                .andExpect(status().isCreated()).andReturn());

        String maDangKy = maDaGui(email, "XAC_MINH_EMAIL", dangKy);
        mockMvc.perform(post("/api/v1/khach-hang/xac-minh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "dinhDanh", email, "kenh", "EMAIL", "maXacMinh", maDangKy))))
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
        mockMvc.perform(get("/api/v1/xac-thuc/thong-tin-ca-nhan").header("Authorization", authorization))
                .andExpect(status().isForbidden());

        JsonNode maKhoiPhuc = duLieu(mockMvc.perform(post("/api/v1/khach-hang/khoi-phuc/yeu-cau")
                .param("dinhDanh", email)).andExpect(status().isOk()).andReturn());
        String maLayLai = maDaGui(email, "KHOI_PHUC_MAT_KHAU", maKhoiPhuc);
        String matKhauMoi = "MatKhauMoiThuNghiem456";
        mockMvc.perform(post("/api/v1/khach-hang/khoi-phuc/dat-lai")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "dinhDanh", email,
                                "maXacMinh", maLayLai,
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
    void khongGuiMaGiaKhiChuaCoKenhEmail() throws Exception {
        String email = "chua-cau-hinh-" + UUID.randomUUID() + "@example.test";
        mockMvc.perform(post("/api/v1/khach-hang/dang-ky")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(java.util.Map.of("email", email,
                                "matKhau", "MatKhauThuNghiem123", "hoTen", "Khach kiem thu"))))
                .andExpect(status().isServiceUnavailable());
        mockMvc.perform(post("/api/v1/khach-hang/khoi-phuc/yeu-cau")
                        .param("dinhDanh", email))
                .andExpect(status().isServiceUnavailable());
        assertFalse(taiKhoanRepository.existsByEmailIgnoreCase(email));
        verify(guiMaEmail, never()).gui(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void loiNhaCungCapKhongTietLoTaiKhoan() throws Exception {
        var taiKhoan = taoTaiKhoan("verify-" + UUID.randomUUID());
        taiKhoan.setEmailDaXacMinhAt(java.time.OffsetDateTime.now());
        taiKhoanRepository.saveAndFlush(taiKhoan);
        when(guiMaEmail.khaDung()).thenReturn(true);
        doThrow(new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE))
                .when(guiMaEmail).gui(anyString(), anyString(), eq("KHOI_PHUC_MAT_KHAU"), anyString());
        var khongTonTai = duLieu(mockMvc.perform(post("/api/v1/khach-hang/khoi-phuc/yeu-cau")
                        .param("dinhDanh", UUID.randomUUID() + "@example.test"))
                .andExpect(status().isOk()).andReturn());
        var loiGui = duLieu(mockMvc.perform(post("/api/v1/khach-hang/khoi-phuc/yeu-cau")
                        .param("dinhDanh", taiKhoan.getEmail()))
                .andExpect(status().isOk()).andReturn());
        assertEquals(khongTonTai, loiGui);
        assertFalse(loiGui.has("maThuNghiem"));
    }

    private String maDaGui(String email, String mucDich, JsonNode phanHoi) {
        var ma = ArgumentCaptor.forClass(String.class);
        verify(guiMaEmail).gui(eq(email), ma.capture(), eq(mucDich), anyString());
        assertFalse(phanHoi.has("maThuNghiem"));
        assertFalse(phanHoi.toString().contains(ma.getValue()));
        return ma.getValue();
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
