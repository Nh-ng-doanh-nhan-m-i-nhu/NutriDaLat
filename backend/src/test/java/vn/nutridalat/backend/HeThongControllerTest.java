package vn.nutridalat.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import vn.nutridalat.backend.config.CauHinhBaoMat;
import vn.nutridalat.backend.controller.HeThongController;

@WebMvcTest(controllers = HeThongController.class)
@Import(CauHinhBaoMat.class)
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
