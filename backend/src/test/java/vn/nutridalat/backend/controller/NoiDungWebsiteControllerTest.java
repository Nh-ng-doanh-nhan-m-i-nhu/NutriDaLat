package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.auth.DangNhapRequest;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class NoiDungWebsiteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BaiVietRepository baiVietRepository;

    @Autowired
    private BannerRepository bannerRepository;

    @Autowired
    private CauHinhTrangChuRepository trangChuRepository;

    @Autowired
    private TaiKhoanNoiBoRepository taiKhoanRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private QuyenRepository quyenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private BaiVietEntity bvXuatBan;
    private BaiVietEntity bvBanNhap;
    private BaiVietEntity bvDaAn;
    private BaiVietEntity bvHenGioTuongLai;

    private BannerEntity bannerHienThi;
    private BannerEntity bannerDaAn;
    private BannerEntity bannerHetHan;
    private BannerEntity bannerChuaToiHan;

    @BeforeEach
    void thietLapDuLieuTest() {
        QuyenEntity qBaiViet = taoQuyen("BAI_VIET_QUAN_LY", "Quản lý bài viết");
        QuyenEntity qBanner = taoQuyen("BANNER_QUAN_LY", "Quản lý banner");
        QuyenEntity qTrangChu = taoQuyen("TRANG_CHU_QUAN_LY", "Quản lý trang chủ");
        QuyenEntity qTonKhoXem = taoQuyen("TON_KHO_XEM", "Xem tồn kho");

        VaiTroEntity vtAdmin = taoVaiTro("ADMIN", "Quản trị viên", Set.of(qBaiViet, qBanner, qTrangChu, qTonKhoXem));
        VaiTroEntity vtBanHang = taoVaiTro("NHAN_VIEN_BAN_HANG", "Nhân viên bán hàng", Set.of(qBaiViet, qBanner));
        VaiTroEntity vtKho = taoVaiTro("NHAN_VIEN_KHO", "Nhân viên kho", Set.of(qTonKhoXem));

        taoTaiKhoan("admin_nd_test", "Admin@123", vtAdmin);
        taoTaiKhoan("sales_nd_test", "NhanVien@123", vtBanHang);
        taoTaiKhoan("kho_nd_test", "NhanVien@123", vtKho);

        OffsetDateTime now = OffsetDateTime.now();
        bvXuatBan = taoBaiViet("Bài viết đã xuất bản", "bai-viet-xuat-ban-test", "XUAT_BAN", now.minusDays(1));
        bvBanNhap = taoBaiViet("Bài viết bản nháp", "bai-viet-ban-nhap-test", "BAN_NHAP", null);
        bvDaAn = taoBaiViet("Bài viết đã ẩn", "bai-viet-da-an-test", "AN", now.minusDays(2));
        bvHenGioTuongLai = taoBaiViet("Bài viết hẹn giờ tương lai", "bai-viet-tuong-lai-test", "XUAT_BAN", now.plusDays(2));

        bannerHienThi = taoBanner("Banner Hợp Lệ", "/images/banner-hop-le.jpg", true, now.minusDays(1), now.plusDays(3), 1);
        bannerDaAn = taoBanner("Banner Đã Ẩn", "/images/banner-an.jpg", false, now.minusDays(1), now.plusDays(3), 2);
        bannerHetHan = taoBanner("Banner Hết Hạn", "/images/banner-het-han.jpg", true, now.minusDays(5), now.minusHours(1), 3);
        bannerChuaToiHan = taoBanner("Banner Chưa Tới Hạn", "/images/banner-tuong-lai.jpg", true, now.plusDays(1), now.plusDays(5), 4);

        CauHinhTrangChuEntity ch = trangChuRepository.findByMaCauHinh("TRANG_CHU_CHINH")
                .orElseGet(() -> {
                    CauHinhTrangChuEntity moi = new CauHinhTrangChuEntity();
                    moi.setMaCauHinh("TRANG_CHU_CHINH");
                    return moi;
                });
        ch.setDuLieu("{\"bannerChinh\":{\"tieuDe\":\"Cao nguyên\",\"tieuDePhu\":\"trong từng món quà\",\"moTa\":\"Mô tả mặc định\"}}");
        ch.setVersion(1);
        trangChuRepository.save(ch);
    }

    @Test
    void baiVietCongKhaiChiTraBanDaXuatBanVaKhongLoBanNhapHoacAn() throws Exception {
        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/bai-viet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.content[*].slug", hasItem("bai-viet-xuat-ban-test")))
                .andExpect(jsonPath("$.duLieu.content[*].slug", not(hasItem("bai-viet-ban-nhap-test"))))
                .andExpect(jsonPath("$.duLieu.content[*].slug", not(hasItem("bai-viet-da-an-test"))))
                .andExpect(jsonPath("$.duLieu.content[*].slug", not(hasItem("bai-viet-tuong-lai-test"))));

        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/bai-viet/bai-viet-xuat-ban-test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.tieuDe").value("Bài viết đã xuất bản"));

        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/bai-viet/bai-viet-ban-nhap-test"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.maLoi").value("KHONG_TIM_THAY"));

        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/bai-viet/bai-viet-da-an-test"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.maLoi").value("KHONG_TIM_THAY"));

        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/bai-viet/bai-viet-tuong-lai-test"))
                .andExpect(status().isNotFound());
    }

    @Test
    void quanLyBaiVietKiemTraPhanQuyenXuatBanAnVaDuLieuAnToan() throws Exception {
        mockMvc.perform(get("/api/v1/quan-tri/noi-dung/bai-viet"))
                .andExpect(status().isUnauthorized());

        String tokenKho = layJwtToken("kho_nd_test", "NhanVien@123");
        mockMvc.perform(get("/api/v1/quan-tri/noi-dung/bai-viet")
                        .header("Authorization", "Bearer " + tokenKho))
                .andExpect(status().isForbidden());

        String tokenBanHang = layJwtToken("sales_nd_test", "NhanVien@123");

        // Chặn nội dung chứa script nguy hiểm
        NoiDungWebsiteController.BaiVietRequest reqXss = new NoiDungWebsiteController.BaiVietRequest(
                null, "Bài viết XSS", "bai-viet-xss", "Tóm tắt", "<script>alert(1)</script>", "/images/a.jpg", "BAN_NHAP"
        );
        mockMvc.perform(post("/api/v1/quan-tri/noi-dung/bai-viet")
                        .header("Authorization", "Bearer " + tokenBanHang)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqXss)))
                .andExpect(status().isBadRequest());

        // Tạo bài nháp -> kiểm tra công khai chưa thấy -> xuất bản -> thấy -> ẩn -> biến mất
        NoiDungWebsiteController.BaiVietRequest reqTao = new NoiDungWebsiteController.BaiVietRequest(
                null, "Cẩm nang trà Ô Long", "cam-nang-tra-o-long-moi", "Tóm tắt ngắn", "Nội dung hướng dẫn pha trà", "/images/tra.jpg", "BAN_NHAP"
        );
        MvcResult createRes = mockMvc.perform(post("/api/v1/quan-tri/noi-dung/bai-viet")
                        .header("Authorization", "Bearer " + tokenBanHang)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqTao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("BAN_NHAP"))
                .andReturn();

        Long baiMoiId = objectMapper.readTree(createRes.getResponse().getContentAsString()).path("duLieu").path("id").asLong();

        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/bai-viet/cam-nang-tra-o-long-moi"))
                .andExpect(status().isNotFound());

        // Xuất bản qua PATCH
        mockMvc.perform(patch("/api/v1/quan-tri/noi-dung/bai-viet/" + baiMoiId + "/trang-thai")
                        .header("Authorization", "Bearer " + tokenBanHang)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"XUAT_BAN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("XUAT_BAN"))
                .andExpect(jsonPath("$.duLieu.publishedAt").isNotEmpty());

        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/bai-viet/cam-nang-tra-o-long-moi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.tieuDe").value("Cẩm nang trà Ô Long"));

        // Sửa qua PUT và ẩn bài viết
        NoiDungWebsiteController.BaiVietRequest reqSua = new NoiDungWebsiteController.BaiVietRequest(
                baiMoiId, "Cẩm nang trà Ô Long (Cập nhật)", "cam-nang-tra-o-long-moi", "Tóm tắt mới", "Nội dung cập nhật", "/images/tra.jpg", "XUAT_BAN"
        );
        mockMvc.perform(put("/api/v1/quan-tri/noi-dung/bai-viet/" + baiMoiId)
                        .header("Authorization", "Bearer " + tokenBanHang)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqSua)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.tieuDe").value("Cẩm nang trà Ô Long (Cập nhật)"));

        mockMvc.perform(patch("/api/v1/quan-tri/noi-dung/bai-viet/" + baiMoiId + "/trang-thai")
                        .header("Authorization", "Bearer " + tokenBanHang)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"AN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("AN"));

        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/bai-viet/cam-nang-tra-o-long-moi"))
                .andExpect(status().isNotFound());
    }

    @Test
    void bannerCongKhaiVaQuanTriPhanQuyenAnHienVaThoiHan() throws Exception {
        // API công khai banner & trang chủ chỉ trả bannerHienThi
        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/banner"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu[*].id", hasItem(bannerHienThi.getId().intValue())))
                .andExpect(jsonPath("$.duLieu[*].id", not(hasItem(bannerDaAn.getId().intValue()))))
                .andExpect(jsonPath("$.duLieu[*].id", not(hasItem(bannerHetHan.getId().intValue()))))
                .andExpect(jsonPath("$.duLieu[*].id", not(hasItem(bannerChuaToiHan.getId().intValue()))));

        mockMvc.perform(get("/api/v1/cong-khai/trang-chu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.banners[*].id", hasItem(bannerHienThi.getId().intValue())))
                .andExpect(jsonPath("$.duLieu.banners[*].id", not(hasItem(bannerDaAn.getId().intValue()))));

        String tokenKho = layJwtToken("kho_nd_test", "NhanVien@123");
        mockMvc.perform(get("/api/v1/quan-tri/noi-dung/banner")
                        .header("Authorization", "Bearer " + tokenKho))
                .andExpect(status().isForbidden());

        String tokenBanHang = layJwtToken("sales_nd_test", "NhanVien@123");

        // Chặn link nguy hiểm javascript:
        NoiDungWebsiteController.BannerRequest reqNguyHiem = new NoiDungWebsiteController.BannerRequest(
                null, "Banner Xấu", "/images/banner.jpg", "Alt", "javascript:alert(1)", 1, true
        );
        mockMvc.perform(post("/api/v1/quan-tri/noi-dung/banner")
                        .header("Authorization", "Bearer " + tokenBanHang)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqNguyHiem)))
                .andExpect(status().isBadRequest());

        // Ẩn bannerHienThi -> kiểm tra công khai không còn trả về
        mockMvc.perform(patch("/api/v1/quan-tri/noi-dung/banner/" + bannerHienThi.getId() + "/trang-thai")
                        .header("Authorization", "Bearer " + tokenBanHang)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dangHoatDong\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.dangHoatDong").value(false));

        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/banner"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu[*].id", not(hasItem(bannerHienThi.getId().intValue()))));
    }

    @Test
    void quanLyTrangChuChiChoPhepAdminVaChongDuLieuNguyHiem() throws Exception {
        String tokenBanHang = layJwtToken("sales_nd_test", "NhanVien@123");
        NoiDungWebsiteController.TrangChuRequest reqHopLe = new NoiDungWebsiteController.TrangChuRequest(
                "Hương vị cao nguyên", "Đà Lạt nguyên bản", "Đặc sản tuyển chọn từ Cầu Đất và Đơn Dương."
        );

        // Nhân viên bán hàng không có quyền TRANG_CHU_QUAN_LY -> 403
        mockMvc.perform(get("/api/v1/quan-tri/noi-dung/trang-chu")
                        .header("Authorization", "Bearer " + tokenBanHang))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/quan-tri/noi-dung/trang-chu")
                        .header("Authorization", "Bearer " + tokenBanHang)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqHopLe)))
                .andExpect(status().isForbidden());

        String tokenAdmin = layJwtToken("admin_nd_test", "Admin@123");

        NoiDungWebsiteController.TrangChuRequest reqXss = new NoiDungWebsiteController.TrangChuRequest(
                "Tiêu đề <script>alert(1)</script>", "Phụ", "Mô tả"
        );
        mockMvc.perform(put("/api/v1/quan-tri/noi-dung/trang-chu")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqXss)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/quan-tri/noi-dung/trang-chu")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqHopLe)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.tieuDe").value("Hương vị cao nguyên"));

        mockMvc.perform(get("/api/v1/quan-tri/noi-dung/trang-chu")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.version").value(2))
                .andExpect(jsonPath("$.duLieu.duLieu.bannerChinh.tieuDe").value("Hương vị cao nguyên"));

        mockMvc.perform(get("/api/v1/cong-khai/trang-chu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.cauHinhGiaoDien.bannerChinh.tieuDe").value("Hương vị cao nguyên"));
    }

    @Test
    void taiAnhNoiDungPhanQuyenKiemTraDinhDangDungLuongVaLuuBannerHopLe() throws Exception {
        byte[] pngHeader = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00};
        byte[] jpgHeader = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10};
        byte[] webpHeader = new byte[]{0x52, 0x49, 0x46, 0x46, 0x24, 0x00, 0x00, 0x00, 0x57, 0x45, 0x42, 0x50, 0x56, 0x50};

        MockMultipartFile pngFile = new MockMultipartFile("file", "banner.png", "image/png", pngHeader);
        MockMultipartFile jpgFile = new MockMultipartFile("file", "banner.jpg", "image/jpeg", jpgHeader);
        MockMultipartFile webpFile = new MockMultipartFile("file", "banner.webp", "image/webp", webpHeader);

        // Chưa đăng nhập -> 401
        mockMvc.perform(multipart("/api/v1/quan-tri/noi-dung/tai-anh").file(pngFile))
                .andExpect(status().isUnauthorized());

        // Nhân viên kho không có quyền nội dung -> 403
        String tokenKho = layJwtToken("kho_nd_test", "NhanVien@123");
        mockMvc.perform(multipart("/api/v1/quan-tri/noi-dung/tai-anh")
                        .file(pngFile)
                        .header("Authorization", "Bearer " + tokenKho))
                .andExpect(status().isForbidden());

        String tokenBanHang = layJwtToken("sales_nd_test", "NhanVien@123");

        // Giả mạo MIME image/png nhưng nội dung không phải ảnh -> 400
        MockMultipartFile giaMaoPng = new MockMultipartFile(
                "file", "x.png", "image/png", "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/quan-tri/noi-dung/tai-anh")
                        .file(giaMaoPng)
                        .header("Authorization", "Bearer " + tokenBanHang))
                .andExpect(status().isBadRequest());

        // Vượt quá 2MB -> 400
        byte[] qua2Mb = new byte[2 * 1024 * 1024 + 1];
        System.arraycopy(pngHeader, 0, qua2Mb, 0, pngHeader.length);
        MockMultipartFile tepQuaLon = new MockMultipartFile("file", "big.png", "image/png", qua2Mb);
        mockMvc.perform(multipart("/api/v1/quan-tri/noi-dung/tai-anh")
                        .file(tepQuaLon)
                        .header("Authorization", "Bearer " + tokenBanHang))
                .andExpect(status().isBadRequest());

        // Upload PNG hợp lệ -> trả về đường dẫn tĩnh tương thích KiemTraDuLieuAnToan và đọc lại được
        MvcResult uploadPng = mockMvc.perform(multipart("/api/v1/quan-tri/noi-dung/tai-anh")
                        .file(pngFile)
                        .header("Authorization", "Bearer " + tokenBanHang))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thanhCong").value(true))
                .andExpect(jsonPath("$.duLieu.duongDan", startsWith("/api/v1/cong-khai/noi-dung/anh/")))
                .andExpect(jsonPath("$.duLieu.tenFile", endsWith(".png")))
                .andReturn();

        String duongDanPng = objectMapper.readTree(uploadPng.getResponse().getContentAsString())
                .path("duLieu").path("duongDan").asText();

        mockMvc.perform(get(duongDanPng))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(pngHeader));

        // Upload JPG 1.5MB (nam trong khoang 1MB-2MB, vuot mac dinh 1MB truoc day) & WEBP hop le
        byte[] jpg15Mb = new byte[1536 * 1024];
        System.arraycopy(jpgHeader, 0, jpg15Mb, 0, jpgHeader.length);
        MockMultipartFile jpgLonHon1Mb = new MockMultipartFile("file", "banner-15mb.jpg", "image/jpeg", jpg15Mb);
        mockMvc.perform(multipart("/api/v1/quan-tri/noi-dung/tai-anh")
                        .file(jpgLonHon1Mb)
                        .header("Authorization", "Bearer " + tokenBanHang))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.tenFile", endsWith(".jpg")));

        mockMvc.perform(multipart("/api/v1/quan-tri/noi-dung/tai-anh")
                        .file(jpgFile)
                        .header("Authorization", "Bearer " + tokenBanHang))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.tenFile", endsWith(".jpg")));

        mockMvc.perform(multipart("/api/v1/quan-tri/noi-dung/tai-anh")
                        .file(webpFile)
                        .header("Authorization", "Bearer " + tokenBanHang))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.tenFile", endsWith(".webp")));

        // Lưu banner mới bằng đường dẫn ảnh vừa tải lên -> qua kiểm tra KiemTraDuLieuAnToan
        NoiDungWebsiteController.BannerRequest bannerMoi = new NoiDungWebsiteController.BannerRequest(
                null, "Banner Tải Lên", duongDanPng, "Ảnh banner mới", "/san-pham", 5, true
        );
        mockMvc.perform(post("/api/v1/quan-tri/noi-dung/banner")
                        .header("Authorization", "Bearer " + tokenBanHang)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bannerMoi)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.imageKey").value(duongDanPng));

        // Chặn tên file không hợp lệ khi đọc ảnh
        mockMvc.perform(get("/api/v1/cong-khai/noi-dung/anh/khong-hop-le.txt"))
                .andExpect(status().isNotFound());
    }

    private QuyenEntity taoQuyen(String ma, String ten) {
        return quyenRepository.findByMa(ma).orElseGet(() -> {
            QuyenEntity q = new QuyenEntity();
            q.setMa(ma);
            q.setTen(ten);
            return quyenRepository.save(q);
        });
    }

    private VaiTroEntity taoVaiTro(String ma, String ten, Set<QuyenEntity> quyens) {
        VaiTroEntity vt = vaiTroRepository.findByMa(ma).orElseGet(() -> {
            VaiTroEntity moi = new VaiTroEntity();
            moi.setMa(ma);
            moi.setTen(ten);
            moi.setDangHoatDong(true);
            return moi;
        });
        if (vt.getQuyens() == null) {
            vt.setQuyens(new HashSet<>());
        }
        vt.getQuyens().addAll(quyens);
        return vaiTroRepository.save(vt);
    }

    private void taoTaiKhoan(String username, String password, VaiTroEntity vt) {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.findByTenDangNhap(username).orElseGet(() -> {
            TaiKhoanNoiBoEntity moi = new TaiKhoanNoiBoEntity();
            moi.setTenDangNhap(username);
            moi.setEmail(username + "@nutridalat.vn");
            return moi;
        });
        tk.setMatKhauHash(passwordEncoder.encode(password));
        tk.setHoTen(username);
        tk.setDangHoatDong(true);
        if (tk.getVaiTros() == null) {
            tk.setVaiTros(new HashSet<>());
        }
        tk.getVaiTros().add(vt);
        taiKhoanRepository.save(tk);
    }

    private BaiVietEntity taoBaiViet(String tieuDe, String slug, String trangThai, OffsetDateTime publishedAt) {
        BaiVietEntity bv = new BaiVietEntity();
        bv.setTieuDe(tieuDe);
        bv.setSlug(slug);
        bv.setMoTaNgan("Tóm tắt " + tieuDe);
        bv.setNoiDung("Nội dung chi tiết của " + tieuDe);
        bv.setAnhDaiDienKey("/images/blog-test.jpg");
        bv.setTrangThai(trangThai);
        bv.setPublishedAt(publishedAt);
        return baiVietRepository.save(bv);
    }

    private BannerEntity taoBanner(String ten, String imageKey, boolean dangHoatDong,
                                   OffsetDateTime hienTu, OffsetDateTime hienDen, int thuTu) {
        BannerEntity b = new BannerEntity();
        b.setTen(ten);
        b.setImageKey(imageKey);
        b.setAltText(ten);
        b.setLinkUrl("/san-pham");
        b.setThuTu(thuTu);
        b.setHienTu(hienTu);
        b.setHienDen(hienDen);
        b.setDangHoatDong(dangHoatDong);
        return bannerRepository.save(b);
    }

    private String layJwtToken(String username, String password) throws Exception {
        DangNhapRequest req = new DangNhapRequest(username, password);
        MvcResult result = mockMvc.perform(post("/api/v1/xac-thuc/dang-nhap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("duLieu").path("token").asText();
    }
}
