package vn.nutridalat.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.entity.AnhSanPhamEntity;
import vn.nutridalat.backend.entity.BienTheSanPhamEntity;
import vn.nutridalat.backend.entity.DanhMucEntity;
import vn.nutridalat.backend.entity.SanPhamEntity;
import vn.nutridalat.backend.repository.AnhSanPhamRepository;
import vn.nutridalat.backend.repository.BienTheSanPhamRepository;
import vn.nutridalat.backend.repository.DanhMucRepository;
import vn.nutridalat.backend.repository.SanPhamRepository;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SanPhamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private BienTheSanPhamRepository bienTheRepository;

    @Autowired
    private AnhSanPhamRepository anhRepository;

    private SanPhamEntity testSanPham;

    @BeforeEach
    void setupData() {
        DanhMucEntity dm = new DanhMucEntity();
        dm.setTen("Trà Đà Lạt");
        dm.setSlug("tra-da-lat-test");
        dm.setMoTa("Danh mục trà thử nghiệm");
        dm.setThuTu(1);
        dm.setDangHoatDong(true);
        DanhMucEntity savedDm = danhMucRepository.save(dm);

        SanPhamEntity sp = new SanPhamEntity();
        sp.setDanhMucId(savedDm.getId());
        sp.setTen("Trà Atiso Túi Lọc Thử Nghiệm");
        sp.setSlug("tra-atiso-test");
        sp.setMoTaNgan("Trà atiso thanh nhiệt");
        sp.setMoTa("Chi tiết trà atiso");
        sp.setTrangThai("CONG_KHAI");
        testSanPham = sanPhamRepository.save(sp);

        AnhSanPhamEntity anh = new AnhSanPhamEntity();
        anh.setSanPhamId(testSanPham.getId());
        anh.setObjectKey("/images/sp-tra-atiso-1.jpg");
        anh.setAltText("Ảnh trà atiso");
        anh.setThuTu(1);
        anh.setLaAnhDaiDien(true);
        anhRepository.save(anh);

        // Biến thể 1: Tồn kho = 25 (> 10) -> conHang = true (BR-011)
        BienTheSanPhamEntity bt1 = new BienTheSanPhamEntity();
        bt1.setSanPhamId(testSanPham.getId());
        bt1.setSku("TRA-ATISO-TEST-CON");
        bt1.setTenBienThe("Hộp 100 túi");
        bt1.setQuyCach("200g");
        bt1.setGiaBan(new BigDecimal("85000"));
        bt1.setSoLuongTon(25);
        bt1.setDangKinhDoanh(true);
        bienTheRepository.save(bt1);

        // Biến thể 2: Tồn kho = 5 (<= 10) -> conHang = false (BR-011)
        BienTheSanPhamEntity bt2 = new BienTheSanPhamEntity();
        bt2.setSanPhamId(testSanPham.getId());
        bt2.setSku("TRA-ATISO-TEST-HET");
        bt2.setTenBienThe("Hộp 200 túi");
        bt2.setQuyCach("400g");
        bt2.setGiaBan(new BigDecimal("160000"));
        bt2.setSoLuongTon(5);
        bt2.setDangKinhDoanh(true);
        bienTheRepository.save(bt2);
    }

    @Test
    void layDanhSachDanhMucCongKhaiTraVe200() throws Exception {
        mockMvc.perform(get("/api/v1/cong-khai/danh-muc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.duLieu[*].slug", hasItem("tra-da-lat-test")));
    }

    @Test
    void timKiemSanPhamCongKhaiTraVe200VaDungDuLieu() throws Exception {
        mockMvc.perform(get("/api/v1/cong-khai/san-pham")
                        .param("tuKhoa", "Atiso"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.duLieu.content[0].slug").value("tra-atiso-test"))
                .andExpect(jsonPath("$.duLieu.content[0].conHang").value(true));
    }

    @Test
    void timKiemKhongDauTimDuocSanPhamCoDau() throws Exception {
        mockMvc.perform(get("/api/v1/cong-khai/san-pham")
                        .param("tuKhoa", "tra atiso"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.content[*].slug", hasItem("tra-atiso-test")));
    }

    @Test
    void sanPhamThuocDanhMucAnKhongXuatHienTrongDanhSachVaChiTiet() throws Exception {
        DanhMucEntity dmAn = new DanhMucEntity();
        dmAn.setTen("Danh mục ẩn thử nghiệm");
        dmAn.setSlug("danh-muc-an-test");
        dmAn.setMoTa("Không công khai");
        dmAn.setThuTu(2);
        dmAn.setDangHoatDong(false);
        DanhMucEntity savedDm = danhMucRepository.save(dmAn);

        SanPhamEntity sanPhamAn = new SanPhamEntity();
        sanPhamAn.setDanhMucId(savedDm.getId());
        sanPhamAn.setTen("Sản phẩm thuộc danh mục ẩn");
        sanPhamAn.setSlug("san-pham-danh-muc-an-test");
        sanPhamAn.setTrangThai("CONG_KHAI");
        sanPhamRepository.save(sanPhamAn);

        mockMvc.perform(get("/api/v1/cong-khai/san-pham"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.content[*].slug", not(hasItem("san-pham-danh-muc-an-test"))));

        mockMvc.perform(get("/api/v1/cong-khai/san-pham/san-pham-danh-muc-an-test"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void phanTrangDanhMucCoThuTuOnDinh() throws Exception {
        mockMvc.perform(get("/api/v1/cong-khai/san-pham")
                        .param("danhMucId", testSanPham.getDanhMucId().toString())
                        .param("trang", "0")
                        .param("kichThuoc", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.content", hasSize(1)))
                .andExpect(jsonPath("$.duLieu.content[0].slug").value("tra-atiso-test"));

        mockMvc.perform(get("/api/v1/cong-khai/san-pham")
                        .param("danhMucId", testSanPham.getDanhMucId().toString())
                        .param("trang", "1")
                        .param("kichThuoc", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.content", hasSize(0)));
    }

    @Test
    void layChiTietSanPhamCongKhaiKiemTraQuyTacTonKhoVaBaoMat() throws Exception {
        // Kiểm tra chi tiết sản phẩm:
        // 1. Biến thể tồn > 10 có conHang = true
        // 2. Biến thể tồn <= 10 có conHang = false (BR-011)
        // 3. SEC-012: tuyệt đối không xuất hiện trường soLuongTon trong response
        mockMvc.perform(get("/api/v1/cong-khai/san-pham/tra-atiso-test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.slug").value("tra-atiso-test"))
                .andExpect(jsonPath("$.duLieu.bienThes", hasSize(2)))
                .andExpect(jsonPath("$.duLieu.bienThes[0].sku").value("TRA-ATISO-TEST-CON"))
                .andExpect(jsonPath("$.duLieu.bienThes[0].conHang").value(true))
                .andExpect(jsonPath("$.duLieu.bienThes[0].soLuongTon").doesNotExist()) // SEC-012
                .andExpect(jsonPath("$.duLieu.bienThes[1].sku").value("TRA-ATISO-TEST-HET"))
                .andExpect(jsonPath("$.duLieu.bienThes[1].conHang").value(false))
                .andExpect(jsonPath("$.duLieu.bienThes[1].soLuongTon").doesNotExist()); // SEC-012
    }

    @Test
    void layTrangChuCongKhaiTraVe200() throws Exception {
        mockMvc.perform(get("/api/v1/cong-khai/trang-chu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.danhMucs").isArray())
                .andExpect(jsonPath("$.duLieu.sanPhamNoiBat").isArray());
    }
}
