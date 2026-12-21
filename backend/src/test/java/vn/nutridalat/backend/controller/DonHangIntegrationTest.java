package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.donhang.*;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;
import vn.nutridalat.backend.service.VanChuyenService;
import vn.nutridalat.backend.service.ZaloPayClient;

import vn.nutridalat.backend.security.TaiKhoanPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "nutridalat.vietqr.live-enabled=true",
        "nutridalat.vietqr.bank-code=MB",
        "nutridalat.vietqr.sepay-webhook-enabled=true",
        "nutridalat.vietqr.sepay-webhook-api-key=khoa-sepay-hop-dong-chi-dung-trong-test",
        "nutridalat.vietqr.account-no=0123456789012",
        "nutridalat.vietqr.account-name=TAI KHOAN KIEM THU",
        "nutridalat.zalopay.enabled=true",
        "nutridalat.zalopay.sandbox=false",
        "nutridalat.zalopay.app-id=1234",
        "nutridalat.zalopay.key1=khoa-tao-don-kiem-thu",
        "nutridalat.zalopay.key2=khoa-thong-bao-kiem-thu",
        "nutridalat.zalopay.callback-url=https://nutridalat.example.invalid/api/v1/cong-khai/thanh-toan/zalopay/thong-bao",
        "nutridalat.zalopay.return-url=https://nutridalat.example.invalid/tra-cuu-don-hang?tuCongThanhToan=1"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "nutridalat.khach-hang.test-channel.enabled=true")
