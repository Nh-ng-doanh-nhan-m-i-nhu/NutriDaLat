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

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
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

    private static final String GHN_WEBHOOK_SECRET = "test-ghn-webhook-secret";
    private static final String GHTK_WEBHOOK_SECRET = "test-ghtk-webhook-secret";

    @DynamicPropertySource
    static void registerGhnProps(DynamicPropertyRegistry registry) throws IOException {
        ensureMockGhnServerStarted();
        registry.add("nutridalat.van-chuyen.ghn.enabled", () -> "true");
        registry.add("nutridalat.van-chuyen.ghn.api-base-url", () -> "http://localhost:" + mockGhnPort);
        registry.add("nutridalat.van-chuyen.ghn.token", () -> "test-ghn-token");
        registry.add("nutridalat.van-chuyen.ghn.shop-id", () -> "123456");
        registry.add("nutridalat.van-chuyen.ghn.webhook-secret", () -> GHN_WEBHOOK_SECRET);
        registry.add("nutridalat.van-chuyen.ghtk.webhook-secret", () -> GHTK_WEBHOOK_SECRET);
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
    @Autowired private LanGiaoHangRepository lanGiaoHangRepository;
    @Autowired private NhatKyWebhookVanChuyenRepository nhatKyWebhookRepository;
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
        donCu = donHangRepository.save(donCu);

        mockMvc.perform(get("/api/v1/quan-tri/don-hang/" + donCu.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.maDonHang").value(donCu.getMaDonHang()))
                .andExpect(jsonPath("$.duLieu.maHangVanChuyen").value("NOI_BO"));
    }
}
