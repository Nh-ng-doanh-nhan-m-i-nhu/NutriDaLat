package vn.nutridalat.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HeThongControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void endpointSucKhoeCongKhaiTraVe200VaDuLieuChuan() throws Exception {
        mockMvc.perform(get("/api/v1/he-thong/suc-khoe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.dichVu").value("nutridalat-backend"))
                .andExpect(jsonPath("$.duLieu.trangThai").value("SAN_SANG"));
    }

    @Test
    void endpointQuanTriKhiChuaDangNhapPhaiTraVe401TheoSec001() throws Exception {
        mockMvc.perform(get("/api/v1/quan-tri/kiem-tra"))
                .andExpect(status().isUnauthorized());
    }
}
