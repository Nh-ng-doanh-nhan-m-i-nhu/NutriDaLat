package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import vn.nutridalat.backend.config.VanChuyenDaHangProperties;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;
import vn.nutridalat.backend.service.VanChuyenService;
import vn.nutridalat.backend.service.vanchuyen.NoiBoCongVanChuyen;
import vn.nutridalat.backend.service.vanchuyen.QuyDoiKienHangService;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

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
        mockGhnServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        mockGhnPort = mockGhnServer.getAddress().getPort();

        // Mock /v2/shipping-order/fee (phản ánh biến động theo weight và cod_value)
        ObjectMapper mockMapper = new ObjectMapper();
        mockGhnServer.createContext("/shiip/public-api/v2/shipping-order/fee", exchange -> {
            byte[] reqBytes = exchange.getRequestBody().readAllBytes();
            int weight = 300;
            int codValue = 100000;
            if (reqBytes.length > 0) {
                JsonNode reqJson = mockMapper.readTree(reqBytes);
                weight = reqJson.path("weight").asInt(300);
                codValue = reqJson.path("cod_value").asInt(100000);
            }
            int baseFee = weight > 1000 ? 42000 : 32000;
            int total = codValue == 0 ? baseFee - 3000 : baseFee;
            String body = "{\"code\":200,\"message\":\"Success\",\"data\":{\"total\":" + total + ",\"service_fee\":" + total + "}}";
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
        mockGhnServer.createContext("/services/shipment/fee", exchange -> {
            String query = exchange.getRequestURI().getRawQuery();
            boolean hopLe = "GET".equals(exchange.getRequestMethod())
                    && "test-ghtk-token".equals(exchange.getRequestHeaders().getFirst("Token"))
                    && "test-partner".equals(exchange.getRequestHeaders().getFirst("X-Client-Source"))
                    && query.contains("&ward=") && query.contains("&province=")
                    && !query.contains("&district=") && query.contains("&weight=700")
                    && query.contains("pick_address_id=shop-test");
            sendJson(exchange, hopLe ? 200 : 400, """
                    {"success":true,"fee":{"delivery":true,"fee":28000,"insurance_fee":2000}}
                    """);
        });
        mockGhnServer.createContext("/services/shipment/order", exchange -> {
            JsonNode body = mockMapper.readTree(exchange.getRequestBody());
            JsonNode order = body.path("order");
            boolean hopLe = "POST".equals(exchange.getRequestMethod())
                    && order.path("is_freeship").asInt() == 1 && order.path("pick_money").asInt() > 30000
                    && "road".equals(order.path("transport").asText()) && !order.has("district")
                    && "0900000000".equals(order.path("pick_tel").asText())
                    && body.path("products").get(0).path("quantity").asInt() == 2;
            sendJson(exchange, hopLe ? 200 : 400, """
                    {"success":true,"order":{"label":"GHTK-THU-01","status_id":2,"fee":30000}}
                    """);
        });
        mockGhnServer.createContext("/services/shipment/v2/GHTK-THU-01", exchange ->
                sendJson(exchange, 200, "{\"success\":true,\"order\":{\"status\":4}}"));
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

    private static final String GHN_WEBHOOK_SECRET = "test-ghn-webhook-secret";
    private static final String GHTK_WEBHOOK_SECRET = "test-ghtk-webhook-secret";

    @DynamicPropertySource
    static void registerGhnProps(DynamicPropertyRegistry registry) throws IOException {
        ensureMockGhnServerStarted();
        registry.add("nutridalat.van-chuyen.ghn.enabled", () -> "true");
        registry.add("nutridalat.van-chuyen.ghn.create-shipment-enabled", () -> "true");
        registry.add("nutridalat.van-chuyen.ghn.api-base-url", () -> "http://localhost:" + mockGhnPort);
        registry.add("nutridalat.van-chuyen.ghn.token", () -> "test-ghn-token");
        registry.add("nutridalat.van-chuyen.ghn.shop-id", () -> "123456");
        registry.add("nutridalat.van-chuyen.ghn.webhook-secret", () -> GHN_WEBHOOK_SECRET);
        registry.add("nutridalat.van-chuyen.ghtk.webhook-secret", () -> GHTK_WEBHOOK_SECRET);
        registry.add("nutridalat.van-chuyen.ghtk.api-base-url", () -> "http://127.0.0.1:" + mockGhnPort);
        registry.add("nutridalat.van-chuyen.ghtk.token", () -> "test-ghtk-token");
        registry.add("nutridalat.van-chuyen.ghtk.partner-code", () -> "test-partner");
        registry.add("nutridalat.van-chuyen.ghtk.pick-address-id", () -> "shop-test");
        registry.add("nutridalat.van-chuyen.kho.sdt", () -> "0900000000");
    }

    @Autowired private VanChuyenDaHangProperties vanChuyenProps;
    @Autowired private VanChuyenService vanChuyenService;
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
    @Autowired private LanGiaoHangRepository lanGiaoHangRepository;
    @Autowired private NhatKyWebhookVanChuyenRepository nhatKyWebhookRepository;
    @Autowired private QuyenTruyCapDonHangRepository quyenTruyCapRepository;
    @Autowired private TaiKhoanNoiBoRepository taiKhoanNoiBoRepository;
    @Autowired private QuyDoiKienHangService quyDoiKienHangService;
    @Autowired private NoiBoCongVanChuyen noiBoCongVanChuyen;
    @Value("${nutridalat.quote.secret}") private String quoteSecret;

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
            ax.setTenXaDoiTac(phuongXa.getTen());
            ax.setCheDo2Cap(false);
            anhXaRepository.save(ax);
        }
    }

    @Test
    @WithMockUser(authorities = {"ROLE_ADMIN", "PHI_VAN_CHUYEN_CAU_HINH", "DON_HANG_XEM", "DON_HANG_CAP_NHAT_TRANG_THAI"})
    void chonGhtkProductionVaTaoVanDonKhiGhnTat() throws Exception {
        var ghtk = cauHinhHangRepository.findByMaHang("GHTK").orElseThrow();
        var ghn = cauHinhHangRepository.findByMaHang("GHN").orElseThrow();
        var noiBo = cauHinhHangRepository.findByMaHang("NOI_BO").orElseThrow();
        vanChuyenProps.getGhtk().setEnabled(true);
        vanChuyenProps.getGhn().setEnabled(false);
        try {
            mockMvc.perform(put("/api/v1/quan-tri/van-chuyen/hang/GHTK")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"dangHoatDong\":true,\"macDinh\":true,\"maDichVuMacDinh\":\"ROAD\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.duLieu.cheDoSandbox").value(false))
                    .andExpect(jsonPath("$.duLieu.macDinh").value(true));

            var sku = taoBienTheMau("GHTK-300-" + UUID.randomUUID().toString().substring(0, 8), 300, 120000);
            var dong = List.of(Map.of("bienTheId", sku.getId(), "soLuong", 2));
            String diaChi = "12 Lê Đại Hành";
            JsonNode gia = goiBaoGiaVaDocDuLieu(Map.of("tinhThanhId", tinh.getId(), "phuongXaId", phuongXa.getId(),
                    "diaChiChiTiet", diaChi, "phuongThucThanhToan", "COD", "danhSachDongHang", dong));
            assertEquals("GHTK", gia.path("maHangVanChuyen").asText());
            assertEquals(30000, gia.path("phiVanChuyen").asInt());
            var khach = new vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity();
            khach.setHoTen("Khách thử");
            khach.setEmail(UUID.randomUUID() + "@example.test");
            khach.setMatKhauHash("fixture-only");
            khach = khachRepository.saveAndFlush(khach);
            String maDat = mockMvc.perform(post("/api/v1/cong-khai/don-hang").with(thanhVien(khach))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "khoaIdempotency", UUID.randomUUID().toString(), "hoTenNguoiNhan", "Khách thử",
                                    "soDienThoai", "0900000001", "tinhThanhId", tinh.getId(), "phuongXaId", phuongXa.getId(),
                                    "diaChiChiTiet", diaChi, "quoteToken", gia.path("quoteToken").asText(),
                                    "tongCodXacNhan", sku.getGiaBan().multiply(BigDecimal.valueOf(2)).add(BigDecimal.valueOf(30000)),
                                    "phuongThucThanhToan", "COD", "danhSachDongHang", dong))))
                    .andExpect(status().is2xxSuccessful()).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
            String maDon = objectMapper.readTree(maDat).path("duLieu").path("maDonHang").asText();
            DonHangEntity don = donHangRepository.findByMaDonHang(maDon).orElseThrow();
            Long idDon = don.getId();
            assertEquals("GHTK", don.getMaHangVanChuyen());
            don.setTrangThai("DANG_CHUAN_BI");
            donHangRepository.save(don);
            mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + idDon + "/ban-giao")).andExpect(status().isOk());
            DonHangEntity daGiao = donHangRepository.findById(idDon).orElseThrow();
            assertEquals("GHTK-THU-01", daGiao.getMaVanDonDoiTac());
            assertEquals("4", vanChuyenService.timCongVanChuyen("GHTK").orElseThrow()
                    .traCuuVanDon(daGiao, ghtk).trangThaiDoiTac());
        } finally {
            vanChuyenProps.getGhtk().setEnabled(false);
            vanChuyenProps.getGhn().setEnabled(true);
            cauHinhHangRepository.saveAll(List.of(ghtk, ghn, noiBo));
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

        MvcResult res = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia").with(thanhVien())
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
    @WithMockUser(authorities = {"ROLE_ADMIN", "PHI_VAN_CHUYEN_CAU_HINH", "DON_HANG_XEM", "DON_HANG_CAP_NHAT_TRANG_THAI", "DON_HANG_XAC_NHAN"})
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
        assertEquals(0, BigDecimal.valueOf(32000).compareTo(sauDoi.getPhiVanChuyenDoiTac()));
        assertEquals(0, BigDecimal.valueOf(25000).compareTo(sauDoi.getPhiVanChuyen()));
        assertEquals(0, BigDecimal.valueOf(145000).compareTo(sauDoi.getTongCod()));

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

        // 6. Webhook idempotent (có xác thực secret từ ENV)
        String webhookPayload = "{\"maSuKien\":\"EVT-GHN-1\",\"OrderCode\":\"GHN-MOCK-999\",\"Status\":\"delivered\"}";
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Secret", GHN_WEBHOOK_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(webhookPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daXuLyMoi").value(true))
                .andExpect(jsonPath("$.duLieu.daCapNhatTrangThai").value(true));

        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Secret", GHN_WEBHOOK_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(webhookPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daXuLyMoi").value(false))
                .andExpect(jsonPath("$.duLieu.ketQuaXuLy").value("TRUNG_LAP"));

        // 7. Đồng bộ lại từ mock /detail ("delivering") không được kéo lùi trạng thái đã "delivered"
        mockMvc.perform(post("/api/v1/quan-tri/don-hang/" + don.getId() + "/dong-bo-van-don"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu").value("delivered"));
        assertEquals("delivered", donHangRepository.findById(don.getId()).orElseThrow().getTrangThaiVanDonDoiTac());
    }

    @Test
    void webhookTuChoiKhiThieuHoacSaiXacThucVaSaiPhamViHang() throws Exception {
        String maVanDon = "GHN-AUTH-" + UUID.randomUUID().toString().substring(0, 8);
        DonHangEntity don = taoDonVanDonMau("GHN", maVanDon, "ready_to_pick");

        String payload = "{\"maSuKien\":\"EVT-AUTH-" + UUID.randomUUID() + "\",\"OrderCode\":\"" + maVanDon + "\",\"Status\":\"delivering\"}";

        // 1. Thiếu header xác thực -> 401
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.thanhCong").value(false))
                .andExpect(jsonPath("$.maLoi").value("THIEU_XAC_THUC_WEBHOOK"));

        // 2. Sai token xác thực -> 401
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Secret", "sai-secret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.maLoi").value("XAC_THUC_WEBHOOK_KHONG_HOP_LE"));

        // 3. Sai chữ ký HMAC -> 401
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Signature", "sha256=0000deadbeef")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.maLoi").value("XAC_THUC_WEBHOOK_KHONG_HOP_LE"));

        // 4. Hãng chưa cấu hình secret webhook -> 403
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/NOI_BO")
                        .header("X-Webhook-Secret", "any")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.maLoi").value("WEBHOOK_CHUA_CAU_HINH_SECRET"));

        // 5. Đúng secret GHTK nhưng gửi nhầm mã vận đơn của hãng GHN -> từ chối sai phạm vi hãng
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHTK")
                        .header("X-Webhook-Secret", GHTK_WEBHOOK_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.thanhCong").value(false));

        // Đảm bảo vận đơn GHN không hề bị thay đổi trạng thái
        assertEquals("ready_to_pick", donHangRepository.findById(don.getId()).orElseThrow().getTrangThaiVanDonDoiTac());

        // 6. Chữ ký HMAC hợp lệ -> 200 OK
        String hmacSig = "sha256=" + tinhHmacHex(payload, GHN_WEBHOOK_SECRET);
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Signature", hmacSig)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daCapNhatTrangThai").value(true));

        assertEquals("delivering", donHangRepository.findById(don.getId()).orElseThrow().getTrangThaiVanDonDoiTac());
    }

    @Test
    void webhookGuiLapVaGuiDongThoiKhongGhiTrung() throws Exception {
        String maVanDon = "GHN-DUP-" + UUID.randomUUID().toString().substring(0, 8);
        String maSuKien = "EVT-DUP-" + UUID.randomUUID().toString().substring(0, 8);
        DonHangEntity don = taoDonVanDonMau("GHN", maVanDon, "ready_to_pick");
        String payload = "{\"maSuKien\":\"" + maSuKien + "\",\"OrderCode\":\"" + maVanDon + "\",\"Status\":\"delivering\"}";

        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            var task = (java.util.concurrent.Callable<JsonNode>) () -> {
                readyLatch.countDown();
                assertTrue(startLatch.await(5, TimeUnit.SECONDS));
                MvcResult res = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                                .header("X-Webhook-Secret", GHN_WEBHOOK_SECRET)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                        .andExpect(status().isOk())
                        .andReturn();
                return objectMapper.readTree(res.getResponse().getContentAsString(StandardCharsets.UTF_8)).get("duLieu");
            };
            Future<JsonNode> f1 = pool.submit(task);
            Future<JsonNode> f2 = pool.submit(task);
            assertTrue(readyLatch.await(5, TimeUnit.SECONDS));
            startLatch.countDown();

            JsonNode r1 = f1.get(10, TimeUnit.SECONDS);
            JsonNode r2 = f2.get(10, TimeUnit.SECONDS);
            int soLanXuLyMoi = (r1.get("daXuLyMoi").asBoolean() ? 1 : 0) + (r2.get("daXuLyMoi").asBoolean() ? 1 : 0);
            assertEquals(1, soLanXuLyMoi, "Gửi đồng thời cùng mã sự kiện chỉ được xử lý mới đúng 1 lần");
        } finally {
            pool.shutdownNow();
        }

        // Gửi lặp lại lần thứ 3 tuần tự -> idempotent
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Secret", GHN_WEBHOOK_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daXuLyMoi").value(false))
                .andExpect(jsonPath("$.duLieu.ketQuaXuLy").value("TRUNG_LAP"));

        long soBanGhiNhatKy = nhatKyWebhookRepository.findAll().stream()
                .filter(n -> "GHN".equals(n.getMaHangVanChuyen()) && maSuKien.equals(n.getMaSuKienNgoai()))
                .count();
        assertEquals(1L, soBanGhiNhatKy, "Không được ghi trùng 2 bản ghi nhật ký sự kiện");
        assertEquals("delivering", donHangRepository.findById(don.getId()).orElseThrow().getTrangThaiVanDonDoiTac());
    }

    @Test
    void webhookKhongLamLuiTrangThaiVanDon() throws Exception {
        String maVanDon = "GHN-ORD-" + UUID.randomUUID().toString().substring(0, 8);
        DonHangEntity don = taoDonVanDonMau("GHN", maVanDon, "picked");

        // 1. Sự kiện trễ quay lùi về ready_to_pick -> bị bỏ qua
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Secret", GHN_WEBHOOK_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maSuKien\":\"EVT-LATE-1-" + UUID.randomUUID() + "\",\"OrderCode\":\"" + maVanDon + "\",\"Status\":\"ready_to_pick\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daCapNhatTrangThai").value(false))
                .andExpect(jsonPath("$.duLieu.ketQuaXuLy").value("BO_QUA_LUI_TRANG_THAI"));
        assertEquals("picked", donHangRepository.findById(don.getId()).orElseThrow().getTrangThaiVanDonDoiTac());

        // 2. Tiến tới delivered -> cập nhật thành công
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Secret", GHN_WEBHOOK_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maSuKien\":\"EVT-DELIVERED-" + UUID.randomUUID() + "\",\"OrderCode\":\"" + maVanDon + "\",\"Status\":\"delivered\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daCapNhatTrangThai").value(true))
                .andExpect(jsonPath("$.duLieu.trangThaiHienTai").value("delivered"));

        // 3. Sự kiện trễ delivering hoặc cancel đến sau khi đã delivered -> không được kéo lùi/ghi đè
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Secret", GHN_WEBHOOK_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maSuKien\":\"EVT-LATE-2-" + UUID.randomUUID() + "\",\"OrderCode\":\"" + maVanDon + "\",\"Status\":\"delivering\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daCapNhatTrangThai").value(false))
                .andExpect(jsonPath("$.duLieu.ketQuaXuLy").value("BO_QUA_LUI_TRANG_THAI"));

        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/webhook/GHN")
                        .header("X-Webhook-Secret", GHN_WEBHOOK_SECRET)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maSuKien\":\"EVT-LATE-CANCEL-" + UUID.randomUUID() + "\",\"OrderCode\":\"" + maVanDon + "\",\"Status\":\"cancel\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.daCapNhatTrangThai").value(false))
                .andExpect(jsonPath("$.duLieu.ketQuaXuLy").value("BO_QUA_LUI_TRANG_THAI"));

        assertEquals("delivered", donHangRepository.findById(don.getId()).orElseThrow().getTrangThaiVanDonDoiTac());
        assertEquals("delivered", lanGiaoHangRepository.findTopByDonHangIdOrderByLanThuDesc(don.getId())
                .orElseThrow().getTrangThaiDoiTac());
    }

    private DonHangEntity taoDonVanDonMau(String maHang, String maVanDon, String trangThaiDoiTac) {
        DonHangEntity don = new DonHangEntity();
        don.setMaDonHang("NDL-WH-" + UUID.randomUUID().toString().substring(0, 6));
        don.setKhoaIdempotency(UUID.randomUUID().toString());
        don.setHashYeuCau(UUID.randomUUID().toString());
        don.setHoTenNguoiNhan("Khách Kiểm Thử");
        don.setSoDienThoai("0987654321");
        don.setTinhThanhId(tinh.getId());
        don.setPhuongXaId(phuongXa.getId());
        don.setTenTinhSnapshot(tinh.getTen());
        don.setTenPhuongXaSnapshot(phuongXa.getTen());
        don.setDiaChiChiTiet("12 Lê Đại Hành");
        don.setTrangThai("DANG_GIAO");
        don.setLoaiQuyTacPhi("HANG_VAN_CHUYEN");
        don.setNguonKhoangCach("API_HANG");
        don.setPhuongThucTinhPhi("HANG_VAN_CHUYEN");
        don.setKhuVucVanChuyenSnapshot("DA_LAT_TEST");
        don.setSoNgayGiaoMin((short) 1);
        don.setSoNgayGiaoMax((short) 3);
        don.setTienHang(BigDecimal.valueOf(120000));
        don.setPhiVanChuyen(BigDecimal.valueOf(32000));
        don.setTongCod(BigDecimal.valueOf(152000));
        don.setMaHangVanChuyen(maHang);
        don.setMaVanDonDoiTac(maVanDon);
        don.setTrangThaiVanDonDoiTac(trangThaiDoiTac);
        don = donHangRepository.save(don);

        LanGiaoHangEntity lg = new LanGiaoHangEntity();
        lg.setDonHangId(don.getId());
        lg.setLanThu((short) 1);
        lg.setKetQua("DANG_XU_LY");
        lg.setMaHangVanChuyen(maHang);
        lg.setMaVanDonDoiTac(maVanDon);
        lg.setTrangThaiDoiTac(trangThaiDoiTac);
        lanGiaoHangRepository.save(lg);
        return don;
    }

    private static String tinhHmacHex(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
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
        donCu.setThoiGianGiaoDuKien(null);
        donCu = donHangRepository.save(donCu);

        String rawBillToken = "bill-old-vietqr-" + UUID.randomUUID();
        QuyenTruyCapDonHangEntity grant = new QuyenTruyCapDonHangEntity();
        grant.setDonHangId(donCu.getId());
        grant.setMucDich("XEM_DON");
        grant.setTokenHash(tinhSha256Hex(rawBillToken));
        quyenTruyCapRepository.save(grant);

        mockMvc.perform(get("/api/v1/quan-tri/don-hang/" + donCu.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.maDonHang").value(donCu.getMaDonHang()))
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("NOI_BO"))
                .andExpect(jsonPath("$.duLieu.maVanDonDoiTac").doesNotExist())
                .andExpect(jsonPath("$.duLieu.thoiGianGiaoDuKien").doesNotExist());

        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("token", rawBillToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.maDonHang").value(donCu.getMaDonHang()))
                .andExpect(jsonPath("$.duLieu.phuongThucThanhToan").value("VIETQR"))
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("NOI_BO"))
                .andExpect(jsonPath("$.duLieu.maVanDonDoiTac").doesNotExist())
                .andExpect(jsonPath("$.duLieu.thoiGianGiaoDuKien").doesNotExist());
    }

    @Test
    void baoGiaDaHangTheoSkuSoLuongVaPhuongThucCodOnline() throws Exception {
        BienTheSanPhamEntity sku1 = taoBienTheMau("SKU-A-" + UUID.randomUUID().toString().substring(0, 6), 300, 120000);
        BienTheSanPhamEntity sku2 = taoBienTheMau("SKU-B-" + UUID.randomUUID().toString().substring(0, 6), 600, 180000);

        // 1. Báo giá COD gồm 2 SKU -> tổng khối lượng = 300*1 + 600*1 + 100 bao bì = 1000g
        String bodyCod = objectMapper.writeValueAsString(Map.of(
                "tinhThanhId", tinh.getId(),
                "phuongXaId", phuongXa.getId(),
                "diaChiChiTiet", "12 Lê Đại Hành",
                "maHangVanChuyen", "GHN",
                "phuongThucThanhToan", "COD",
                "danhSachDongHang", List.of(
                        Map.of("bienTheId", sku1.getId(), "soLuong", 1),
                        Map.of("bienTheId", sku2.getId(), "soLuong", 1)
                )
        ));

        MvcResult codRes = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia").with(thanhVien())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyCod))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("GHN"))
                .andExpect(jsonPath("$.duLieu.khoiLuongGram").value(1000))
                .andExpect(jsonPath("$.duLieu.phiVanChuyen").value(32000))
                .andExpect(jsonPath("$.duLieu.thoiGianGiaoDuKien").isNotEmpty())
                .andExpect(jsonPath("$.duLieu.quoteToken").isNotEmpty())
                .andReturn();

        JsonNode codData = objectMapper.readTree(codRes.getResponse().getContentAsString(StandardCharsets.UTF_8)).get("duLieu");
        assertTrue(codData.get("danhSachLuaChon").size() >= 2);
        for (JsonNode luaChon : codData.get("danhSachLuaChon")) {
            assertFalse(luaChon.get("quoteToken").asText("").isBlank());
            assertNotNull(luaChon.get("phiVanChuyen"));
            assertNotNull(luaChon.get("thoiGianGiaoDuKien"));
        }

        // 2. Báo giá ONLINE với cùng danh sách SKU
        String bodyOnline = objectMapper.writeValueAsString(Map.of(
                "tinhThanhId", tinh.getId(),
                "phuongXaId", phuongXa.getId(),
                "diaChiChiTiet", "12 Lê Đại Hành",
                "maHangVanChuyen", "GHN",
                "phuongThucThanhToan", "ONLINE",
                "danhSachDongHang", List.of(
                        Map.of("bienTheId", sku1.getId(), "soLuong", 1),
                        Map.of("bienTheId", sku2.getId(), "soLuong", 1)
                )
        ));

        MvcResult onlineRes = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia").with(thanhVien())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyOnline))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("GHN"))
                .andExpect(jsonPath("$.duLieu.khoiLuongGram").value(1000))
                .andExpect(jsonPath("$.duLieu.phiVanChuyen").value(29000))
                .andExpect(jsonPath("$.duLieu.quoteToken").isNotEmpty())
                .andReturn();

        JsonNode onlineData = objectMapper.readTree(onlineRes.getResponse().getContentAsString(StandardCharsets.UTF_8)).get("duLieu");
        assertNotEquals(codData.get("quoteToken").asText(), onlineData.get("quoteToken").asText());
    }

    @Test
    void doiGioHangHoacPhuongThucThanhToanLamThayDoiBaoGia() throws Exception {
        BienTheSanPhamEntity skuNhe = taoBienTheMau("SKU-NHE-" + UUID.randomUUID().toString().substring(0, 6), 300, 120000);
        BienTheSanPhamEntity skuNang = taoBienTheMau("SKU-NANG-" + UUID.randomUUID().toString().substring(0, 6), 800, 260000);

        // 1. Giỏ ban đầu: 1 x skuNhe (300g + 100g = 400g), COD -> 32.000₫
        JsonNode baoGia1 = goiBaoGiaVaDocDuLieu(Map.of(
                "tinhThanhId", tinh.getId(),
                "phuongXaId", phuongXa.getId(),
                "diaChiChiTiet", "12 Lê Đại Hành",
                "maHangVanChuyen", "GHN",
                "phuongThucThanhToan", "COD",
                "danhSachDongHang", List.of(Map.of("bienTheId", skuNhe.getId(), "soLuong", 1))
        ));
        assertEquals(400, baoGia1.get("khoiLuongGram").asInt());
        assertEquals(32000, baoGia1.get("phiVanChuyen").asInt());

        // 2. Đổi giỏ hàng (tăng số lượng / thêm SKU nặng: 300*1 + 800*1 + 100 = 1200g > 1000g) -> phí tăng 42.000₫ & đổi quoteToken
        JsonNode baoGia2 = goiBaoGiaVaDocDuLieu(Map.of(
                "tinhThanhId", tinh.getId(),
                "phuongXaId", phuongXa.getId(),
                "diaChiChiTiet", "12 Lê Đại Hành",
                "maHangVanChuyen", "GHN",
                "phuongThucThanhToan", "COD",
                "danhSachDongHang", List.of(
                        Map.of("bienTheId", skuNhe.getId(), "soLuong", 1),
                        Map.of("bienTheId", skuNang.getId(), "soLuong", 1)
                )
        ));
        assertEquals(1200, baoGia2.get("khoiLuongGram").asInt());
        assertEquals(42000, baoGia2.get("phiVanChuyen").asInt());
        assertNotEquals(baoGia1.get("quoteToken").asText(), baoGia2.get("quoteToken").asText());

        // 3. Đổi phương thức thanh toán từ COD -> ONLINE trên cùng giỏ hàng nặng -> phí đổi sang 39.000₫ & đổi quoteToken
        JsonNode baoGia3 = goiBaoGiaVaDocDuLieu(Map.of(
                "tinhThanhId", tinh.getId(),
                "phuongXaId", phuongXa.getId(),
                "diaChiChiTiet", "12 Lê Đại Hành",
                "maHangVanChuyen", "GHN",
                "phuongThucThanhToan", "ONLINE",
                "danhSachDongHang", List.of(
                        Map.of("bienTheId", skuNhe.getId(), "soLuong", 1),
                        Map.of("bienTheId", skuNang.getId(), "soLuong", 1)
                )
        ));
        assertEquals(39000, baoGia3.get("phiVanChuyen").asInt());
        assertNotEquals(baoGia2.get("quoteToken").asText(), baoGia3.get("quoteToken").asText());
    }

    @Test
    void datHangVoiQuoteTokenHetHanTraVeMaLoiRoRang() throws Exception {
        VanChuyenService dichVuHetHan = new VanChuyenService(
                phuongXaRepository,
                cauHinhHangRepository,
                quyDoiKienHangService,
                noiBoCongVanChuyen,
                List.of(noiBoCongVanChuyen),
                objectMapper, new org.springframework.mock.env.MockEnvironment().withProperty("spring.profiles.active", "test"),
                quoteSecret,
                -1
        );
        String expiredQuoteToken = dichVuHetHan
                .tinhPhiVanChuyen(tinh.getId(), phuongXa.getId(), "12 Lê Đại Hành")
                .quoteToken();

        String datHangBody = objectMapper.writeValueAsString(Map.of(
                "khoaIdempotency", UUID.randomUUID().toString(),
                "hoTenNguoiNhan", "Nguyễn Văn Test",
                "soDienThoai", "0987654321",
                "tinhThanhId", tinh.getId(),
                "phuongXaId", phuongXa.getId(),
                "diaChiChiTiet", "12 Lê Đại Hành",
                "ghiChuGiaoHang", "Test token het han",
                "quoteToken", expiredQuoteToken,
                "tongCodXacNhan", 265000,
                "danhSachDongHang", List.of(Map.of("bienTheId", bienThe.getId(), "soLuong", 2))
        ));

        mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datHangBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.thanhCong").value(false))
                .andExpect(jsonPath("$.maLoi").value("QUOTE_TOKEN_HET_HAN"))
                .andExpect(jsonPath("$.duLieu.yeuCauBaoGiaLai").value(true));
    }

    @Test
    void baoGiaTraVeHangKhongKhaDungKemLyDoCuThe() throws Exception {
        // Bật GHTK nhưng tắt hỗ trợ COD để kiểm chứng mã lý do KHONG_HO_TRO_COD, đồng thời tắt GHN để kiểm chứng DA_TAT_TRONG_QUAN_TRI
        CauHinhHangVanChuyenEntity ghn = cauHinhHangRepository.findByMaHang("GHN").orElseThrow();
        CauHinhHangVanChuyenEntity ghtk = cauHinhHangRepository.findByMaHang("GHTK").orElseThrow();
        boolean ghnBatCu = Boolean.TRUE.equals(ghn.getDangBat());
        boolean ghtkBatCu = Boolean.TRUE.equals(ghtk.getDangBat());
        boolean ghtkCodCu = Boolean.TRUE.equals(ghtk.getHoTroCod());

        try {
            ghn.setDangBat(false);
            cauHinhHangRepository.save(ghn);

            ghtk.setDangBat(true);
            ghtk.setHoTroCod(false);
            cauHinhHangRepository.save(ghtk);

            JsonNode codData = goiBaoGiaVaDocDuLieu(Map.of(
                    "tinhThanhId", tinh.getId(),
                    "phuongXaId", phuongXa.getId(),
                    "diaChiChiTiet", "12 Lê Đại Hành",
                    "phuongThucThanhToan", "COD",
                    "danhSachDongHang", List.of(Map.of("bienTheId", bienThe.getId(), "soLuong", 1))
            ));

            Map<String, String> lyDoTheoHangCod = new java.util.HashMap<>();
            codData.get("hangKhongKhaDung").forEach(n ->
                    lyDoTheoHangCod.put(n.get("maHang").asText(), n.get("maLyDo").asText()));
            assertEquals("DA_TAT_TRONG_QUAN_TRI", lyDoTheoHangCod.get("GHN"));
            assertEquals("KHONG_HO_TRO_COD", lyDoTheoHangCod.get("GHTK"));

            // Khi chuyển sang ONLINE, GHTK đi qua bước COD check và báo CHUA_CAU_HINH_KHOA vì ENV GHTK đang tắt
            JsonNode onlineData = goiBaoGiaVaDocDuLieu(Map.of(
                    "tinhThanhId", tinh.getId(),
                    "phuongXaId", phuongXa.getId(),
                    "diaChiChiTiet", "12 Lê Đại Hành",
                    "phuongThucThanhToan", "ONLINE",
                    "danhSachDongHang", List.of(Map.of("bienTheId", bienThe.getId(), "soLuong", 1))
            ));

            Map<String, String> lyDoTheoHangOnline = new java.util.HashMap<>();
            onlineData.get("hangKhongKhaDung").forEach(n ->
                    lyDoTheoHangOnline.put(n.get("maHang").asText(), n.get("maLyDo").asText()));
            assertEquals("DA_TAT_TRONG_QUAN_TRI", lyDoTheoHangOnline.get("GHN"));
            assertEquals("CHUA_CAU_HINH_KHOA", lyDoTheoHangOnline.get("GHTK"));
        } finally {
            ghn.setDangBat(ghnBatCu);
            cauHinhHangRepository.save(ghn);
            ghtk.setDangBat(ghtkBatCu);
            ghtk.setHoTroCod(ghtkCodCu);
            cauHinhHangRepository.save(ghtk);
        }
    }

    @Autowired
    private vn.nutridalat.backend.repository.TaiKhoanKhachHangRepository khachRepository;

    private org.springframework.test.web.servlet.request.RequestPostProcessor thanhVien() {
        return thanhVien(new vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity());
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor thanhVien(
            vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity entity) {
        var principal = new vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal(entity);
        var auth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
        return org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication(auth);
    }

    @Test
    void khachVangLaiChiNhanPhuongAnCuaHangVaKhongDoiCauHinh() throws Exception {
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("tinhThanhId", tinh.getId(),
                                "phuongXaId", phuongXa.getId(), "diaChiChiTiet", "12 Lê Đại Hành",
                                "maHangVanChuyen", "GHN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("NOI_BO"))
                .andExpect(jsonPath("$.duLieu.danhSachLuaChon").isEmpty());
        mockMvc.perform(put("/api/v1/quan-tri/van-chuyen/hang/GHN")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("fixture").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                        "DON_HANG_CAP_NHAT_TRANG_THAI")))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"dangHoatDong\":false}"))
                .andExpect(status().isForbidden());
    }

    private JsonNode goiBaoGiaVaDocDuLieu(Map<String, Object> body) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia").with(thanhVien())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString(StandardCharsets.UTF_8)).get("duLieu");
    }

    private BienTheSanPhamEntity taoBienTheMau(String sku, int khoiLuongGram, long giaBan) {
        SanPhamEntity sp = sanPhamRepository.findById(bienThe.getSanPhamId()).orElseThrow();
        BienTheSanPhamEntity bt = new BienTheSanPhamEntity();
        bt.setSanPhamId(sp.getId());
        bt.setSanPham(sp);
        bt.setTenBienThe("Gói " + khoiLuongGram + "g");
        bt.setSku(sku);
        bt.setGiaBan(BigDecimal.valueOf(giaBan));
        bt.setSoLuongTon(50);
        bt.setDangKinhDoanh(true);
        bt.setKhoiLuongGram(khoiLuongGram);
        return bienTheRepository.save(bt);
    }

    private static String tinhSha256Hex(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(input.getBytes(StandardCharsets.UTF_8)));
    }
}
