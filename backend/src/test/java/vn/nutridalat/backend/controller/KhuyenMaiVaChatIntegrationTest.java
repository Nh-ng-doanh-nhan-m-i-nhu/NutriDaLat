package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.khuyenmai.LuuKhuyenMaiRequest;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.entity.VaiTroEntity;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class KhuyenMaiVaChatIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void congKhaiChiHienMaHieuLucVaGioiHanGiamTienHang() throws Exception {
        OffsetDateTime hienTai = OffsetDateTime.now();
        var hienLuc = new LuuKhuyenMaiRequest(null, "TEST-CO-DINH", "Mã thử", null, null,
                BigDecimal.valueOf(80_000), BigDecimal.valueOf(10_000), BigDecimal.valueOf(40_000),
                hienTai.minusDays(1), hienTai.plusDays(1), true);
        var quaHan = new LuuKhuyenMaiRequest(null, "TEST-QUA-HAN", "Mã cũ", null, BigDecimal.TEN,
                null, BigDecimal.ZERO, null, hienTai.minusDays(2), hienTai.minusDays(1), true);
        var haiLoai = new LuuKhuyenMaiRequest(null, "TEST-HAI-LOAI", "Hai kiểu giảm", null, BigDecimal.TEN,
                BigDecimal.TEN, BigDecimal.ZERO, null, hienTai.minusDays(1), hienTai.plusDays(1), true);

        mockMvc.perform(post("/api/v1/quan-tri/khuyen-mai").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(hienLuc))).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/quan-tri/khuyen-mai").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(quaHan))).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/quan-tri/khuyen-mai").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(haiLoai))).andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/cong-khai/khuyen-mai/hieu-luc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu[?(@.maKhuyenMai == 'TEST-CO-DINH')]", hasSize(1)))
                .andExpect(jsonPath("$.duLieu[?(@.maKhuyenMai == 'TEST-QUA-HAN')]", hasSize(0)));
        mockMvc.perform(get("/api/v1/cong-khai/khuyen-mai/kiem-tra")
                        .param("ma", "test-co-dinh").param("tongTienHang", "30000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.hopLe").value(true))
                .andExpect(jsonPath("$.duLieu.tienGiamThucTe").value(30_000));
        mockMvc.perform(get("/api/v1/cong-khai/khuyen-mai/kiem-tra")
                        .param("ma", "TEST-CO-DINH").param("tongTienHang", "5000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.hopLe").value(false));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void chiThanhVienCoTheDungMaRieng() throws Exception {
        OffsetDateTime now = OffsetDateTime.now();
        var req = new LuuKhuyenMaiRequest(null, "MA-THANH-VIEN", "Ưu đãi thử", null, BigDecimal.TEN,
                null, BigDecimal.ZERO, null, now.minusDays(1), now.plusDays(1), true, true);
        mockMvc.perform(post("/api/v1/quan-tri/khuyen-mai").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(req))).andExpect(status().isOk());
        var khach = new vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal(
                new vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity());
        var auth = new UsernamePasswordAuthenticationToken(khach, null, khach.getAuthorities());
        mockMvc.perform(get("/api/v1/cong-khai/khuyen-mai/hieu-luc"))
                .andExpect(jsonPath("$.duLieu[?(@.maKhuyenMai == 'MA-THANH-VIEN')]", hasSize(0)));
        mockMvc.perform(get("/api/v1/cong-khai/khuyen-mai/kiem-tra")
                        .param("ma", req.maKhuyenMai()).param("tongTienHang", "30000"))
                .andExpect(jsonPath("$.duLieu.hopLe").value(false));
        mockMvc.perform(get("/api/v1/cong-khai/khuyen-mai/kiem-tra").with(authentication(auth))
                        .param("ma", req.maKhuyenMai()).param("tongTienHang", "30000"))
                .andExpect(jsonPath("$.duLieu.tienGiamThucTe").value(3000));
    }

    @Test
    void kenhTrucTiepDungCookieVaQuyenNhanVien() throws Exception {
        mockMvc.perform(get("/api/v1/cong-khai/chat/truc-tiep"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/quan-tri/chat/truc-tiep"))
                .andExpect(status().isUnauthorized());

        var response = mockMvc.perform(post("/api/v1/cong-khai/chat/gui-tin-nhan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"noiDung\":\"Xin tư vấn một sản phẩm.\"}"))
                .andExpect(status().isOk()).andReturn();
        String cookie = response.getResponse().getHeader(HttpHeaders.SET_COOKIE).split(";", 2)[0].split("=", 2)[1];
        var stream = mockMvc.perform(get("/api/v1/cong-khai/chat/truc-tiep")
                        .cookie(new Cookie("nutridalat_chat", cookie)))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.request().asyncStarted())
                .andReturn();
        stream.getRequest().getAsyncContext().complete();
    }

    @Test
    void moiTrinhDuyetChiDocDuocPhienCuaMinhVaNhanVienTraLoiDungDanhTinh() throws Exception {
        var taoPhien = mockMvc.perform(post("/api/v1/cong-khai/chat/gui-tin-nhan").secure(true)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("phienChatId", "MA-UI-CU", "noiDung", "Hỏi về COD"))))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("SameSite=Strict")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Secure")))
                .andExpect(jsonPath("$.duLieu[1].noiDung", containsString("COD")))
                .andReturn();
        String khoa = taoPhien.getResponse().getHeader(HttpHeaders.SET_COOKIE).split(";", 2)[0].split("=", 2)[1];
        Cookie cookie = new Cookie("nutridalat_chat", khoa);
        String phienChatId = objectMapper.readTree(taoPhien.getResponse().getContentAsByteArray())
                .get("duLieu").get(0).get("phienChatId").asText();
        assertNotEquals(khoa, phienChatId);

        mockMvc.perform(get("/api/v1/cong-khai/chat/lich-su").param("phienChatId", phienChatId))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/cong-khai/chat/lich-su").param("phienChatId", "MA-UI-CU").cookie(cookie))
                .andExpect(status().isOk()).andExpect(jsonPath("$.duLieu", hasSize(2)));
        mockMvc.perform(get("/api/v1/quan-tri/chat/phien-chat")).andExpect(status().isUnauthorized());

        var role = new VaiTroEntity();
        role.setMa("NHAN_VIEN_BAN_HANG");
        var taiKhoan = new TaiKhoanNoiBoEntity();
        taiKhoan.setTenDangNhap("nhan_vien_chat_test");
        taiKhoan.setHoTen("Nhân viên kiểm thử");
        taiKhoan.setVaiTros(Set.of(role));
        var principal = new TaiKhoanPrincipal(taiKhoan);
        var auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        mockMvc.perform(get("/api/v1/cong-khai/chat/lich-su").param("phienChatId", phienChatId).with(authentication(auth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.duLieu", hasSize(2)));
        mockMvc.perform(post("/api/v1/quan-tri/chat/tra-loi").with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "phienChatId", phienChatId, "tenNhanVien", "Tên giả", "noiDung", "Shop đã nhận câu hỏi."))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.duLieu.tenNguoiGui").value("Nhân viên kiểm thử"));
        mockMvc.perform(get("/api/v1/cong-khai/chat/lich-su").cookie(cookie))
                .andExpect(status().isOk()).andExpect(jsonPath("$.duLieu", hasSize(3)))
                .andExpect(jsonPath("$.duLieu[2].vaiTroNguoiGui").value("TU_VAN_VIEN"));
    }
}
