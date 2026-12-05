package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;
import vn.nutridalat.backend.service.DonHangService;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class VanChuyenDaHangIntegrationTest {

    private static HttpServer mockGhnServer;
    private static int mockGhnPort;

    private static synchronized void ensureMockGhnServerStarted() throws IOException {
        if (mockGhnServer != null) {
            return;
        }
        mockGhnServer = HttpServer.create(new InetSocketAddress(0), 0);
        mockGhnPort = mockGhnServer.getAddress().getPort();

        // Mock /v2/shipping-order/fee
        mockGhnServer.createContext("/shiip/public-api/v2/shipping-order/fee", exchange -> {
            String body = "{\"code\":200,\"message\":\"Success\",\"data\":{\"total\":32000,\"service_fee\":32000}}";
            sendJson(exchange, 200, body);
        });
        // Mock /v2/shipping-order/leadtime
        mockGhnServer.createContext("/shiip/public-api/v2/shipping-order/leadtime", exchange -> {
            long leadtimeEpoch = OffsetDateTime.now().plusDays(2).toEpochSecond();
            String body = "{\"code\":200,\"message\":\"Success\",\"data\":{\"leadtime\":" + leadtimeEpoch + "}}";
            sendJson(exchange, 200, body);
        });
        // Mock /v2/shipping-order/create
        mockGhnServer.createContext("/shiip/public-api/v2/shipping-order/create", exchange -> {
            String body = "{\"code\":200,\"message\":\"Success\",\"data\":{\"order_code\":\"GHN-MOCK-999\",\"total_fee\":32000,\"expected_delivery_time\":\"2026-12-06T10:00:00Z\"}}";
            sendJson(exchange, 200, body);
        });
        // Mock /v2/shipping-order/detail
        mockGhnServer.createContext("/shiip/public-api/v2/shipping-order/detail", exchange -> {
            String body = "{\"code\":200,\"message\":\"Success\",\"data\":{\"order_code\":\"GHN-MOCK-999\",\"status\":\"delivering\"}}";
            sendJson(exchange, 200, body);
        });
        // Mock /v2/shipping-order/cancel
        mockGhnServer.createContext("/shiip/public-api/v2/shipping-order/cancel", exchange -> {
            String body = "{\"code\":200,\"message\":\"Success\",\"data\":[{\"order_code\":\"GHN-MOCK-999\",\"result\":true}]}";
            sendJson(exchange, 200, body);
        });
        mockGhnServer.start();
    }

    @AfterAll
    static void stopMockGhnServer() {
        if (mockGhnServer != null) {
            mockGhnServer.stop(0);
            mockGhnServer = null;
        }
    }

    private static void sendJson(com.sun.net.httpserver.HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    @DynamicPropertySource
    static void registerGhnProps(DynamicPropertyRegistry registry) throws IOException {
        ensureMockGhnServerStarted();
        registry.add("nutridalat.van-chuyen.ghn.enabled", () -> "true");
        registry.add("nutridalat.van-chuyen.ghn.api-base-url", () -> "http://localhost:" + mockGhnPort);
        registry.add("nutridalat.van-chuyen.ghn.token", () -> "test-ghn-token");
        registry.add("nutridalat.van-chuyen.ghn.shop-id", () -> "123456");
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private KhuVucVanChuyenRepository khuVucRepository;
    @Autowired private BangPhiVanChuyenRepository bangPhiRepository;
    @Autowired private TinhThanhRepository tinhThanhRepository;
    @Autowired private PhuongXaRepository phuongXaRepository;
    @Autowired private DanhMucRepository danhMucRepository;
    @Autowired private SanPhamRepository sanPhamRepository;
    @Autowired private BienTheSanPhamRepository bienTheRepository;
    @Autowired private CauHinhHangVanChuyenRepository cauHinhHangRepository;
    @Autowired private AnhXaDiaGioiVanChuyenRepository anhXaRepository;
    @Autowired private DonHangRepository donHangRepository;
    @Autowired private TaiKhoanNoiBoRepository taiKhoanNoiBoRepository;

    private TinhThanhEntity tinh;
    private PhuongXaEntity phuongXa;
    private BienTheSanPhamEntity bienThe;

    @BeforeEach
    void setupData() {
        if (taiKhoanNoiBoRepository.count() == 0) {
            TaiKhoanNoiBoEntity tk = new TaiKhoanNoiBoEntity();
            tk.setTenDangNhap("admin_test_" + UUID.randomUUID().toString().substring(0, 6));
            tk.setMatKhauHash("$2a$10$dummyhashfortest");
            tk.setHoTen("Admin Test");
            tk.setEmail("admintest" + UUID.randomUUID().toString().substring(0, 4) + "@nutridalat.vn");
            tk.setDangHoatDong(true);
            taiKhoanNoiBoRepository.save(tk);
        }
        KhuVucVanChuyenEntity khuVuc = khuVucRepository.findAll().stream().findFirst().orElseGet(() -> {
            KhuVucVanChuyenEntity kv = new KhuVucVanChuyenEntity();
            kv.setMaVung("DA_LAT_TEST");
            kv.setTenVung("Đà Lạt & Vùng lân cận");
            kv.setMoTa("Khu vực test tự động");
            return khuVucRepository.save(kv);
        });

        if (bangPhiRepository.timFallbackVung(khuVuc.getId()).isEmpty()) {
            BangPhiVanChuyenEntity bp = new BangPhiVanChuyenEntity();
            bp.setLoaiQuyTac("FALLBACK_ZONE");
            bp.setPhamVi("VUNG");
            bp.setKhuVucVanChuyenId(khuVuc.getId());
            bp.setPhi(BigDecimal.valueOf(25000));
            bp.setSoNgayMin((short) 1);
            bp.setSoNgayMax((short) 2);
            bp.setHieuLucTu(OffsetDateTime.now().minusDays(1));
            bp.setDangApDung(true);
            bangPhiRepository.save(bp);
        }

        tinh = tinhThanhRepository.findAll().stream().findFirst().orElseGet(() -> {
            TinhThanhEntity t = new TinhThanhEntity();
            t.setMa("68");
            t.setTen("Lâm Đồng");
            t.setDangHieuLuc(true);
            return tinhThanhRepository.save(t);
        });

        phuongXa = phuongXaRepository.findAll().stream()
                .filter(px -> tinh.getId().equals(px.getTinhThanhId()))
                .findFirst()
                .orElseGet(() -> phuongXaRepository.findAll().stream().findFirst().orElseGet(() -> {
                    PhuongXaEntity px = new PhuongXaEntity();
                    px.setTinhThanhId(tinh.getId());
                    px.setKhuVucVanChuyenId(khuVuc.getId());
                    px.setMa("24769");
                    px.setTen("Phường Xuân Hương - Đà Lạt");
                    px.setDangHieuLuc(true);
                    return phuongXaRepository.save(px);
                }));

        bienThe = bienTheRepository.findAll().stream().findFirst().orElseGet(() -> {
            DanhMucEntity dm = new DanhMucEntity();
            dm.setTen("Trái cây sấy");
            dm.setSlug("trai-cay-say-" + UUID.randomUUID().toString().substring(0, 6));
            dm = danhMucRepository.save(dm);

            SanPhamEntity sp = new SanPhamEntity();
            sp.setDanhMucId(dm.getId());
            sp.setTen("Dâu tây sấy giòn");
            sp.setSlug("dau-tay-say-" + UUID.randomUUID().toString().substring(0, 6));
            sp.setTrangThai("CONG_KHAI");
            sp = sanPhamRepository.save(sp);

            BienTheSanPhamEntity bt = new BienTheSanPhamEntity();
            bt.setSanPhamId(sp.getId());
            bt.setSanPham(sp);
            bt.setTenBienThe("Hũ 200g");
            bt.setSku("DTS-" + UUID.randomUUID().toString().substring(0, 6));
            bt.setGiaBan(BigDecimal.valueOf(120000));
            bt.setSoLuongTon(50);
            bt.setDangKinhDoanh(true);
            bt.setKhoiLuongGram(300);
            return bienTheRepository.save(bt);
        });

        if (cauHinhHangRepository.findByMaHang("NOI_BO").isEmpty()) {
            CauHinhHangVanChuyenEntity nb = new CauHinhHangVanChuyenEntity();
            nb.setMaHang("NOI_BO");
            nb.setTenHang("Giao hàng nội bộ NutriDaLat");
            nb.setDangBat(true);
            nb.setMacDinh(true);
            nb.setHoTroCod(true);
            nb.setThuTu(1);
            cauHinhHangRepository.save(nb);
        }
        CauHinhHangVanChuyenEntity ghn = cauHinhHangRepository.findByMaHang("GHN").orElseGet(() -> {
            CauHinhHangVanChuyenEntity entity = new CauHinhHangVanChuyenEntity();
            entity.setMaHang("GHN");
            entity.setTenHang("Giao Hàng Nhanh (GHN)");
            return entity;
        });
        ghn.setDangBat(true);
        ghn.setMacDinh(false);
        ghn.setCheDoSandbox(true);
        ghn.setHoTroCod(true);
        ghn.setMaDichVuMacDinh("2");
        ghn.setThuTu(2);
        cauHinhHangRepository.save(ghn);
        if (cauHinhHangRepository.findByMaHang("GHTK").isEmpty()) {
            CauHinhHangVanChuyenEntity ghtk = new CauHinhHangVanChuyenEntity();
            ghtk.setMaHang("GHTK");
            ghtk.setTenHang("Giao Hàng Tiết Kiệm (GHTK)");
            ghtk.setDangBat(false);
            ghtk.setMacDinh(false);
            ghtk.setThuTu(3);
            cauHinhHangRepository.save(ghtk);
        }

        if (anhXaRepository.findByPhuongXaIdAndMaHang(phuongXa.getId(), "GHN").isEmpty()) {
            AnhXaDiaGioiVanChuyenEntity ax = new AnhXaDiaGioiVanChuyenEntity();
            ax.setPhuongXaId(phuongXa.getId());
            ax.setMaHang("GHN");
            ax.setMaTinhDoiTac("209");
            ax.setTenTinhDoiTac(tinh.getTen());
            ax.setMaHuyenDoiTac("1552");
            ax.setMaXaDoiTac("420102");
            anhXaRepository.save(ax);
        }
    }

    @Test
    void baoGiaDaHangTraVeLuaChonGhnVaLyDoKhongKhaDung() throws Exception {
        String reqBody = objectMapper.writeValueAsString(Map.of(
                "tinhThanhId", tinh.getId(),
                "phuongXaId", phuongXa.getId(),
                "diaChiChiTiet", "12 Lê Đại Hành",
                "danhSachDongHang", List.of(Map.of("bienTheId", bienThe.getId(), "soLuong", 2))
        ));

        MvcResult res = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reqBody))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.danhSachLuaChon").isArray())
                .andExpect(jsonPath("$.duLieu.hangKhongKhaDung").isArray())
                .andReturn();

        String rawResponse = res.getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode data = objectMapper.readTree(rawResponse).get("duLieu");
        List<String> maHangs = new java.util.ArrayList<>();
        data.get("danhSachLuaChon").forEach(n -> maHangs.add(n.get("maHangVanChuyen").asText()));
        assertTrue(maHangs.contains("NOI_BO"), "Danh sach lua chon thieu NOI_BO: " + rawResponse);
        assertTrue(maHangs.contains("GHN"), "Danh sach lua chon thieu GHN: " + rawResponse);

        List<String> khongKhaDung = new java.util.ArrayList<>();
        data.get("hangKhongKhaDung").forEach(n -> khongKhaDung.add(n.get("maHang").asText()));
        assertTrue(khongKhaDung.contains("GHTK"));
    }

    @Test
    @WithMockUser(authorities = {"DON_HANG_XEM", "DON_HANG_CAP_NHAT_TRANG_THAI", "DON_HANG_XAC_NHAN"})
    void quanTriBatTatHangVaTaoVanDonGhnVaWebhookIdempotent() throws Exception {
        // 1. Admin bật/tắt cấu hình hãng
        mockMvc.perform(get("/api/v1/quan-tri/van-chuyen/hang"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu").isArray());

        mockMvc.perform(put("/api/v1/quan-tri/van-chuyen/hang/GHN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dangHoatDong\":true,\"maDichVuMacDinh\":\"2\",\"thuTuUuTien\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.dangBat").value(true));

        // 2. Tạo đơn COD
        DonHangEntity don = new DonHangEntity();
        don.setMaDonHang("NDL-TEST-" + UUID.randomUUID().toString().substring(0, 6));
        don.setKhoaIdempotency(UUID.randomUUID().toString());
        don.setHashYeuCau(UUID.randomUUID().toString());
        don.setHoTenNguoiNhan("Nguyễn Văn A");
        don.setSoDienThoai("0987654321");
        don.setTinhThanhId(tinh.getId());
        don.setPhuongXaId(phuongXa.getId());
        don.setTenTinhSnapshot(tinh.getTen());
        don.setTenPhuongXaSnapshot(phuongXa.getTen());
        don.setDiaChiChiTiet("12 Lê Đại Hành");
        don.setTrangThai("DANG_CHUAN_BI");
        don.setLoaiQuyTacPhi("FALLBACK_ZONE");
        don.setNguonKhoangCach("FALLBACK");
        don.setPhuongThucTinhPhi("FALLBACK_ZONE");
        don.setKhuVucVanChuyenSnapshot("DA_LAT_TEST");
        don.setSoNgayGiaoMin((short) 1);
        don.setSoNgayGiaoMax((short) 2);
        don.setTienHang(BigDecimal.valueOf(120000));
        don.setPhiVanChuyen(BigDecimal.valueOf(25000));
        don.setTongCod(BigDecimal.valueOf(145000));
        don.setMaHangVanChuyen("NOI_BO");
        don = donHangRepository.save(don);

        // 3. Đổi hãng sang GHN và tính lại phí từ mock GHN (32000)
        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + don.getId() + "/doi-hang-van-chuyen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maHangVanChuyen\":\"GHN\",\"maDichVuVanChuyen\":\"2\",\"tinhLaiPhi\":true}"))
                .andDo(print())
                .andExpect(status().isOk());

        DonHangEntity sauDoi = donHangRepository.findById(don.getId()).orElseThrow();
        assertEquals("GHN", sauDoi.getMaHangVanChuyen());
        assertEquals(0, BigDecimal.valueOf(32000).compareTo(sauDoi.getPhiVanChuyen()));

        // 4. Bàn giao vận chuyển -> gọi mock GHN /create -> nhận mã vận đơn GHN-MOCK-999
        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + don.getId() + "/ban-giao"))
                .andDo(print())
                .andExpect(status().isOk());

        DonHangEntity sauBanGiao = donHangRepository.findById(don.getId()).orElseThrow();
        assertEquals("DANG_GIAO", sauBanGiao.getTrangThai());
        assertEquals("GHN-MOCK-999", sauBanGiao.getMaVanDonDoiTac());

        // 5. Đồng bộ trạng thái vận đơn từ mock GHN /detail
        mockMvc.perform(post("/api/v1/quan-tri/don-hang/" + don.getId() + "/dong-bo-van-don"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu").value("delivering"));

        // 6. Webhook idempotent
        String webhookPayload = "{\"maSuKien\":\"EVT-GHN-1\",\"OrderCode\":\"GHN-MOCK-999\",\"Status\":\"delivered\"}";
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(webhookPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daXuLyMoi").value(true));

        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(webhookPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daXuLyMoi").value(false));
    }

    @Test
    @WithMockUser(authorities = {"DON_HANG_XEM"})
    void donCuNoiBoVietQrKhongCoMaVanDonVanDocBinhThuong() throws Exception {
        DonHangEntity donCu = new DonHangEntity();
        donCu.setMaDonHang("NDL-OLD-" + UUID.randomUUID().toString().substring(0, 6));
        donCu.setKhoaIdempotency(UUID.randomUUID().toString());
        donCu.setHashYeuCau(UUID.randomUUID().toString());
        donCu.setHoTenNguoiNhan("Trần Thị B");
        donCu.setSoDienThoai("0912345678");
        donCu.setTinhThanhId(tinh.getId());
        donCu.setPhuongXaId(phuongXa.getId());
        donCu.setTenTinhSnapshot(tinh.getTen());
        donCu.setTenPhuongXaSnapshot(phuongXa.getTen());
        donCu.setDiaChiChiTiet("45 Phan Đình Phùng");
        donCu.setTrangThai("CHO_XAC_NHAN");
        donCu.setLoaiQuyTacPhi("FALLBACK_ZONE");
        donCu.setNguonKhoangCach("FALLBACK");
        donCu.setPhuongThucTinhPhi("FALLBACK_ZONE");
        donCu.setKhuVucVanChuyenSnapshot("DA_LAT_TEST");
        donCu.setSoNgayGiaoMin((short) 1);
        donCu.setSoNgayGiaoMax((short) 2);
        donCu.setPhuongThucThanhToan("VIETQR");
        donCu.setTienHang(BigDecimal.valueOf(200000));
        donCu.setPhiVanChuyen(BigDecimal.ZERO);
        donCu.setTongCod(BigDecimal.ZERO);
        donCu.setMaHangVanChuyen("NOI_BO");
        donCu.setMaVanDonDoiTac(null);
        donCu = donHangRepository.save(donCu);

        mockMvc.perform(get("/api/v1/quan-tri/don-hang/" + donCu.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.maDonHang").value(donCu.getMaDonHang()))
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("NOI_BO"));
    }
}