@Transactional
class DonHangIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private BienTheSanPhamRepository bienTheRepository;

    @Autowired
    private KhuVucVanChuyenRepository khuVucRepository;

    @Autowired
    private TinhThanhRepository tinhThanhRepository;

    @Autowired
    private PhuongXaRepository phuongXaRepository;

    @Autowired
    private BangPhiVanChuyenRepository bangPhiRepository;

    @Autowired
    private DonHangRepository donHangRepository;

    @Autowired
    private LichSuDonHangRepository lichSuDonHangRepository;

    @MockitoSpyBean
    private ZaloPayClient zaloPayClient;

    @Autowired
    private QuyenTruyCapDonHangRepository quyenTruyCapRepository;

    @Autowired
    private KhuyenMaiRepository khuyenMaiRepository;

    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;

    @Autowired
    private BienDongTonKhoRepository bienDongTonKhoRepository;

    @Autowired
    private TaiKhoanNoiBoRepository taiKhoanNoiBoRepository;

    @Autowired
    private TaiKhoanKhachHangRepository taiKhoanKhachHangRepository;

    @Autowired
    private NhanXetSanPhamRepository nhanXetRepository;

    @Test
    @DisplayName("Checkout gắn đơn vào tài khoản đã đăng nhập, giữ mua vãng lai và giới hạn đơn theo chủ")
    void donMoiGanChuTaiKhoanVaKhachVangLaiVanDatDuoc() throws Exception {
        String emailChuDon = "chu-don-" + UUID.randomUUID() + "@example.test";
        String emailNguoiKhac = "khach-khac-" + UUID.randomUUID() + "@example.test";
        String tokenChuDon = dangKyVaLayToken(emailChuDon, "090" + maDienThoaiNgauNhien());
        String tokenNguoiKhac = dangKyVaLayToken(emailNguoiKhac, "091" + maDienThoaiNgauNhien());

        String quoteToken = objectMapper.readTree(mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BaoGiaVanChuyenRequest(
                                testTinh.getId(), testPhuongXa.getId(), "12 Lê Đại Hành"))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString())
                .path("duLieu").path("quoteToken").asText();

        TaoDonHangRequest requestCuaKhach = new TaoDonHangRequest(
                UUID.randomUUID().toString(), "Khách đăng nhập", "0901234567",
                testTinh.getId(), testPhuongXa.getId(), "12 Lê Đại Hành", null,
                quoteToken, BigDecimal.valueOf(100000),
                List.of(new TaoDonHangRequest.DongHangDatDto(testBienThe.getId(), 1)));
        JsonNode ketQuaCuaKhach = objectMapper.readTree(mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .header("Authorization", tokenChuDon)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestCuaKhach)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        String maDonCuaKhach = ketQuaCuaKhach.path("duLieu").path("maDonHang").asText();
        DonHangEntity donCuaKhach = donHangRepository.findByMaDonHang(maDonCuaKhach).orElseThrow();
        Long idChuDon = taiKhoanKhachHangRepository.findByEmailIgnoreCase(emailChuDon).orElseThrow().getId();
        assertEquals(idChuDon, donCuaKhach.getTaiKhoanKhachHang().getId());

        mockMvc.perform(get("/api/v1/khach-hang/don-hang")
                        .header("Authorization", tokenChuDon))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.totalElements").value(1))
                .andExpect(jsonPath("$.duLieu.content[0].maDonHang").value(maDonCuaKhach));
        mockMvc.perform(get("/api/v1/khach-hang/don-hang/" + donCuaKhach.getId())
                        .header("Authorization", tokenNguoiKhac))
                .andExpect(status().isForbidden());

        TaoDonHangRequest requestVangLai = new TaoDonHangRequest(
                UUID.randomUUID().toString(), "Khách vãng lai", "0987654321",
                testTinh.getId(), testPhuongXa.getId(), "12 Lê Đại Hành", null,
                quoteToken, BigDecimal.valueOf(100000),
                List.of(new TaoDonHangRequest.DongHangDatDto(testBienThe.getId(), 1)));
        JsonNode ketQuaVangLai = objectMapper.readTree(mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestVangLai)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        DonHangEntity donVangLai = donHangRepository.findByMaDonHang(
                ketQuaVangLai.path("duLieu").path("maDonHang").asText()).orElseThrow();
        assertNull(donVangLai.getTaiKhoanKhachHang());
    }

    private SanPhamEntity testSanPham;
    private BienTheSanPhamEntity testBienThe;
    private TinhThanhEntity testTinh;
    private PhuongXaEntity testPhuongXa;

    @BeforeEach
    void setupTestData() {
        // 0. Tạo tài khoản nhân viên test phục vụ ghi sổ cái actor_tai_khoan_id
        TaiKhoanNoiBoEntity nv = new TaiKhoanNoiBoEntity();
        nv.setTenDangNhap("nv_banhang_cod_test");
        nv.setMatKhauHash("$2a$12$test");
        nv.setHoTen("Nhân Viên Bán Hàng Test");
        nv.setEmail("nv_banhang_test@nutridalat.vn");
        nv.setDangHoatDong(true);
        taiKhoanNoiBoRepository.save(nv);

        // 1. Tạo danh mục và sản phẩm
        DanhMucEntity dm = new DanhMucEntity();
        dm.setTen("Trà Atiso Đặc Sản");
        dm.setSlug("tra-atiso-dac-san-test");
        dm.setThuTu(1);
        dm.setDangHoatDong(true);
        DanhMucEntity savedDm = danhMucRepository.save(dm);

        SanPhamEntity sp = new SanPhamEntity();
        sp.setDanhMucId(savedDm.getId());
        sp.setTen("Trà Atiso Túi Lọc Thượng Hạng");
        sp.setSlug("tra-atiso-tui-loc-thuong-hang-test");
        sp.setMoTaNgan("Trà atiso Đà Lạt thanh nhiệt, tốt cho gan");
        sp.setTrangThai("CONG_KHAI");
        testSanPham = sanPhamRepository.save(sp);

        BienTheSanPhamEntity bt = new BienTheSanPhamEntity();
        bt.setSanPhamId(testSanPham.getId());
        bt.setTenBienThe("Hộp 20 túi lọc 40g");
        bt.setSku("TRA-ATISO-20TL-TEST");
        bt.setQuyCach("Hộp 40g (20 túi x 2g)");
        bt.setGiaBan(BigDecimal.valueOf(85000));
        bt.setSoLuongTon(50); // Đảm bảo > 10 và đủ đặt
        bt.setDangKinhDoanh(true);
        testBienThe = bienTheRepository.save(bt);

        // 2. Tạo đơn vị hành chính và bảng cước
        KhuVucVanChuyenEntity kv = new KhuVucVanChuyenEntity();
        kv.setMaVung("TAY_NGUYEN_TEST");
        kv.setTenVung("Tây Nguyên");
        KhuVucVanChuyenEntity savedKv = khuVucRepository.save(kv);

        TinhThanhEntity tt = new TinhThanhEntity();
        tt.setMa("LDG_TEST");
        tt.setTen("Lâm Đồng");
        testTinh = tinhThanhRepository.save(tt);

        PhuongXaEntity px = new PhuongXaEntity();
        px.setMa("DALAT_P1_TEST");
        px.setTen("Phường 1");
        px.setTinhThanhId(testTinh.getId());
        px.setKhuVucVanChuyenId(savedKv.getId());
        px.setTinhThanh(testTinh);
        px.setKhuVucVanChuyen(savedKv);
        testPhuongXa = phuongXaRepository.save(px);

        BangPhiVanChuyenEntity bp = new BangPhiVanChuyenEntity();
        bp.setLoaiQuyTac("FALLBACK_ZONE");
        bp.setPhamVi("PHUONG_XA");
        bp.setPhuongXaId(testPhuongXa.getId());
        bp.setPhi(BigDecimal.valueOf(15000));
        bp.setSoNgayMin((short) 1);
        bp.setSoNgayMax((short) 2);
        bp.setHieuLucTu(OffsetDateTime.now().minusDays(1));
        bp.setDangApDung(true);
        bangPhiRepository.save(bp);
    }

    @Test
    @DisplayName("Chu trình đơn hàng hoàn chỉnh: Báo giá -> Đặt COD -> Tra cứu Bill che SĐT -> Xác nhận trừ tồn -> Bàn giao -> Giao thành công -> Nhận xét 24h")
    @WithMockUser(username = "nv_banhang_cod_test", authorities = {
            "DON_HANG_XEM", "DON_HANG_XAC_NHAN", "DON_HANG_CAP_NHAT_TRANG_THAI",
            "DON_HANG_XAC_NHAN_GIAO", "DON_HANG_HUY"
    })
    void chuTrinhDonHangHoanChinh() throws Exception {
        // BƯỚC 1: Báo giá vận chuyển công khai
        BaoGiaVanChuyenRequest baoGiaReq = new BaoGiaVanChuyenRequest(
                testTinh.getId(),
                testPhuongXa.getId(),
                "12 Lê Đại Hành"
        );

        MvcResult baoGiaResult = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(baoGiaReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.phiVanChuyen").value(15000))
                .andExpect(jsonPath("$.duLieu.quoteToken").isNotEmpty())
                .andReturn();

        JsonNode jsonBaoGia = objectMapper.readTree(baoGiaResult.getResponse().getContentAsString());
        String quoteToken = jsonBaoGia.get("duLieu").get("quoteToken").asText();

        // BƯỚC 2: Đặt hàng COD
        String idempotencyKey = UUID.randomUUID().toString();
        TaoDonHangRequest datHangReq = new TaoDonHangRequest(
                idempotencyKey,
                "Nguyễn Văn An",
                "0987654321",
                testTinh.getId(),
                testPhuongXa.getId(),
                "12 Lê Đại Hành",
                "Giao giờ hành chính giúp tôi",
                quoteToken,
                BigDecimal.valueOf(185000), // Tổng COD = 170.000 + 15.000
                List.of(new TaoDonHangRequest.DongHangDatDto(testBienThe.getId(), 2))
        );

        String email = "vong-doi-" + UUID.randomUUID() + "@example.test";
        dangKyVaLayToken(email, "090" + maDienThoaiNgauNhien());
        var khach = new vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal(
                taiKhoanKhachHangRepository.findByEmailIgnoreCase(email).orElseThrow());
        var chuDon = new UsernamePasswordAuthenticationToken(khach, null, khach.getAuthorities());
        MvcResult datHangResult = mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .with(authentication(chuDon))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datHangReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.maDonHang").value(startsWith("NDL-")))
                .andExpect(jsonPath("$.duLieu.billToken").isNotEmpty())
                .andExpect(jsonPath("$.duLieu.tongCod").value(185000))
                .andReturn();

        JsonNode jsonDatHang = objectMapper.readTree(datHangResult.getResponse().getContentAsString());
        String rawBillToken = jsonDatHang.get("duLieu").get("billToken").asText();
        String maDonHang = jsonDatHang.get("duLieu").get("maDonHang").asText();

        // Lấy ID đơn hàng từ DB
        DonHangEntity donHang = donHangRepository.findByMaDonHang(maDonHang).orElseThrow();
        Long donHangId = donHang.getId();

        mockMvc.perform(post("/api/v1/cong-khai/don-hang/tra-cuu-so-dien-thoai")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"soDienThoai":"+84987654321"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.duLieu[0].maDonHang").value("**" + maDonHang.substring(maDonHang.length() - 3)))
                .andExpect(jsonPath("$.duLieu[0].hoTenNguoiNhan").value("**"))
                .andExpect(jsonPath("$.duLieu[0].soDienThoai").value("**"))
                .andExpect(jsonPath("$.duLieu[0].diaChi").value("**"))
                .andExpect(jsonPath("$.duLieu[0].tongCod").doesNotExist())
                .andExpect(jsonPath("$.duLieu[0].billToken").doesNotExist())
                .andExpect(jsonPath("$.duLieu[0].danhSachDongHang").doesNotExist());

        // BƯỚC 3: Tra cứu Bill công khai qua Token an toàn (D-02, SEC-013)
        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu")
                        .with(authentication(chuDon)).param("token", rawBillToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.maDonHang").value(maDonHang))
                .andExpect(jsonPath("$.duLieu.soDienThoaiMasked").value("098***4321")) // Che bảo mật
                .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_XAC_NHAN"))
                .andExpect(jsonPath("$.duLieu.danhSachDongHang", hasSize(1)));

        // BƯỚC 4: Nhân viên gọi điện xác nhận và trừ tồn kho (DB-T01, DB-T02)
        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + donHangId + "/xac-nhan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true));

        // Kiểm tra tồn kho đã bị trừ từ 50 xuống 48
        BienTheSanPhamEntity btSauXacNhan = bienTheRepository.findById(testBienThe.getId()).orElseThrow();
        assertEquals(48, btSauXacNhan.getSoLuongTon(), "Tồn kho phải giảm từ 50 xuống 48");

        // BƯỚC 5: Bàn giao bưu tá
        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + donHangId + "/ban-giao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true));

        // BƯỚC 6: Bưu tá giao thành công -> Kích hoạt Review Grant 24h
        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + donHangId + "/giao-thanh-cong"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true));

        // BƯỚC 7: Bill không cấp quyền nhận xét. Chủ đơn gửi nhận xét từ tài khoản.
        MvcResult traCuuSauGiao = mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu")
                        .with(authentication(chuDon)).param("token", rawBillToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("GIAO_THANH_CONG"))
                .andExpect(jsonPath("$.duLieu.thoiDiemXacNhanThanhToan").isNotEmpty())
                .andExpect(jsonPath("$.duLieu.lichSuXuLy[*].trangThai", contains(
                        "CHO_XAC_NHAN", "DANG_CHUAN_BI", "DANG_GIAO", "GIAO_THANH_CONG")))
                .andExpect(jsonPath("$.duLieu.lichSuXuLy[*].actorTaiKhoanId").doesNotExist())
                .andExpect(jsonPath("$.duLieu.danhSachDongHang[0].reviewToken").doesNotExist())
                .andReturn();

        JsonNode jsonSauGiao = objectMapper.readTree(traCuuSauGiao.getResponse().getContentAsString());
        JsonNode firstItem = jsonSauGiao.get("duLieu").get("danhSachDongHang").get(0);
        Long chiTietDonHangId = firstItem.get("chiTietDonHangId").asLong();
        assertNotNull(chiTietDonHangId);

        String guiNhanXet = "/api/v1/khach-hang/don-hang/" + donHangId + "/dong-hang/" + chiTietDonHangId + "/nhan-xet";
        String noiDung = "{\"noiDung\":\"Sản phẩm đúng mô tả và được đóng gói tốt.\"}";
        mockMvc.perform(post("/api/v1/cong-khai/nhan-xet").contentType(MediaType.APPLICATION_JSON).content(noiDung))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(guiNhanXet).with(authentication(chuDon)).contentType(MediaType.APPLICATION_JSON).content(noiDung))
                .andExpect(status().isCreated());
        mockMvc.perform(post(guiNhanXet).with(authentication(chuDon)).contentType(MediaType.APPLICATION_JSON).content(noiDung))
                .andExpect(status().isForbidden());
        Long nhanXetId = nhanXetRepository.findAll().stream()
                .filter(nx -> chiTietDonHangId.equals(nx.getChiTietDonHangId())).findFirst().orElseThrow().getId();
        var principal = new TaiKhoanPrincipal(taiKhoanNoiBoRepository.findByTenDangNhap("nv_banhang_cod_test")
                .orElseThrow());
        var auth = new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority("DANH_GIA_KIEM_DUYET")));
        String urlKiemDuyet = "/api/v1/quan-tri/nhan-xet/" + nhanXetId + "/kiem-duyet";

        mockMvc.perform(put(urlKiemDuyet).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"DA_DUYET\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/quan-tri/nhan-xet").with(authentication(auth))
                        .param("trangThai", "KHONG_HOP_LE"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put(urlKiemDuyet).with(authentication(auth)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"TU_CHOI\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put(urlKiemDuyet).with(authentication(auth)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"DA_DUYET\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("DA_DUYET"));
        mockMvc.perform(put(urlKiemDuyet).with(authentication(auth)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"DA_DUYET\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(authorities = "DON_HANG_XAC_NHAN")
    void vietQrChiXacNhanDonSauKhiQuanTriVienDoiSoatDuTien() throws Exception {
        var request = (com.fasterxml.jackson.databind.node.ObjectNode) objectMapper.valueToTree(
                taoYeuCauCod(layQuoteCod(), "12 Lê Đại Hành"));
        request.put("phuongThucThanhToan", "VIETQR");
        var ketQua = mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isCreated()).andReturn();
        var bill = objectMapper.readTree(ketQua.getResponse().getContentAsString()).get("duLieu");
        var don = donHangRepository.findByMaDonHang(bill.get("maDonHang").asText()).orElseThrow();
        String token = bill.get("billToken").asText();
        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.thoiDiemXacNhanThanhToan").doesNotExist())
                .andExpect(jsonPath("$.duLieu.lichSuXuLy[*].trangThai", contains("CHO_XAC_NHAN")));
        String xemQr = "/api/v1/cong-khai/thanh-toan/vietqr/ma-qr";
        String quyenBill = objectMapper.writeValueAsString(java.util.Map.of("token", token));

        mockMvc.perform(post(xemQr).contentType(MediaType.APPLICATION_JSON).content("{\"token\":\"sai\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(xemQr).contentType(MediaType.APPLICATION_JSON).content(quyenBill))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.duLieu.nganHang").value("MB Bank"))
                .andExpect(jsonPath("$.duLieu.soTaiKhoan").value("0123456789012"))
                .andExpect(jsonPath("$.duLieu.soTien").value(don.getTongCod().intValueExact()))
                .andExpect(jsonPath("$.duLieu.anhQr", startsWith("data:image/png;base64,")));

        mockMvc.perform(put("/api/v1/quan-tri/don-hang/{id}/xac-nhan", don.getId()))
                .andExpect(status().isBadRequest());
        String doiSoat = "/api/v1/quan-tri/don-hang/" + don.getId() + "/xac-nhan-vietqr";
        String dungTien = objectMapper.writeValueAsString(Map.of("soTienThucNhan", don.getTongCod(), "maGiaoDich", "GD-KIEM-THU"));
        mockMvc.perform(post(doiSoat).contentType(MediaType.APPLICATION_JSON).content(dungTien))
                .andExpect(status().isForbidden());

        var actor = taiKhoanNoiBoRepository.findByTenDangNhap("nv_banhang_cod_test").orElseThrow();
        var admin = new UsernamePasswordAuthenticationToken(new TaiKhoanPrincipal(actor), null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("DON_HANG_XAC_NHAN")));
        mockMvc.perform(post(doiSoat).with(authentication(admin)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"soTienThucNhan\":1,\"maGiaoDich\":\"GD-KIEM-THU\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post(doiSoat).with(authentication(admin)).contentType(MediaType.APPLICATION_JSON).content(dungTien))
                .andExpect(status().isOk());
        mockMvc.perform(post(doiSoat).with(authentication(admin)).contentType(MediaType.APPLICATION_JSON).content(dungTien))
                .andExpect(status().isConflict());
        mockMvc.perform(post(xemQr).contentType(MediaType.APPLICATION_JSON).content(quyenBill))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.thoiDiemXacNhanThanhToan").isNotEmpty())
                .andExpect(jsonPath("$.duLieu.lichSuXuLy[*].trangThai", contains("CHO_XAC_NHAN", "DANG_CHUAN_BI")));
        var daXacNhan = donHangRepository.findById(don.getId()).orElseThrow();
        assertEquals("DA_THANH_TOAN", daXacNhan.getTrangThaiThanhToan());
        assertEquals("DANG_CHUAN_BI", daXacNhan.getTrangThai());
        assertEquals(49, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());
    }


    @Test
    void sePayDoiSoatTuDongDungDonDungTienVaKhongTruTonHaiLan() throws Exception {
        var bill = taoDonVietQrSePay();
        var don = donHangRepository.findByMaDonHang(bill.path("maDonHang").asText()).orElseThrow();
        var payload = suKienSePay(don);
        guiSePay(payload, "Apikey sai").andExpect(status().isUnauthorized());
        payload.put("accountNumber", "1111111111");
        guiSePay(payload, "Apikey " + KHOA_SEPAY_THU).andExpect(status().isOk())
                .andExpect(jsonPath("$.ketQua").value("SAI_TAI_KHOAN"));
        payload.put("accountNumber", "0123456789012");
        payload.put("transferAmount", 1);
        guiSePay(payload, "Apikey " + KHOA_SEPAY_THU).andExpect(status().isOk())
                .andExpect(jsonPath("$.ketQua").value("SAI_SO_TIEN"));
        assertEquals("CHO_THANH_TOAN", don.getTrangThaiThanhToan());
        assertEquals(50, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());

        payload.put("transferAmount", don.getTongCod());
        guiSePay(payload, "Apikey " + KHOA_SEPAY_THU).andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.ketQua").value("DA_XAC_NHAN"));
        guiSePay(payload, "Apikey " + KHOA_SEPAY_THU).andExpect(status().isOk())
                .andExpect(jsonPath("$.ketQua").value("GIAO_DICH_TRUNG"));
        assertEquals(49, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());
        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("token", bill.path("billToken").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThaiThanhToan").value("DA_THANH_TOAN"))
                .andExpect(jsonPath("$.duLieu.trangThai").value("DANG_CHUAN_BI"));
    }

    @Test
    void sePayDaNhanTienNhungChoXuLyKhiTonKhoKhongDu() throws Exception {
        var bill = taoDonVietQrSePay();
        var don = donHangRepository.findByMaDonHang(bill.path("maDonHang").asText()).orElseThrow();
        var bienThe = bienTheRepository.findById(testBienThe.getId()).orElseThrow();
        bienThe.setSoLuongTon(10);
        bienTheRepository.saveAndFlush(bienThe);

        guiSePay(suKienSePay(don), "Apikey " + KHOA_SEPAY_THU).andExpect(status().isOk())
                .andExpect(jsonPath("$.ketQua").value("DA_NHAN_TIEN_CHO_KHO"));
        assertEquals("DA_THANH_TOAN", don.getTrangThaiThanhToan());
        assertEquals("CHO_XAC_NHAN", don.getTrangThai());
        assertEquals(10, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());
    }

    private static final String KHOA_SEPAY_THU = "khoa-sepay-hop-dong-chi-dung-trong-test";

    private JsonNode taoDonVietQrSePay() throws Exception {
        var request = (com.fasterxml.jackson.databind.node.ObjectNode) objectMapper.valueToTree(
                taoYeuCauCod(layQuoteCod(), "12 Le Dai Hanh"));
        request.put("phuongThucThanhToan", "VIETQR");
        var result = mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsByteArray()).path("duLieu");
    }

    private com.fasterxml.jackson.databind.node.ObjectNode suKienSePay(DonHangEntity don) {
        String transactionDate = don.getCreatedAt().atZoneSameInstant(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
                .format(java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss"));
        return objectMapper.createObjectNode()
                .put("gateway", "MBBank")
                .put("accountNumber", "0123456789012")
                .put("transferType", "in")
                .put("content", "CHUYEN KHOAN " + don.getMaDonHang().replace("-", ""))
                .put("referenceCode", "FT" + UUID.randomUUID().toString().substring(0, 12))
                .put("transactionDate", transactionDate)
                .put("transferAmount", don.getTongCod());
    }

    private org.springframework.test.web.servlet.ResultActions guiSePay(JsonNode payload, String authorization)
            throws Exception {
        return mockMvc.perform(post("/api/v1/cong-khai/thanh-toan/sepay/thong-bao")
                .header("Authorization", authorization).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(payload)));
    }

    @Test
    @WithMockUser(username = "nv_banhang_cod_test", authorities = {"DON_HANG_XEM", "DON_HANG_XAC_NHAN"})
    void doiSoatZaloPayChiGhiNhanThongBaoHopLeVaKhongGhiNhanLap() throws Exception {
        String goc = "/api/v1/cong-khai/thanh-toan";
        mockMvc.perform(get(goc + "/phuong-thuc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu[*].ma", not(hasItem("ZALOPAY"))));

        var guiDon = objectMapper.valueToTree(taoYeuCauCod(layQuoteCod(), "12 Lê Đại Hành"));
        ((com.fasterxml.jackson.databind.node.ObjectNode) guiDon).put("phuongThucThanhToan", "ZALOPAY");
        mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(guiDon)))
                .andExpect(status().isBadRequest());

        // Mô phỏng đơn ZaloPay đã tồn tại trước khi ngừng nhận đơn mới.
        ((com.fasterxml.jackson.databind.node.ObjectNode) guiDon).put("phuongThucThanhToan", "COD");
        String lienKet = "https://gateway.zalopay.vn/kiem-thu";
        doReturn(lienKet).when(zaloPayClient).taoLienKet(any(DonHangEntity.class));
        var daDat = mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(guiDon)))
                .andExpect(status().isCreated()).andReturn();
        var bill = objectMapper.readTree(daDat.getResponse().getContentAsByteArray()).path("duLieu");
        var don = donHangRepository.findByMaDonHang(bill.path("maDonHang").asText()).orElseThrow();
        don.setPhuongThucThanhToan("ZALOPAY");
        don.setThanhToanMaPhien("PHIEN-ZALOPAY-KIEM-THU");
        don.setThanhToanTrangThai("CHO_THANH_TOAN");
        don.setThanhToanHetHanAt(OffsetDateTime.now().plusMinutes(15));
        donHangRepository.saveAndFlush(don);
        String token = objectMapper.writeValueAsString(Map.of("token", bill.path("billToken").asText()));

        mockMvc.perform(post(goc + "/tao-phien").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"khong-hop-le\"}"))
                .andExpect(status().isForbidden());


        for (int lan = 0; lan < 2; lan++) {
            mockMvc.perform(post(goc + "/tao-phien").contentType(MediaType.APPLICATION_JSON).content(token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.duLieu.lienKet").value(lienKet));
        }
        verify(zaloPayClient, times(1)).taoLienKet(any(DonHangEntity.class));
        don.setThanhToanHetHanAt(OffsetDateTime.now().minusMinutes(1));
        donHangRepository.saveAndFlush(don);
        mockMvc.perform(post(goc + "/phien").contentType(MediaType.APPLICATION_JSON).content(token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.duLieu.trangThai").value("HET_HAN"))
                .andExpect(jsonPath("$.duLieu.lienKet").doesNotExist());
        mockMvc.perform(post(goc + "/tao-phien").contentType(MediaType.APPLICATION_JSON).content(token))
                .andExpect(status().isGone());

        long tongTien = don.getTongCod().longValueExact();
        String saiTien = objectMapper.writeValueAsString(Map.of("app_id", 1234,
                "app_trans_id", don.getThanhToanMaPhien(), "amount", tongTien - 1, "zp_trans_id", 123456));
        guiThongBaoZaloPay(goc, saiTien, kyThongBaoKiemThu(saiTien), 2);
        String dungTien = objectMapper.writeValueAsString(Map.of("app_id", 1234,
                "app_trans_id", don.getThanhToanMaPhien(), "amount", tongTien, "zp_trans_id", 123456));
        guiThongBaoZaloPay(goc, dungTien, "chu-ky-sai", 2);
        assertEquals("CHO_THANH_TOAN", don.getTrangThaiThanhToan());

        guiThongBaoZaloPay(goc, dungTien, kyThongBaoKiemThu(dungTien), 1);
        var capNhatDau = don.getUpdatedAt();
        guiThongBaoZaloPay(goc, dungTien, kyThongBaoKiemThu(dungTien), 1);
        assertEquals(capNhatDau, don.getUpdatedAt());
        assertEquals("DA_THANH_TOAN", don.getTrangThaiThanhToan());
        assertEquals("123456", don.getThanhToanMaGiaoDich());
        assertEquals("CHO_XAC_NHAN", don.getTrangThai());
        assertEquals(50, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());
        assertEquals(1, lichSuDonHangRepository.findByDonHangIdOrderByCreatedAtDesc(don.getId()).stream()
                .filter(lichSu -> "DOI_SOAT_THANH_TOAN".equals(lichSu.getHanhDong()))
                .count());

        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("token", bill.path("billToken").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThaiThanhToan").value("DA_THANH_TOAN"))
                .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_XAC_NHAN"));
        String quanTri = "/api/v1/quan-tri/don-hang/" + don.getId();
        mockMvc.perform(get(quanTri)).andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThaiThanhToan").value("DA_THANH_TOAN"));
        mockMvc.perform(put(quanTri + "/xac-nhan")).andExpect(status().isOk());
        mockMvc.perform(get(quanTri)).andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("DANG_CHUAN_BI"));
        assertEquals(49, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());
    }

    private void guiThongBaoZaloPay(String goc, String data, String mac, int ma) throws Exception {
        String thongBao = objectMapper.writeValueAsString(Map.of("data", data, "mac", mac, "type", 1));
        mockMvc.perform(post(goc + "/zalopay/thong-bao").contentType(MediaType.APPLICATION_JSON).content(thongBao))
                .andExpect(status().isOk()).andExpect(jsonPath("$.return_code").value(ma));
    }

    private String kyThongBaoKiemThu(String duLieu) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("khoa-thong-bao-kiem-thu".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(duLieu.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("Hủy đơn hàng ở trạng thái Đang chuẩn bị phải hoàn trả tồn kho đầy đủ")
    @WithMockUser(username = "nv_banhang_cod_test", authorities = {
            "DON_HANG_XEM", "DON_HANG_XAC_NHAN", "DON_HANG_HUY"
    })
    void huyDonHangPhaiHoanTonKho() throws Exception {
        // 1. Báo giá
        BaoGiaVanChuyenRequest baoGiaReq = new BaoGiaVanChuyenRequest(
                testTinh.getId(), testPhuongXa.getId(), "45 Phan Đình Phùng"
        );
        MvcResult bz = mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(baoGiaReq)))
                .andExpect(status().isOk())
                .andReturn();
        String quoteToken = objectMapper.readTree(bz.getResponse().getContentAsString())
                .get("duLieu").get("quoteToken").asText();

        // 2. Tạo đơn
        TaoDonHangRequest datReq = new TaoDonHangRequest(
                UUID.randomUUID().toString(),
                "Trần Thị Bích",
                "0912345678",
                testTinh.getId(),
                testPhuongXa.getId(),
                "45 Phan Đình Phùng",
                "Giao buổi sáng",
                quoteToken,
                BigDecimal.valueOf(440000), // 5 hộp * 85000 + 15000
                List.of(new TaoDonHangRequest.DongHangDatDto(testBienThe.getId(), 5))
        );
        MvcResult orderRes = mockMvc.perform(post("/api/v1/cong-khai/don-hang")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datReq)))
                .andExpect(status().isCreated())
                .andReturn();

        String maDonHang = objectMapper.readTree(orderRes.getResponse().getContentAsString())
                .get("duLieu").get("maDonHang").asText();
        DonHangEntity donHang = donHangRepository.findByMaDonHang(maDonHang).orElseThrow();

        // 3. Xác nhận đơn -> Tồn kho giảm từ 50 xuống 45
        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + donHang.getId() + "/xac-nhan"))
                .andExpect(status().isOk());

        BienTheSanPhamEntity btSauXacNhan = bienTheRepository.findById(testBienThe.getId()).orElseThrow();
        assertEquals(45, btSauXacNhan.getSoLuongTon());

        // 4. Hủy đơn hàng kèm lý do bắt buộc (BR-018)
        XuLyDonHangRequest huyReq = new XuLyDonHangRequest("Khách hàng bận đi công tác đột xuất");
        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + donHang.getId() + "/huy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(huyReq)))
                .andExpect(status().isOk());

        // 5. Kiểm tra tồn kho được hoàn trả lại đúng 50
        BienTheSanPhamEntity btSauHuy = bienTheRepository.findById(testBienThe.getId()).orElseThrow();
        assertEquals(50, btSauHuy.getSoLuongTon(), "Tồn kho phải được hoàn trả về 50 sau khi hủy");

        // 6. Kiểm tra trạng thái đơn là DA_HUY
        DonHangEntity donHangSauHuy = donHangRepository.findById(donHang.getId()).orElseThrow();
        assertEquals("DA_HUY", donHangSauHuy.getTrangThai());
    }
    @Test
    void billCanQuyenHopLeVaKhachYeuCauHuyQuaCuaHang() throws Exception {
        var yeuCau = taoYeuCauCod(layQuoteCod(), "12 Lê Đại Hành");
        var bill = objectMapper.readTree(guiDonCod(yeuCau).andExpect(status().isCreated()).andReturn()
                .getResponse().getContentAsString()).get("duLieu");
        String maDonHang = bill.get("maDonHang").asText();
        String token = bill.get("billToken").asText();

        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("maDonHang", maDonHang))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.duLieu").doesNotExist());
        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("token", token)
                        .param("maDonHang", "MA_DON_KHAC"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.duLieu").doesNotExist());
        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("token", token).param("maDonHang", maDonHang))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"));

        mockMvc.perform(post("/api/v1/cong-khai/don-hang/huy").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(java.util.Map.of("maDonHang", maDonHang, "lyDo", "Yêu cầu hủy"))))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.maLoi").value("LIEN_HE_DE_HUY_DON"));
        DonHangEntity donHang = donHangRepository.findByMaDonHang(maDonHang).orElseThrow();
        assertEquals("CHO_XAC_NHAN", donHang.getTrangThai());
        assertEquals(50, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());

        var grant = quyenTruyCapRepository.findByDonHangIdAndMucDich(donHang.getId(), "XEM_DON").orElseThrow();
        grant.setExpiresAt(OffsetDateTime.now().minusMinutes(1));
        quyenTruyCapRepository.saveAndFlush(grant);
        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("token", token))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.duLieu").doesNotExist());

        grant.setExpiresAt(OffsetDateTime.now().plusMinutes(1));
        grant.setRevokedAt(OffsetDateTime.now());
        quyenTruyCapRepository.saveAndFlush(grant);
        mockMvc.perform(get("/api/v1/cong-khai/don-hang/tra-cuu").param("token", token))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.duLieu").doesNotExist());
    }

    @Test
    void guiLaiCungYeuCauKhongTaoHaiDonVaDoiDiaChiTra409() throws Exception {
        var yeuCau = taoYeuCauCod(layQuoteCod(), "12 Lê Đại Hành");
        var daDat = objectMapper.readTree(guiDonCod(yeuCau).andExpect(status().isCreated()).andReturn()
                .getResponse().getContentAsString()).get("duLieu");
        long tongSoDon = donHangRepository.count();
        guiDonCod(yeuCau).andExpect(status().isCreated())
                .andExpect(jsonPath("$.duLieu.maDonHang").value(daDat.get("maDonHang").asText()))
                .andExpect(jsonPath("$.duLieu.billToken").value(""));

        var noiDungKhac = objectMapper.valueToTree(yeuCau);
        ((com.fasterxml.jackson.databind.node.ObjectNode) noiDungKhac).put("diaChiChiTiet", "14 Lê Đại Hành");
        mockMvc.perform(post("/api/v1/cong-khai/don-hang").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(noiDungKhac)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.maLoi").value("YEU_CAU_TRUNG_LAP"));
        assertEquals(tongSoDon, donHangRepository.count());
        assertEquals(50, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());
    }

    @Test
    void baoGiaQuaThoiHanKhongTheSuDung(
            @Autowired vn.nutridalat.backend.repository.CauHinhHangVanChuyenRepository cauHinhRepo,
            @Autowired vn.nutridalat.backend.service.vanchuyen.QuyDoiKienHangService quyDoiService,
            @Autowired vn.nutridalat.backend.service.vanchuyen.NoiBoCongVanChuyen noiBoCong
    ) {
        var dichVu = new VanChuyenService(phuongXaRepository, cauHinhRepo, quyDoiService,
                noiBoCong, List.of(noiBoCong), objectMapper, new org.springframework.mock.env.MockEnvironment().withProperty("spring.profiles.active", "test"),
                UUID.randomUUID().toString(), -1);
        String token = dichVu.tinhPhiVanChuyen(testTinh.getId(), testPhuongXa.getId(), "12 Lê Đại Hành").quoteToken();
        var loi = assertThrows(vn.nutridalat.backend.common.QuoteTokenHetHanException.class,
                () -> dichVu.giaiMaVaKiemTraQuoteToken(token));
        assertTrue(loi.getMessage().contains("hết hạn"));
    }

    @Test
    void datCodCoMaGiamGiaLuuSnapshotVaTinhLaiKhiMaBiTat() throws Exception {
        var hienTai = OffsetDateTime.now();
        var ma = khuyenMaiRepository.save(new KhuyenMaiEntity("TEST-COUPON", "Ưu đãi thử", null,
                BigDecimal.TEN, null, BigDecimal.ZERO, BigDecimal.valueOf(6_000),
                hienTai.minusDays(1), hienTai.plusDays(1), true));
        var guiDon = (com.fasterxml.jackson.databind.node.ObjectNode) objectMapper.valueToTree(taoYeuCauCod(layQuoteCod(), "12 Lê Đại Hành"));
        guiDon.put("maKhuyenMai", "test-coupon");
        guiDon.put("tongCodXacNhan", 94_000);

        var daDat = mockMvc.perform(post("/api/v1/cong-khai/don-hang").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(guiDon)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.duLieu.tongCod").value(94_000)).andReturn();
        String maDon = objectMapper.readTree(daDat.getResponse().getContentAsByteArray()).get("duLieu").get("maDonHang").asText();
        ma.setKichHoat(false);
        khuyenMaiRepository.saveAndFlush(ma);

        var daLuu = donHangRepository.findByMaDonHang(maDon).orElseThrow();
        assertEquals("TEST-COUPON", daLuu.getMaKhuyenMai());
        assertEquals(0, daLuu.getTienGiamGia().compareTo(BigDecimal.valueOf(6_000)));
        assertEquals(0, daLuu.getTongCod().compareTo(BigDecimal.valueOf(94_000)));
        assertEquals(50, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());

        guiDon.put("khoaIdempotency", UUID.randomUUID().toString());
        mockMvc.perform(post("/api/v1/cong-khai/don-hang").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(guiDon)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void khongChapNhanPhuongThucThanhToanVnpayChoDonMoi() throws Exception {
        var guiDon = (com.fasterxml.jackson.databind.node.ObjectNode) objectMapper.valueToTree(taoYeuCauCod(layQuoteCod(), "12 Lê Đại Hành"));
        guiDon.put("phuongThucThanhToan", "VNPAY");
        long soDon = donHangRepository.count();
        mockMvc.perform(post("/api/v1/cong-khai/don-hang").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(guiDon)))
                .andExpect(status().isBadRequest());
        assertEquals(soDon, donHangRepository.count());
    }

    @Test
    @DisplayName("DB-T04: Hủy đơn chờ xác nhận không tạo biến động kho")
    @WithMockUser(username = "nv_banhang_cod_test", authorities = "DON_HANG_HUY")
    void huyDonChuaXacNhanKhongHoanTon() throws Exception {
        var don = taoDonThu();
        long soBienDong = bienDongTonKhoRepository.count();

        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + don.getId() + "/huy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new XuLyDonHangRequest("Khách đổi ý"))))
                .andExpect(status().isOk());

        assertEquals("DA_HUY", donHangRepository.findById(don.getId()).orElseThrow().getTrangThai());
        assertEquals(50, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());
        assertEquals(soBienDong, bienDongTonKhoRepository.count());
    }

    @Test
    @DisplayName("DB-T13 và DB-T14: Phải còn trên 10 gói lúc đặt và lúc xác nhận")
    @WithMockUser(username = "nv_banhang_cod_test", authorities = "DON_HANG_XAC_NHAN")
    void bienTonLucDatVaXacNhan() throws Exception {
        testBienThe.setSoLuongTon(10);
        bienTheRepository.saveAndFlush(testBienThe);
        var datHang = taoYeuCauCod(layQuoteCod(), "12 Lê Đại Hành");
        long soDon = donHangRepository.count();
        guiDonCod(datHang).andExpect(status().isBadRequest());
        assertEquals(soDon, donHangRepository.count());

        testBienThe.setSoLuongTon(11);
        bienTheRepository.saveAndFlush(testBienThe);
        var don = taoDonThu();
        long soBienDong = bienDongTonKhoRepository.count();
        testBienThe.setSoLuongTon(10);
        bienTheRepository.saveAndFlush(testBienThe);

        mockMvc.perform(put("/api/v1/quan-tri/don-hang/" + don.getId() + "/xac-nhan"))
                .andExpect(status().isBadRequest());
        assertEquals("CHO_XAC_NHAN", donHangRepository.findById(don.getId()).orElseThrow().getTrangThai());
        assertEquals(10, bienTheRepository.findById(testBienThe.getId()).orElseThrow().getSoLuongTon());
        assertEquals(soBienDong, bienDongTonKhoRepository.count());
    }

    @Test
    @DisplayName("DB-T28: Chấp nhận cước 0 hợp lệ và từ chối khi biểu phí không còn hiệu lực")
    void cuocBangKhongKhacThieuBieuPhi() throws Exception {
        var quyTac = bangPhiRepository.timFallbackPhuongXa(testPhuongXa.getId()).orElseThrow();
        quyTac.setPhi(BigDecimal.ZERO);
        bangPhiRepository.saveAndFlush(quyTac);

        String token = layQuoteCod();
        var datHang = (com.fasterxml.jackson.databind.node.ObjectNode) objectMapper.valueToTree(taoYeuCauCod(token, "12 Lê Đại Hành"));
        datHang.put("tongCodXacNhan", 85000);
        mockMvc.perform(post("/api/v1/cong-khai/don-hang").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(datHang)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.duLieu.tongCod").value(85000));

        long soDon = donHangRepository.count();
        quyTac.setDangApDung(false);
        bangPhiRepository.saveAndFlush(quyTac);
        datHang.put("khoaIdempotency", UUID.randomUUID().toString());
        mockMvc.perform(post("/api/v1/cong-khai/don-hang").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(datHang)))
                .andExpect(status().isBadRequest());
        assertEquals(soDon, donHangRepository.count());
    }

    @Test
    @DisplayName("Danh sách đơn quản trị chạy được có và không có từ khóa")
    @WithMockUser(username = "nv_banhang_cod_test", authorities = "DON_HANG_XEM")
    void danhSachDonQuanTriChapNhanTuKhoaTuyChon() throws Exception {
        var don = taoDonThu();
        String api = "/api/v1/quan-tri/don-hang";

        mockMvc.perform(get(api))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.content[*].maDonHang", hasItem(don.getMaDonHang())));
        mockMvc.perform(get(api).param("tuKhoa", don.getMaDonHang().toLowerCase(java.util.Locale.ROOT)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.content", hasSize(1)))
                .andExpect(jsonPath("$.duLieu.content[0].maDonHang").value(don.getMaDonHang()));
    }

    private DonHangEntity taoDonThu() throws Exception {
        var ketQua = guiDonCod(taoYeuCauCod(layQuoteCod(), "12 Lê Đại Hành"))
                .andExpect(status().isCreated()).andReturn();
        String maDon = objectMapper.readTree(ketQua.getResponse().getContentAsByteArray()).get("duLieu").get("maDonHang").asText();
        return donHangRepository.findByMaDonHang(maDon).orElseThrow();
    }

    private String layQuoteCod() throws Exception {
        var yeuCau = new BaoGiaVanChuyenRequest(testTinh.getId(), testPhuongXa.getId(), "12 Lê Đại Hành");
        return objectMapper.readTree(mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(yeuCau)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString())
                .get("duLieu").get("quoteToken").asText();
    }

    private TaoDonHangRequest taoYeuCauCod(String quoteToken, String diaChi) {
        return new TaoDonHangRequest(UUID.randomUUID().toString(), "Người nhận thử nghiệm", "0987654321",
                testTinh.getId(), testPhuongXa.getId(), diaChi, "", quoteToken, BigDecimal.valueOf(100_000),
                List.of(new TaoDonHangRequest.DongHangDatDto(testBienThe.getId(), 1)));
    }

    private org.springframework.test.web.servlet.ResultActions guiDonCod(TaoDonHangRequest yeuCau) throws Exception {
        return mockMvc.perform(post("/api/v1/cong-khai/don-hang").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(yeuCau)));
    }

    private String dangKyVaLayToken(String email, String soDienThoai) throws Exception {
        String matKhau = "MatKhauKhachThuNghiem123";
        JsonNode dangKy = objectMapper.readTree(mockMvc.perform(post("/api/v1/khach-hang/dang-ky")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(java.util.Map.of(
                                "email", email,
                                "soDienThoai", soDienThoai,
                                "matKhau", matKhau,
                                "hoTen", "Khách kiểm thử"))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        mockMvc.perform(post("/api/v1/khach-hang/xac-minh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(java.util.Map.of(
                                "dinhDanh", email,
                                "kenh", "EMAIL",
                                "maXacMinh", dangKy.path("duLieu").path("maThuNghiem").asText()))))
                .andExpect(status().isOk());
        JsonNode dangNhap = objectMapper.readTree(mockMvc.perform(post("/api/v1/khach-hang/dang-nhap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(java.util.Map.of(
                                "dinhDanh", email, "matKhau", matKhau))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        return "Bearer " + dangNhap.path("duLieu").path("token").asText();
    }

    private String maDienThoaiNgauNhien() {
        return String.format("%07d", Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 10_000_000));
    }

    @Test
    void bieuPhiPhuongXaMoiDungChoBaoGiaVaGiuLichSu() throws Exception {
        var yeuCauTheoGiaCu = taoYeuCauCod(layQuoteCod(), "12 Lê Đại Hành");
        var truoc = bangPhiRepository.timFallbackPhuongXa(testPhuongXa.getId()).orElseThrow();
        var taiKhoan = taiKhoanNoiBoRepository.findByTenDangNhap("nv_banhang_cod_test").orElseThrow();
        var principal = new TaiKhoanPrincipal(taiKhoan);
        var auth = new UsernamePasswordAuthenticationToken(principal, null,
                List.of(new SimpleGrantedAuthority("PHI_VAN_CHUYEN_CAU_HINH")));
        var yeuCau = new QuanTriPhiVanChuyenController.LuuPhi(testTinh.getId(), testPhuongXa.getId(),
                BigDecimal.valueOf(23500), (short) 1, (short) 3);
        mockMvc.perform(put("/api/v1/quan-tri/phi-van-chuyen").with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(yeuCau)))
                .andExpect(status().isOk());
        assertFalse(truoc.getDangApDung());
        assertNotEquals(truoc.getId(), bangPhiRepository.timFallbackPhuongXa(testPhuongXa.getId()).orElseThrow().getId());
        var diaChi = new BaoGiaVanChuyenRequest(testTinh.getId(), testPhuongXa.getId(), "12 Trần Hưng Đạo");
        mockMvc.perform(post("/api/v1/cong-khai/van-chuyen/bao-gia")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(diaChi)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.duLieu.phiVanChuyen").value(23500));

        long tongSoDon = donHangRepository.count();
        guiDonCod(yeuCauTheoGiaCu).andExpect(status().isConflict())
                .andExpect(jsonPath("$.maLoi").value("XUNG_DOT_GIA_CUOC"))
                .andExpect(jsonPath("$.duLieu.tongCodCu").value(100_000))
                .andExpect(jsonPath("$.duLieu.tongCodMoi").value(108_500));
        assertEquals(tongSoDon, donHangRepository.count());
    }
}
