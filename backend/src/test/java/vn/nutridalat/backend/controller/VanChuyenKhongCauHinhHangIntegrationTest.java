package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.donhang.BaoGiaVanChuyenRequest;
import vn.nutridalat.backend.dto.donhang.TaoDonHangRequest;
import vn.nutridalat.backend.entity.BangPhiVanChuyenEntity;
import vn.nutridalat.backend.entity.BienTheSanPhamEntity;
import vn.nutridalat.backend.entity.CauHinhHangVanChuyenEntity;
import vn.nutridalat.backend.entity.DanhMucEntity;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.entity.KhuVucVanChuyenEntity;
import vn.nutridalat.backend.entity.PhuongXaEntity;
import vn.nutridalat.backend.entity.SanPhamEntity;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.entity.TinhThanhEntity;
import vn.nutridalat.backend.repository.BangPhiVanChuyenRepository;
import vn.nutridalat.backend.repository.BienTheSanPhamRepository;
import vn.nutridalat.backend.repository.CauHinhHangVanChuyenRepository;
import vn.nutridalat.backend.repository.DanhMucRepository;
import vn.nutridalat.backend.repository.DonHangRepository;
import vn.nutridalat.backend.repository.KhuVucVanChuyenRepository;
import vn.nutridalat.backend.repository.LanGiaoHangRepository;
import vn.nutridalat.backend.repository.PhuongXaRepository;
import vn.nutridalat.backend.repository.SanPhamRepository;
import vn.nutridalat.backend.repository.TaiKhoanKhachHangRepository;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;
import vn.nutridalat.backend.repository.TinhThanhRepository;
import vn.nutridalat.backend.security.JwtService;
import vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal;
import vn.nutridalat.backend.service.vanchuyen.GhnCongVanChuyen;
import vn.nutridalat.backend.service.vanchuyen.GhtkCongVanChuyen;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VanChuyenKhongCauHinhHangIntegrationTest {

    private static HttpServer bayHangNgoaiServer;
    private static int bayHangNgoaiPort;
    private static final AtomicInteger soRequestGuiRaHang = new AtomicInteger(0);

    @BeforeAll
    static void khoiDongMayChuBayHangNgoai() throws IOException {
        bayHangNgoaiServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        bayHangNgoaiServer.createContext("/", exchange -> {
            soRequestGuiRaHang.incrementAndGet();
            byte[] body = "{\"error\":\"Khong duoc phep goi hang van chuyen khi dang tat\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(500, body.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        });
        bayHangNgoaiServer.start();
        bayHangNgoaiPort = bayHangNgoaiServer.getAddress().getPort();
    }

    @AfterAll
    static void dungMayChuBayHangNgoai() {
        if (bayHangNgoaiServer != null) {
            bayHangNgoaiServer.stop(0);
        }
    }

    @DynamicPropertySource
    static void cauHinhKhongKhoaHangVanChuyen(DynamicPropertyRegistry registry) {
        registry.add("nutridalat.van-chuyen.ghn.enabled", () -> "false");
        registry.add("nutridalat.van-chuyen.ghn.token", () -> "");
        registry.add("nutridalat.van-chuyen.ghn.shop-id", () -> "");
        registry.add("nutridalat.van-chuyen.ghn.api-base-url",
                () -> "http://127.0.0.1:" + bayHangNgoaiPort + "/ghn");
        registry.add("nutridalat.van-chuyen.ghtk.enabled", () -> "false");
        registry.add("nutridalat.van-chuyen.ghtk.token", () -> "");
        registry.add("nutridalat.van-chuyen.ghtk.partner-code", () -> "");
        registry.add("nutridalat.van-chuyen.ghtk.api-base-url",
                () -> "http://127.0.0.1:" + bayHangNgoaiPort + "/ghtk");
        registry.add("nutridalat.geoapify.api-key", () -> "");
    }

    @PersistenceContext private EntityManager entityManager;

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JwtService jwtService;
    @Autowired private KhuVucVanChuyenRepository khuVucRepository;
    @Autowired private TinhThanhRepository tinhThanhRepository;
    @Autowired private PhuongXaRepository phuongXaRepository;
    @Autowired private BangPhiVanChuyenRepository bangPhiRepository;
    @Autowired private DanhMucRepository danhMucRepository;
    @Autowired private SanPhamRepository sanPhamRepository;
    @Autowired private BienTheSanPhamRepository bienTheRepository;
    @Autowired private CauHinhHangVanChuyenRepository cauHinhHangRepository;
    @Autowired private TaiKhoanKhachHangRepository taiKhoanKhachHangRepository;
    @Autowired private TaiKhoanNoiBoRepository taiKhoanNoiBoRepository;
    @Autowired private DonHangRepository donHangRepository;
    @Autowired private LanGiaoHangRepository lanGiaoHangRepository;

    @MockitoSpyBean private GhnCongVanChuyen ghnCongVanChuyen;
    @MockitoSpyBean private GhtkCongVanChuyen ghtkCongVanChuyen;

    private TinhThanhEntity testTinh;
    private PhuongXaEntity testPhuongXa;
    private BienTheSanPhamEntity testBienThe;

    @BeforeEach
    void chuanBiDuLieu() {
        soRequestGuiRaHang.set(0);

        KhuVucVanChuyenEntity kv = new KhuVucVanChuyenEntity();
        kv.setMaVung("VUNG_NOI_BO_" + UUID.randomUUID().toString().substring(0, 6));
        kv.setTenVung("Đà Lạt");
        kv = khuVucRepository.save(kv);

        testTinh = new TinhThanhEntity();
        testTinh.setMa("T_NB_" + UUID.randomUUID().toString().substring(0, 6));
        testTinh.setTen("Lâm Đồng");
        testTinh = tinhThanhRepository.save(testTinh);

        testPhuongXa = new PhuongXaEntity();
        testPhuongXa.setTinhThanhId(testTinh.getId());
        testPhuongXa.setKhuVucVanChuyenId(kv.getId());
        testPhuongXa.setMa("PX_NB_" + UUID.randomUUID().toString().substring(0, 6));
        testPhuongXa.setTen("Phường 1");
        testPhuongXa = phuongXaRepository.save(testPhuongXa);

        BangPhiVanChuyenEntity bangPhi = new BangPhiVanChuyenEntity();
        bangPhi.setLoaiQuyTac("FALLBACK_ZONE");
        bangPhi.setPhamVi("VUNG");
        bangPhi.setKhuVucVanChuyenId(kv.getId());
        bangPhi.setPhi(BigDecimal.valueOf(15000));
        bangPhi.setSoNgayMin((short) 1);
        bangPhi.setSoNgayMax((short) 2);
        bangPhi.setHieuLucTu(OffsetDateTime.now().minusDays(1));
        bangPhi.setDangApDung(true);
        bangPhiRepository.save(bangPhi);

        DanhMucEntity dm = new DanhMucEntity();
        dm.setTen("Đặc sản");
        dm.setSlug("dac-san-nb-" + UUID.randomUUID().toString().substring(0, 6));
        dm = danhMucRepository.save(dm);

        SanPhamEntity sp = new SanPhamEntity();
        sp.setDanhMucId(dm.getId());
        sp.setTen("Trà Atiso Đà Lạt");
        sp.setSlug("tra-atiso-nb-" + UUID.randomUUID().toString().substring(0, 6));
        sp.setTrangThai("CONG_KHAI");
        sp = sanPhamRepository.save(sp);

        testBienThe = new BienTheSanPhamEntity();
        testBienThe.setSanPhamId(sp.getId());
        testBienThe.setSku("SKU-NB-" + UUID.randomUUID().toString().substring(0, 8));
        testBienThe.setTenBienThe("Hộp 200g");
        testBienThe.setQuyCach("200g");
        testBienThe.setGiaBan(BigDecimal.valueOf(85000));
        testBienThe.setSoLuongTon(50);
        testBienThe.setDangKinhDoanh(true);
        testBienThe = bienTheRepository.save(testBienThe);

        luuCauHinhHang("NOI_BO", "Cửa hàng điều phối", true, true, false, "TIEU_CHUAN", "Theo biểu phí cửa hàng", 1);
        luuCauHinhHang("GHN", "Giao Hàng Nhanh (GHN)", false, false, true, "2", "Giao Hàng Nhanh (Chuẩn)", 2);
        luuCauHinhHang("GHTK", "Giao Hàng Tiết Kiệm (GHTK)", false, false, false, "road", "GHTK Đường bộ", 3);

        if (taiKhoanNoiBoRepository.findAll().isEmpty()) {
            TaiKhoanNoiBoEntity nv = new TaiKhoanNoiBoEntity();
            nv.setTenDangNhap("nv_kho_nb_test");
            nv.setMatKhauHash("hash-noi-bo");
            nv.setHoTen("Nhân viên kho kiểm thử");
            nv.setDangHoatDong(true);
            taiKhoanNoiBoRepository.save(nv);
        }

        entityManager.flush();
        entityManager.clear();
    }

    private void luuCauHinhHang(
            String maHang,
            String tenHang,
            boolean dangBat,
            boolean macDinh,
            boolean sandbox,
            String maDichVuMacDinh,
            String tenDichVuMacDinh,
            int thuTu
    ) {
        CauHinhHangVanChuyenEntity entity = cauHinhHangRepository.findByMaHang(maHang)
                .orElseGet(CauHinhHangVanChuyenEntity::new);
        entity.setMaHang(maHang);
        entity.setTenHang(tenHang);
        entity.setDangBat(dangBat);
        entity.setMacDinh(macDinh);
        entity.setCheDoSandbox(sandbox);
        entity.setHoTroCod(true);
        entity.setMaDichVuMacDinh(maDichVuMacDinh);
        entity.setTenDichVuMacDinh(tenDichVuMacDinh);
        entity.setThuTu(thuTu);
        cauHinhHangRepository.save(entity);
    }

    @Test
    @DisplayName("Khách vãng lai checkout dùng vận chuyển cửa hàng (NOI_BO) và không gửi request ra GHN/GHTK khi hãng bị tắt")
    void checkoutKhachVanDungNoiBoVaKhongGoiHangNgoaiKhiGhnGhtkTat() throws Exception {
        // Kể cả khi client gửi yêu cầu báo giá kèm mã GHN, hệ thống vẫn dùng luồng vận chuyển cửa hàng NOI_BO.
        BaoGiaVanChuyenRequest baoGiaReq = new BaoGiaVanChuyenRequest(
                testTinh.getId(),
                testPhuongXa.getId(),
                "12 Lê Đại Hành",
                "GHN",
                "2",
                "COD",
                List.of(new TaoDonHangRequest.DongHangDatDto(testBienThe.getId(), 2))
        );

        MvcResult baoGiaRes = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(baoGiaReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("NOI_BO"))
                .andExpect(jsonPath("$.duLieu.phuongThucTinhPhi").value("FALLBACK_ZONE"))
                .andExpect(jsonPath("$.duLieu.nguonKhoangCach").value("FALLBACK"))
                .andExpect(jsonPath("$.duLieu.phiVanChuyen").value(15000))
                .andExpect(jsonPath("$.duLieu.quoteToken").isNotEmpty())
                .andReturn();

        String quoteToken = objectMapper.readTree(baoGiaRes.getResponse().getContentAsByteArray())
                .path("duLieu").path("quoteToken").asText();
        assertFalse(quoteToken.isBlank());

        TaoDonHangRequest datHangReq = new TaoDonHangRequest(
                UUID.randomUUID().toString(),
                "Nguyễn Văn Khách",
                "0912345678",
                testTinh.getId(),
                testPhuongXa.getId(),
                "12 Lê Đại Hành",
                "Giao giờ hành chính",
                quoteToken,
                BigDecimal.valueOf(185000),
                List.of(new TaoDonHangRequest.DongHangDatDto(testBienThe.getId(), 2))
        );

        MvcResult datHangRes = mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(datHangReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.duLieu.phiVanChuyen").value(15000))
                .andExpect(jsonPath("$.duLieu.tongCod").value(185000))
                .andReturn();

        JsonNode datHangDuLieu = objectMapper.readTree(datHangRes.getResponse().getContentAsByteArray())
                .path("duLieu");
        String maDonHang = datHangDuLieu.path("maDonHang").asText();
        String billToken = datHangDuLieu.path("billToken").asText();

        DonHangEntity donHang = donHangRepository.findByMaDonHang(maDonHang).orElseThrow();
        assertEquals("NOI_BO", donHang.getMaHangVanChuyen());
        assertEquals("FALLBACK_ZONE", donHang.getPhuongThucTinhPhi());
        assertEquals("FALLBACK", donHang.getNguonKhoangCach());
        assertNull(donHang.getMaVanDonDoiTac());

        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + donHang.getId() + "/xac-nhan")
                        .with(nhanVienBanGiao()))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + donHang.getId() + "/ban-giao")
                        .with(nhanVienBanGiao()))
                .andExpect(status().isOk());

        DonHangEntity donSauBanGiao = donHangRepository.findById(donHang.getId()).orElseThrow();
        assertEquals("DANG_GIAO", donSauBanGiao.getTrangThai());
        assertEquals("NOI_BO", donSauBanGiao.getMaHangVanChuyen());
        assertEquals("DANG_GIAO", donSauBanGiao.getTrangThaiVanDonDoiTac());
        assertNull(donSauBanGiao.getMaVanDonDoiTac());

        var lanGiaos = lanGiaoHangRepository.findByDonHangIdOrderByLanThuAsc(donHang.getId());
        assertEquals(1, lanGiaos.size());
        assertEquals("NOI_BO", lanGiaos.get(0).getMaHangVanChuyen());
        assertNull(lanGiaos.get(0).getMaVanDonDoiTac());

        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu")
                        .param("token", billToken)
                        .param("maDonHang", maDonHang))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("NOI_BO"))
                .andExpect(jsonPath("$.duLieu.maVanDonDoiTac").value(nullValue()));

        xacNhanKhongCoRequestRaHangNgoai();
    }

    @Test
    @DisplayName("Thành viên vẫn báo giá và checkout bằng NOI_BO kể cả khi DB bật nhầm GHN/GHTK nhưng ENV tắt và thiếu khóa")
    void thanhVienVanDungNoiBoDuDbBatNhamGhnGhtkKhiKhongCoKhoaEnv() throws Exception {
        // Giả lập DB bị đánh dấu dang_bat=true dù ENV không bật hãng và không có token/key.
        luuCauHinhHang("GHN", "Giao Hàng Nhanh (GHN)", true, false, true, "2", "Giao Hàng Nhanh (Chuẩn)", 2);
        luuCauHinhHang("GHTK", "Giao Hàng Tiết Kiệm (GHTK)", true, false, false, "road", "GHTK Đường bộ", 3);

        TaiKhoanKhachHangEntity khachHang = new TaiKhoanKhachHangEntity();
        khachHang.setHoTen("Thành Viên Kiểm Thử");
        khachHang.setEmail("tv.khonghang." + UUID.randomUUID().toString().substring(0, 6) + "@example.com");
        khachHang.setSoDienThoai("0988776655");
        khachHang.setMatKhauHash("hash-kiem-thu");
        khachHang.setDangHoatDong(true);
        khachHang = taiKhoanKhachHangRepository.saveAndFlush(khachHang);
        entityManager.flush();
        entityManager.clear();

        String jwtKhach = jwtService.sinhToken(new TaiKhoanKhachHangPrincipal(khachHang));

        BaoGiaVanChuyenRequest baoGiaReq = new BaoGiaVanChuyenRequest(
                testTinh.getId(),
                testPhuongXa.getId(),
                "45 Phan Đình Phùng",
                "GHTK",
                "road",
                "COD",
                List.of(new TaoDonHangRequest.DongHangDatDto(testBienThe.getId(), 1))
        );

        MvcResult baoGiaRes = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia")
                        .header("Authorization", "Bearer " + jwtKhach)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(baoGiaReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("NOI_BO"))
                .andExpect(jsonPath("$.duLieu.phuongThucTinhPhi").value("FALLBACK_ZONE"))
                .andExpect(jsonPath("$.duLieu.nguonKhoangCach").value("FALLBACK"))
                .andExpect(jsonPath("$.duLieu.danhSachLuaChon[*].maHangVanChuyen", hasItem("NOI_BO")))
                .andExpect(jsonPath("$.duLieu.danhSachLuaChon[*].maHangVanChuyen", not(hasItem("GHN"))))
                .andExpect(jsonPath("$.duLieu.danhSachLuaChon[*].maHangVanChuyen", not(hasItem("GHTK"))))
                .andExpect(jsonPath("$.duLieu.hangKhongKhaDung[*].maHang", hasItem("GHN")))
                .andExpect(jsonPath("$.duLieu.hangKhongKhaDung[*].maHang", hasItem("GHTK")))
                .andReturn();

        JsonNode duLieuBaoGia = objectMapper.readTree(baoGiaRes.getResponse().getContentAsByteArray())
                .path("duLieu");
        for (JsonNode khongKhaDung : duLieuBaoGia.path("hangKhongKhaDung")) {
            String maHang = khongKhaDung.path("maHang").asText();
            if ("GHN".equals(maHang) || "GHTK".equals(maHang)) {
                assertEquals("CHUA_CAU_HINH_KHOA", khongKhaDung.path("maLyDo").asText());
            }
        }

        String quoteToken = duLieuBaoGia.path("quoteToken").asText();
        assertTrue(!quoteToken.isBlank());

        TaoDonHangRequest datHangReq = new TaoDonHangRequest(
                UUID.randomUUID().toString(),
                "Thành Viên Kiểm Thử",
                "0988776655",
                testTinh.getId(),
                testPhuongXa.getId(),
                "45 Phan Đình Phùng",
                null,
                quoteToken,
                BigDecimal.valueOf(100000),
                List.of(new TaoDonHangRequest.DongHangDatDto(testBienThe.getId(), 1))
        );

        MvcResult datHangRes = mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .header("Authorization", "Bearer " + jwtKhach)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(datHangReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.duLieu.tongCod").value(100000))
                .andReturn();

        String maDonHang = objectMapper.readTree(datHangRes.getResponse().getContentAsByteArray())
                .path("duLieu").path("maDonHang").asText();
        DonHangEntity donHang = donHangRepository.findByMaDonHang(maDonHang).orElseThrow();
        assertEquals("NOI_BO", donHang.getMaHangVanChuyen());
        assertEquals("FALLBACK_ZONE", donHang.getPhuongThucTinhPhi());
        assertEquals("FALLBACK", donHang.getNguonKhoangCach());
        assertNull(donHang.getMaVanDonDoiTac());

        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + donHang.getId() + "/xac-nhan")
                        .with(nhanVienBanGiao()))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + donHang.getId() + "/ban-giao")
                        .with(nhanVienBanGiao()))
                .andExpect(status().isOk());

        DonHangEntity donSauBanGiao = donHangRepository.findById(donHang.getId()).orElseThrow();
        assertEquals("NOI_BO", donSauBanGiao.getMaHangVanChuyen());
        assertEquals("DANG_GIAO", donSauBanGiao.getTrangThai());
        assertNull(donSauBanGiao.getMaVanDonDoiTac());

        xacNhanKhongCoRequestRaHangNgoai();
    }

    private void xacNhanKhongCoRequestRaHangNgoai() {
        assertEquals(0, soRequestGuiRaHang.get(),
                "Không được phép gửi bất kỳ HTTP request nào tới GHN/GHTK khi chưa bật và chưa cấu hình khóa");
        verify(ghnCongVanChuyen, never()).taoVanDon(any(), any(), any(), any());
        verify(ghnCongVanChuyen, never()).huyVanDon(any(), any(), any());
        verify(ghnCongVanChuyen, never()).traCuuVanDon(any(), any());
        verify(ghtkCongVanChuyen, never()).taoVanDon(any(), any(), any(), any());
        verify(ghtkCongVanChuyen, never()).huyVanDon(any(), any(), any());
        verify(ghtkCongVanChuyen, never()).traCuuVanDon(any(), any());
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor nhanVienBanGiao() {
        return user("nv_kho_nb_test").authorities(
                new SimpleGrantedAuthority("DON_HANG_XEM"),
                new SimpleGrantedAuthority("DON_HANG_XAC_NHAN"),
                new SimpleGrantedAuthority("DON_HANG_CAP_NHAT_TRANG_THAI")
        );
    }
}
