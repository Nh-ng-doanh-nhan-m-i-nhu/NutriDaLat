package vn.nutridalat.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;

@Component
@Profile("local")
public class DuLieuKhoiTaoLocal implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DuLieuKhoiTaoLocal.class);

    private final VaiTroRepository vaiTroRepository;
    private final QuyenRepository quyenRepository;
    private final TaiKhoanNoiBoRepository taiKhoanRepository;
    private final DanhMucRepository danhMucRepository;
    private final SanPhamRepository sanPhamRepository;
    private final AnhSanPhamRepository anhSanPhamRepository;
    private final BienTheSanPhamRepository bienTheRepository;
    private final KhuVucVanChuyenRepository khuVucRepository;
    private final TinhThanhRepository tinhThanhRepository;
    private final PhuongXaRepository phuongXaRepository;
    private final BangPhiVanChuyenRepository bangPhiRepository;
    private final DonHangRepository donHangRepository;
    private final ChiTietDonHangRepository chiTietDonHangRepository;
    private final QuyenTruyCapDonHangRepository quyenTruyCapRepository;
    private final LichSuDonHangRepository lichSuDonHangRepository;
    private final KhuyenMaiRepository khuyenMaiRepository;
    private final CauHinhHangVanChuyenRepository hangVanChuyenRepository;
    private final PasswordEncoder passwordEncoder;

    public DuLieuKhoiTaoLocal(
            VaiTroRepository vaiTroRepository,
            QuyenRepository quyenRepository,
            TaiKhoanNoiBoRepository taiKhoanRepository,
            DanhMucRepository danhMucRepository,
            SanPhamRepository sanPhamRepository,
            AnhSanPhamRepository anhSanPhamRepository,
            BienTheSanPhamRepository bienTheRepository,
            KhuVucVanChuyenRepository khuVucRepository,
            TinhThanhRepository tinhThanhRepository,
            PhuongXaRepository phuongXaRepository,
            BangPhiVanChuyenRepository bangPhiRepository,
            DonHangRepository donHangRepository,
            ChiTietDonHangRepository chiTietDonHangRepository,
            QuyenTruyCapDonHangRepository quyenTruyCapRepository,
            LichSuDonHangRepository lichSuDonHangRepository,
            KhuyenMaiRepository khuyenMaiRepository,
            CauHinhHangVanChuyenRepository hangVanChuyenRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.vaiTroRepository = vaiTroRepository;
        this.quyenRepository = quyenRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.danhMucRepository = danhMucRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.anhSanPhamRepository = anhSanPhamRepository;
        this.bienTheRepository = bienTheRepository;
        this.khuVucRepository = khuVucRepository;
        this.tinhThanhRepository = tinhThanhRepository;
        this.phuongXaRepository = phuongXaRepository;
        this.bangPhiRepository = bangPhiRepository;
        this.donHangRepository = donHangRepository;
        this.chiTietDonHangRepository = chiTietDonHangRepository;
        this.quyenTruyCapRepository = quyenTruyCapRepository;
        this.lichSuDonHangRepository = lichSuDonHangRepository;
        this.khuyenMaiRepository = khuyenMaiRepository;
        this.hangVanChuyenRepository = hangVanChuyenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Dang khoi tao du lieu demo san sang cho profile 'local'...");

        // 1. Quyền & Vai trò RBAC (33 quyền nguyên tử theo V2__seed_rbac_and_initial_data.sql)
        // Phân hệ Sản phẩm & Tồn kho
        QuyenEntity qDmXem = taoQuyen("DANH_MUC_XEM", "Xem danh mục", "Xem danh sách và chi tiết danh mục sản phẩm");
        QuyenEntity qDmTao = taoQuyen("DANH_MUC_TAO", "Tạo danh mục", "Tạo mới danh mục đặc sản");
        QuyenEntity qDmSua = taoQuyen("DANH_MUC_SUA", "Sửa danh mục", "Cập nhật thông tin danh mục");
        QuyenEntity qSpXem = taoQuyen("SAN_PHAM_XEM", "Xem sản phẩm", "Xem danh sách và chi tiết sản phẩm nội bộ");
        QuyenEntity qSpTao = taoQuyen("SAN_PHAM_TAO", "Tạo sản phẩm", "Thêm mới sản phẩm đặc sản Đà Lạt");
        QuyenEntity qSpSua = taoQuyen("SAN_PHAM_SUA", "Sửa sản phẩm", "Cập nhật thông tin chi tiết sản phẩm");
        QuyenEntity qSpXoaMem = taoQuyen("SAN_PHAM_XOA_MEM", "Ngừng kinh doanh sản phẩm", "Xóa mềm sản phẩm (BR-016)");
        QuyenEntity qBtQuanLy = taoQuyen("BIEN_THE_QUAN_LY", "Quản lý biến thể", "Thêm, sửa cấu hình biến thể, SKU và giá niêm yết");
        QuyenEntity qTonKhoXem = taoQuyen("TON_KHO_XEM", "Xem tồn kho", "Tra cứu số dư và lịch sử biến động sổ cái kho");
        QuyenEntity qTonKhoDieuChinh = taoQuyen("TON_KHO_DIEU_CHINH", "Điều chỉnh tồn kho", "Ghi sổ biến động kho thủ công");

        // Phân hệ Đơn hàng
        QuyenEntity qXemDon = taoQuyen("DON_HANG_XEM", "Xem danh sách đơn", "Tra cứu danh sách đơn hàng COD");
        QuyenEntity qXemChiTietDon = taoQuyen("DON_HANG_XEM_CHI_TIET", "Xem chi tiết đơn", "Xem đầy đủ chi tiết đơn hàng nội bộ");
        QuyenEntity qXacNhan = taoQuyen("DON_HANG_XAC_NHAN", "Xác nhận đơn", "Gọi điện xác nhận và thực hiện trừ tồn kho");
        QuyenEntity qBanGiao = taoQuyen("DON_HANG_CAP_NHAT_TRANG_THAI", "Cập nhật trạng thái đơn", "Chuyển tiến độ chuẩn bị, giao hàng");
        QuyenEntity qGiaoThanhCong = taoQuyen("DON_HANG_XAC_NHAN_GIAO", "Xác nhận giao hàng", "Ghi nhận kết quả giao thành công và mốc delivered_at");
        QuyenEntity qChinhSuaDon = taoQuyen("DON_HANG_CHINH_SUA", "Chỉnh sửa đơn trước bàn giao", "Sửa địa chỉ, dòng hàng khi khách đồng ý (FR-047)");
        QuyenEntity qHuyDon = taoQuyen("DON_HANG_HUY", "Hủy đơn hàng", "Hủy đơn và hoàn tồn kho theo quy tắc BR-018");
        QuyenEntity qGiaoThatBai = taoQuyen("DON_HANG_XU_LY_GIAO_THAT_BAI", "Xử lý giao thất bại", "Lập lần giao lại hoặc chuyển chờ hoàn hàng 72h");
        QuyenEntity qNhapHoan = taoQuyen("DON_HANG_XU_LY_HOAN", "Tiếp nhận hàng hoàn", "Tiếp nhận, kiểm tra phân loại và nhập lại kho hàng đạt chuẩn (D-06)");
        QuyenEntity qGrantBill = taoQuyen("BILL_HO_TRO_TRUY_CAP", "Hỗ trợ truy cập Bill", "Cấp lại hoặc thu hồi liên kết xem Bill cho khách (FR-051)");

        // Phân hệ Vận chuyển
        QuyenEntity qPhiXem = taoQuyen("PHI_VAN_CHUYEN_XEM", "Xem cấu hình cước phí", "Tra cứu công thức cước km và biểu phí dự phòng");
        QuyenEntity qPhiCauHinh = taoQuyen("PHI_VAN_CHUYEN_CAU_HINH", "Cấu hình bảng phí vận chuyển", "Chuyển đổi phiên bản công thức cước và biểu phí (AUTH-014)");

        // Phân hệ Nội dung, Nhận xét & CSKH
        QuyenEntity qBaiViet = taoQuyen("BAI_VIET_QUAN_LY", "Quản lý bài viết", "Tạo, sửa, xuất bản cẩm nang đặc sản Đà Lạt");
        QuyenEntity qBanner = taoQuyen("BANNER_QUAN_LY", "Quản lý banner", "Cấu hình banner trang chủ và chiến dịch tiếp thị");
        QuyenEntity qTrangChu = taoQuyen("TRANG_CHU_QUAN_LY", "Quản lý nội dung trang chủ", "Biên tập cấu hình layout trang chủ động theo version");
        QuyenEntity qDanhGia = taoQuyen("DANH_GIA_KIEM_DUYET", "Kiểm duyệt nhận xét", "Phê duyệt hoặc từ chối nhận xét văn bản của người mua");
        QuyenEntity qLienHeXem = taoQuyen("LIEN_HE_XEM", "Xem thông tin liên hệ", "Tra cứu yêu cầu hỗ trợ từ khách hàng");
        QuyenEntity qLienHeXuLy = taoQuyen("LIEN_HE_XU_LY", "Xử lý yêu cầu liên hệ", "Ghi nhận biên bản giải quyết phản hồi thắc mắc");

        // Phân hệ Quản trị hệ thống
        QuyenEntity qTkQuanLy = taoQuyen("TAI_KHOAN_QUAN_LY", "Quản lý tài khoản", "Tạo, cập nhật, khóa tài khoản nhân sự nội bộ");
        QuyenEntity qVtQuanLy = taoQuyen("VAI_TRO_QUAN_LY", "Quản lý vai trò", "Tạo và quản lý các chức danh trong hệ thống");
        QuyenEntity qPqQuanLy = taoQuyen("PHAN_QUYEN_QUAN_LY", "Phân bổ quyền", "Gán quyền nghiệp vụ cho vai trò và tài khoản");
        QuyenEntity qBaoCao = taoQuyen("BAO_CAO_XEM", "Xem báo cáo doanh thu", "Xem thống kê bán hàng và hiệu quả vận hành");
        QuyenEntity qNhatKy = taoQuyen("NHAT_KY_XEM", "Xem nhật ký hoạt động", "Tra cứu audit log an ninh và thao tác hệ thống");

        // Khởi tạo vai trò
        VaiTroEntity vtAdmin = taoVaiTro("ADMIN", "Quản trị viên toàn hệ thống");
        vtAdmin.setMoTa("Toàn quyền cấu hình, quản trị người dùng, biểu phí và giám sát hệ thống");
        VaiTroEntity vtBanHang = taoVaiTro("NHAN_VIEN_BAN_HANG", "Nhân viên bán hàng");
        vtBanHang.setMoTa("Xác nhận đơn COD, tư vấn CSKH, xử lý liên hệ và nội dung sản phẩm");
        VaiTroEntity vtKho = taoVaiTro("NHAN_VIEN_KHO", "Nhân viên kho vận");
        vtKho.setMoTa("Đóng gói chuẩn bị đơn, xuất kho, điều phối tồn kho và xử lý hàng hoàn");
        VaiTroEntity vtGiaoHang = taoVaiTro("NHAN_VIEN_GIAO_HANG", "Nhân viên giao nhận");
        vtGiaoHang.setMoTa("Bàn giao vận chuyển, cập nhật giao thành công hoặc xử lý giao thất bại");

        // Gán quyền cho ADMIN: Toàn bộ 33 quyền
        vtAdmin.setQuyens(new HashSet<>(quyenRepository.findAll()));
        vaiTroRepository.save(vtAdmin);

        // Gán quyền cho BÁN HÀNG
        vtBanHang.setQuyens(new HashSet<>(List.of(
                qDmXem, qSpXem, qTonKhoXem,
                qXemDon, qXemChiTietDon, qXacNhan, qBanGiao, qChinhSuaDon, qHuyDon,
                qGrantBill, qPhiXem,
                qLienHeXem, qLienHeXuLy, qBaiViet, qBanner, qDanhGia
        )));
        vaiTroRepository.save(vtBanHang);

        // Gán quyền cho KHO VẬN
        vtKho.setQuyens(new HashSet<>(List.of(
                qSpXem, qBtQuanLy, qTonKhoXem, qTonKhoDieuChinh,
                qXemDon, qXemChiTietDon, qBanGiao, qGiaoThanhCong, qGiaoThatBai, qNhapHoan,
                qPhiXem
        )));
        vaiTroRepository.save(vtKho);

        // Gán quyền cho GIAO HÀNG
        vtGiaoHang.setQuyens(new HashSet<>(List.of(
                qXemDon, qXemChiTietDon, qBanGiao, qGiaoThanhCong, qGiaoThatBai,
                qPhiXem
        )));
        vaiTroRepository.save(vtGiaoHang);

        // 2. Tài khoản nhân sự mẫu
        taoTaiKhoan("admin", "Admin@123456", "Vũ Quốc Cường (Admin)", "admin@nutridalat.vn", Set.of(vtAdmin));
        taoTaiKhoan("nv_banhang", "BanHang@123456", "Vũ Minh Hiếu (NV Bán hàng)", "banhang@nutridalat.vn", Set.of(vtBanHang));
        taoTaiKhoan("nv_kho", "KhoHang@123456", "Vũ Minh Hoàng (NV Kho)", "kho@nutridalat.vn", Set.of(vtKho));
        taoTaiKhoan("nv_giaohang", "GiaoHang@123456", "Trần Minh Quân (NV Giao hàng)", "giaohang@nutridalat.vn", Set.of(vtGiaoHang));

        // 3. Đơn vị hành chính & Biểu phí
        KhuVucVanChuyenEntity kvTayNguyen = new KhuVucVanChuyenEntity();
        kvTayNguyen.setMaVung("TAY_NGUYEN");
        kvTayNguyen.setTenVung("Tây Nguyên");
        khuVucRepository.save(kvTayNguyen);

        KhuVucVanChuyenEntity kvDongNamBo = new KhuVucVanChuyenEntity();
        kvDongNamBo.setMaVung("DONG_NAM_BO");
        kvDongNamBo.setTenVung("Đông Nam Bộ");
        khuVucRepository.save(kvDongNamBo);

        TinhThanhEntity ttLamDong = taoTinh("LDG", "Lâm Đồng");
        TinhThanhEntity ttHcm = taoTinh("HCM", "TP. Hồ Chí Minh");
        TinhThanhEntity ttHaNoi = taoTinh("HAN", "Hà Nội");
        TinhThanhEntity ttDaNang = taoTinh("DNG", "Đà Nẵng");

        PhuongXaEntity pxDalatP1 = taoPhuong("DALAT_P1", "Phường 1 (Đà Lạt)", ttLamDong, kvTayNguyen);
        PhuongXaEntity pxDalatP2 = taoPhuong("DALAT_P2", "Phường 2 (Đà Lạt)", ttLamDong, kvTayNguyen);
        PhuongXaEntity pxDalatP10 = taoPhuong("DALAT_P10", "Phường 10 (Ga Đà Lạt)", ttLamDong, kvTayNguyen);
        PhuongXaEntity pxHcmQ1 = taoPhuong("HCM_BEN_NGHE", "Phường Bến Nghé (Quận 1)", ttHcm, kvDongNamBo);
        PhuongXaEntity pxHnHoanKiem = taoPhuong("HN_TRANG_TIEN", "Phường Tràng Tiền (Hoàn Kiếm)", ttHaNoi, kvTayNguyen);

        // Biểu phí cước KM_STEP & Fallback
        BangPhiVanChuyenEntity bpKm = new BangPhiVanChuyenEntity();
        bpKm.setLoaiQuyTac("KM_STEP");
        bpKm.setCucLyCoSoKm(BigDecimal.valueOf(5));
        bpKm.setBuocNhayKm(BigDecimal.valueOf(2));
        bpKm.setPhiCoSo(BigDecimal.valueOf(15000));
        bpKm.setPhiBuocNhay(BigDecimal.valueOf(5000));
        bpKm.setPhiTran(BigDecimal.valueOf(80000));
        bpKm.setSoNgayMin((short) 1);
        bpKm.setSoNgayMax((short) 3);
        bpKm.setHieuLucTu(OffsetDateTime.now().minusDays(30));
        bpKm.setDangApDung(true);
        bangPhiRepository.save(bpKm);

        BangPhiVanChuyenEntity bpNoiThanh = new BangPhiVanChuyenEntity();
        bpNoiThanh.setLoaiQuyTac("FALLBACK_ZONE");
        bpNoiThanh.setPhamVi("PHUONG_XA");
        bpNoiThanh.setPhuongXaId(pxDalatP1.getId());
        bpNoiThanh.setPhi(BigDecimal.valueOf(15000));
        bpNoiThanh.setSoNgayMin((short) 1);
        bpNoiThanh.setSoNgayMax((short) 2);
        bpNoiThanh.setHieuLucTu(OffsetDateTime.now().minusDays(30));
        bpNoiThanh.setDangApDung(true);
        bangPhiRepository.save(bpNoiThanh);

        // Cùng biểu phí vùng với migration V2 của PostgreSQL.
        record VungMau(String ma, String ten, int phi, short min, short max) {}
        for (var v : java.util.List.of(
                new VungMau("NOI_THANH_DALAT", "Nội thành Đà Lạt", 15000, (short)1, (short)2),
                new VungMau("LAM_DONG_NGOAI_THANH", "Lâm Đồng ngoài nội thành", 25000, (short)2, (short)3),
                new VungMau("MIEN_NAM", "Miền Nam", 30000, (short)2, (short)4),
                new VungMau("MIEN_TRUNG_TAY_NGUYEN", "Miền Trung và Tây Nguyên", 35000, (short)3, (short)5),
                new VungMau("MIEN_BAC", "Miền Bắc", 40000, (short)4, (short)6))) {
            var vung = new KhuVucVanChuyenEntity();
            vung.setMaVung(v.ma());
            vung.setTenVung(v.ten());
            khuVucRepository.save(vung);
            var b = new BangPhiVanChuyenEntity();
            b.setLoaiQuyTac("FALLBACK_ZONE");
            b.setPhamVi("VUNG");
            b.setKhuVucVanChuyenId(vung.getId());
            b.setPhi(BigDecimal.valueOf(v.phi()));
            b.setSoNgayMin(v.min());
            b.setSoNgayMax(v.max());
            b.setHieuLucTu(OffsetDateTime.now().minusDays(30));
            bangPhiRepository.save(b);
        }

        taoHangVanChuyenNeuChuaCo("NOI_BO", "Giao hàng nội bộ NutriDaLat", true, true, false,
                "TIEU_CHUAN", "Giao hàng tiêu chuẩn NutriDaLat", 1,
                "Sử dụng công thức bước km Geoapify và biểu phí vùng dự phòng.");
        taoHangVanChuyenNeuChuaCo("GHN", "Giao Hàng Nhanh (GHN)", false, false, true,
                "2", "Hàng nhẹ (Chuẩn GHN)", 2,
                "Hỗ trợ địa giới 2 cấp mới và Sandbox 5sao.ghn.dev.");
        taoHangVanChuyenNeuChuaCo("GHTK", "Giao Hàng Tiết Kiệm (GHTK)", false, false, true,
                "ROAD", "Giao chuẩn đường bộ GHTK", 3,
                "Adapter sẵn sàng kết nối Staging/Production GHTK.");

        // 4. 5 Danh mục sản phẩm cốt lõi
        DanhMucEntity dmTra = taoDanhMuc("Trà Đà Lạt", "tra-da-lat", "Trà Atiso thanh nhiệt, trà ô long Cầu Đất thơm nồng thượng hạng.", 1);
        DanhMucEntity dmCaPhe = taoDanhMuc("Cà phê Cầu Đất", "ca-phe-cau-dat", "Arabica Cầu Đất và Robusta rang mộc trên độ cao 1.500m.", 2);
        DanhMucEntity dmMatcha = taoDanhMuc("Bột Matcha & liên quan", "bot-matcha", "Bột trà xanh matcha nguyên chất từ búp trà non Đà Lạt.", 3);
        DanhMucEntity dmSayMut = taoDanhMuc("Trái cây sấy & mứt", "trai-cay-say-mut", "Hồng treo gió Nhật Bản, dâu tây sấy giòn, mứt Atiso dẻo.", 4);
        DanhMucEntity dmHat = taoDanhMuc("Hạt dinh dưỡng", "hat-dinh-duong", "Hạt mắc ca Lâm Hà nứt vỏ, hạt điều rang muối giòn bùi.", 5);

        // 5. Sản phẩm & Biến thể đặc sản
        // SP 1: Trà Atiso Túi Lọc
        SanPhamEntity sp1 = taoSanPham(dmTra.getId(), "Trà Atiso Túi Lọc Thượng Hạng", "tra-atiso-tui-loc-thuong-hang",
                "Trà Atiso thanh nhiệt mát gan, giải độc, đóng gói túi lọc tam giác tiện lợi.",
                "Trà Atiso NutriDaLat được thu hoạch từ những búp atiso tươi xanh trên đất Đà Lạt, sấy nhiệt thấp giữ trọn vẹn hoạt chất cynarin và hương thơm thanh khiết tự nhiên.\nQuy trình đóng gói màng lọc tiệt trùng đạt chuẩn HACCP và ISO 22000.",
                "https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp1.getId(), "Hộp 20 túi lọc (40g)", "TRA-ATISO-20TL", "Hộp 40g (20 túi x 2g)", BigDecimal.valueOf(85000), 150);
        taoBienThe(sp1.getId(), "Hộp 50 túi lọc tiết kiệm (100g)", "TRA-ATISO-50TL", "Hộp 100g (50 túi x 2g)", BigDecimal.valueOf(180000), 80);

        // SP 2: Trà Ô Long Cầu Đất
        SanPhamEntity sp2 = taoSanPham(dmTra.getId(), "Trà Ô Long Cầu Đất Hảo Hạng", "tra-o-long-cau-dat-hao-hang",
                "Búp trà ô long thuần chủng vo viên cánh tròn, nước trà vàng mật ong thơm quyến rũ.",
                "Được trồng ở độ cao 1.650m tại vùng đất Cầu Đất quanh năm sương phủ, Trà Ô Long NutriDaLat mang vị chát nhẹ đầu lưỡi và hậu vị ngọt sâu lắng dài lâu.",
                "https://images.unsplash.com/photo-1576092768241-dec231879fc3?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp2.getId(), "Gói hút chân không 100g", "TRA-OL-100", "Gói nhôm 100g", BigDecimal.valueOf(120000), 100);
        taoBienThe(sp2.getId(), "Hộp thiếc biếu tặng 250g", "TRA-OL-250", "Hộp thiếc cao cấp 250g", BigDecimal.valueOf(280000), 60);

        // SP 3: Cà phê Arabica Cầu Đất
        SanPhamEntity sp3 = taoSanPham(dmCaPhe.getId(), "Cà Phê Arabica Cầu Đất Rang Mộc", "ca-phe-arabica-cau-dat-rang-moc",
                "100% hạt Arabica Bourbon Cầu Đất hái chín, rang mộc độ vừa (Medium Roast).",
                "Được mệnh danh là nữ hoàng cà phê Việt Nam, Arabica Cầu Đất sở hữu nốt chua thanh hoa quả tự nhiên, hương thơm hoa cà phê ngào ngạt và vị đắng mượt mà không gắt.",
                "https://images.unsplash.com/photo-1559056199-641a0ac8b55e?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp3.getId(), "Gói hạt rang 250g có van 1 chiều", "CF-ARA-250H", "Gói zip có van 250g (Hạt)", BigDecimal.valueOf(145000), 120);
        taoBienThe(sp3.getId(), "Gói bột pha phin 500g", "CF-ARA-500B", "Gói zip có van 500g (Bột)", BigDecimal.valueOf(275000), 90);

        // SP 4: Cà phê phin giấy
        SanPhamEntity sp4 = taoSanPham(dmCaPhe.getId(), "Cà Phê Drip Bag Phin Giấy Tiện Lợi", "ca-phe-drip-bag-phin-giay",
                "Cà phê phin giấy pha nhanh 1 phút cho văn phòng và du lịch, giữ nguyên hương vị pha phin truyền thống.",
                "Phin giấy công nghệ màng lọc Nhật Bản chiết xuất trọn vẹn hương vị cà phê mộc nguyên chất mà không để lại cặn.",
                "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp4.getId(), "Hộp 10 gói phin giấy (150g)", "CF-DRIP-10G", "Hộp 10 túi x 15g", BigDecimal.valueOf(110000), 85);

        // SP 5: Bột Matcha
        SanPhamEntity sp5 = taoSanPham(dmMatcha.getId(), "Bột Matcha Nguyên Chất Đà Lạt", "bot-matcha-nguyen-chat-da-lat",
                "Bột trà xanh matcha xay cối đá siêu mịn, màu xanh ngọc bích tự nhiên, thích hợp làm bánh và pha chế latte.",
                "Chế biến từ những búp trà xanh che râm 20 ngày trước thu hoạch theo phương pháp Tencha truyền thống, giàu EGCG, L-theanine và chất xơ hòa tan.",
                "https://images.unsplash.com/photo-1536256263959-770b48d82b0a?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp5.getId(), "Hũ thủy tinh 100g", "MATCHA-100G", "Hũ thủy tinh 100g", BigDecimal.valueOf(165000), 75);
        taoBienThe(sp5.getId(), "Hũ thủy tinh 250g tiết kiệm", "MATCHA-250G", "Hũ thủy tinh 250g", BigDecimal.valueOf(360000), 50);

        // SP 6: Hồng Treo Gió
        SanPhamEntity sp6 = taoSanPham(dmSayMut.getId(), "Hồng Treo Gió Công Nghệ Nhật Bản", "hong-treo-gio-cong-nghe-nhat-ban",
                "Hồng vuông Đơn Dương treo gió tự nhiên 30 ngày, lớp vỏ dẻo dai mật hồng ứa ngọt lịm.",
                "Từng quả hồng được chọn lọc kỹ càng, gọt vỏ thủ công và treo trong nhà kính thông gió tự nhiên, hấp thu gió lạnh và nắng nhẹ cao nguyên tạo nên lớp phấn trắng tự nhiên thơm ngát.",
                "https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp6.getId(), "Hộp hút chân không 500g", "HONG-TREO-500", "Hộp đóng gói 500g", BigDecimal.valueOf(260000), 65);
        taoBienThe(sp6.getId(), "Hộp quà biếu cao cấp 1kg", "HONG-TREO-1KG", "Hộp quà 1kg (2 khay x 500g)", BigDecimal.valueOf(490000), 40);

        // SP 7: Dâu Tây Sấy Giòn
        SanPhamEntity sp7 = taoSanPham(dmSayMut.getId(), "Dâu Tây Sấy Giòn Thăng Hoa Đà Lạt", "dau-tay-say-gion-thang-hoa",
                "Dâu tây New Zealand Đà Lạt sấy thăng hoa giòn rụm, chua ngọt tự nhiên không thêm đường.",
                "Ứng dụng công nghệ đông khô nhiệt độ âm 40 độ C, quả dâu giữ nguyên hình dáng, màu đỏ tươi và 95% hàm lượng vitamin C ban đầu.",
                "https://images.unsplash.com/photo-1464965911861-746a04b4bca6?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp7.getId(), "Hũ nắp nhôm 150g", "DAU-SAY-150G", "Hũ pet nắp nhôm 150g", BigDecimal.valueOf(135000), 90);

        // SP 8: Hạt Mắc Ca Lâm Hà
        SanPhamEntity sp8 = taoSanPham(dmHat.getId(), "Hạt Mắc Ca Lâm Hà Nứt Vỏ Tự Nhiên", "hat-mac-ca-lam-ha-nut-vo",
                "Nữ hoàng các loại hạt với vị bùi béo tự nhiên, đã được khứa nứt vỏ sẵn kèm dụng cụ tách.",
                "Hạt mắc ca được trồng tại cao nguyên Lâm Hà (Lâm Đồng), thu hoạch khi quả rụng tự nhiên và sấy chín nứt vỏ trong 72 giờ, giàu Omega-3, Omega-6 và canxi cho tim mạch.",
                "https://images.unsplash.com/photo-1508746829417-e6f548d8d6ed?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp8.getId(), "Hộp tròn 500g tặng kèm khóa khui", "MACCA-500G", "Hộp nhựa 500g + dụng cụ", BigDecimal.valueOf(175000), 110);
        taoBienThe(sp8.getId(), "Hộp tròn 1kg biếu tặng cao cấp", "MACCA-1KG", "Hộp quà 1kg + 2 dụng cụ", BigDecimal.valueOf(330000), 60);

        // =========================================================================
        // CÁC SẢN PHẨM & BIẾN THỂ BỔ SUNG TOÀN DIỆN TỪ DALATFARM (TRỪ HỘP QUÀ)
        // =========================================================================

        // SP 9: Hồng Trà Hoa Hồng DalatFarm (Trà Đà Lạt)
        SanPhamEntity sp9 = taoSanPham(dmTra.getId(), "Hồng Trà Hoa Hồng DalatFarm", "hong-tra-hoa-hong-dalatfarm",
                "Hương thơm nồng nàn từ cánh hoa hồng Pháp Đà Lạt ủ cùng búp trà đen Cầu Đất lên men truyền thống.",
                "Sự kết hợp tinh tế giữa búp trà đen thu hái tại đồi chè Cầu Đất và những cánh hoa hồng tươi hữu cơ Đà Lạt. Vị chát thanh thoát quyện cùng hương hoa hồng nồng nàn dịu ngọt giúp thư giãn tinh thần và dưỡng da từ bên trong.",
                "https://images.unsplash.com/photo-1597481499750-3e6b22637e12?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp9.getId(), "Hộp 100g biếu tặng", "TRA-HH-100G", "Hộp cao cấp 100g", BigDecimal.valueOf(100000), 80);
        taoBienThe(sp9.getId(), "Hộp 200g tiết kiệm", "TRA-HH-200G", "Hộp cao cấp 200g", BigDecimal.valueOf(185000), 60);

        // SP 10: Trà Lài (Hoa Nhài) Cầu Đất (Trà Đà Lạt)
        SanPhamEntity sp10 = taoSanPham(dmTra.getId(), "Trà Lài Cầu Đất Hương Tự Nhiên", "tra-lai-cau-dat-huong-tu-nhien",
                "Búp trà xanh Cầu Đất ướp hoa lài tươi 5 lần hương, vị chát dịu ngọt hậu sâu.",
                "Từng búp trà non được ướp thủ công với hoa lài tươi hái lúc chập tối khi hoa vừa hàm tiếu bung tỏa hương thơm mạnh nhất. Nước trà trong xanh ánh vàng, hương thơm lan tỏa quyến rũ.",
                "https://images.unsplash.com/photo-1563822249548-9a72b6353cd1?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp10.getId(), "Túi kraft 100g", "TRA-LAI-100G", "Túi giấy kraft 100g", BigDecimal.valueOf(65000), 90);
        taoBienThe(sp10.getId(), "Hộp thiếc 250g cao cấp", "TRA-LAI-250G", "Hộp thiếc 250g", BigDecimal.valueOf(150000), 70);

        // SP 11: Bông Atiso Sấy Khô Nguyên Búp (Trà Đà Lạt)
        SanPhamEntity sp11 = taoSanPham(dmTra.getId(), "Bông Atiso Đà Lạt Sấy Khô Nguyên Búp", "bong-atiso-da-lat-say-kho",
                "Bông atiso tươi Đà Lạt thái lát sấy nhiệt thấp, thanh nhiệt, giải độc gan, nấu nước uống hàng ngày.",
                "100% bông atiso tươi trồng tại vùng đất mây mù Trại Mát - Đà Lạt. Sấy công nghệ tuần hoàn khí nóng giữ nguyên màu sắc, hoạt chất cynarin và vị ngọt tự nhiên của cuống bông.",
                "https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp11.getId(), "Túi zip 250g", "ATISO-BONG-250G", "Túi zip mộc 250g", BigDecimal.valueOf(160000), 85);
        taoBienThe(sp11.getId(), "Túi zip 500g gia đình", "ATISO-BONG-500G", "Túi zip mộc 500g", BigDecimal.valueOf(295000), 50);

        // SP 12: Cà Phê Robusta Lâm Đồng Mộc Đậm Vị (Cà phê Cầu Đất)
        SanPhamEntity sp12 = taoSanPham(dmCaPhe.getId(), "Cà Phê Robusta Lâm Đồng Mộc Đậm Vị", "ca-phe-robusta-lam-dong-moc",
                "100% hạt Robusta hái chín cây trên đất bazan, rang mộc đậm đà, hậu vị socola đen nồng nàn.",
                "Hạt Robusta Lâm Đồng tuyển chọn quả chín đồng đều, chế biến ướt và rang mộc không tẩm bơ hay bắp rang. Cung cấp hàm lượng caffeine dồi dào, vị đắng dày dặn và lớp crema bồng bềnh.",
                "https://images.unsplash.com/photo-1587734195503-904fca47e0e9?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp12.getId(), "Hộp bột pha phin 125g", "CF-ROB-125B", "Hộp 125g (Bột xay sẵn)", BigDecimal.valueOf(100000), 100);
        taoBienThe(sp12.getId(), "Gói hạt nguyên chất 500g", "CF-ROB-500H", "Gói zip có van 500g (Hạt)", BigDecimal.valueOf(210000), 80);

        // SP 13: Cà Phê Phin Cầu Đất Traditional Blend (Cà phê Cầu Đất)
        SanPhamEntity sp13 = taoSanPham(dmCaPhe.getId(), "Cà Phê Phin Cầu Đất Traditional Blend", "ca-phe-phin-cau-dat-blend",
                "Công thức phối trộn tỷ lệ vàng 70% Arabica Cầu Đất & 30% Robusta Lâm Đồng, chuẩn vị gu phin Việt.",
                "Sự hòa quyện hoàn hảo giữa hương hoa quả nồng nàn của Arabica trên độ cao 1.650m và vị đậm đà sánh mịn của Robusta. Thích hợp cho cả cà phê đen đá và cà phê sữa đá truyền thống.",
                "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp13.getId(), "Hộp bột 125g", "CF-PHIN-125B", "Hộp 125g (Bột xay sẵn)", BigDecimal.valueOf(110000), 90);
        taoBienThe(sp13.getId(), "Gói zip 500g", "CF-PHIN-500B", "Gói zip có van 500g", BigDecimal.valueOf(250000), 75);

        // SP 14: Cà Phê Culi Cầu Đất Đậm Đà (Cà phê Cầu Đất)
        SanPhamEntity sp14 = taoSanPham(dmCaPhe.getId(), "Cà Phê Culi Arabica Cầu Đất Hảo Hạng", "ca-phe-culi-arabica-cau-dat",
                "Những hạt cà phê culi tròn đầy đặn (Peaberry) tích tụ tinh hoa cao nguyên, vị đắng thanh thoát và hương thơm bốc tỏa.",
                "Chỉ chiếm khoảng 3-5% tổng sản lượng thu hoạch, những hạt culi một nhân tích tụ tối đa dinh dưỡng và khoáng chất, đem lại trải nghiệm thưởng thức cà phê đỉnh cao.",
                "https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp14.getId(), "Gói hạt rang 250g", "CF-CULI-250H", "Gói zip có van 250g (Hạt)", BigDecimal.valueOf(160000), 65);
        taoBienThe(sp14.getId(), "Gói bột 500g", "CF-CULI-500B", "Gói zip có van 500g (Bột)", BigDecimal.valueOf(300000), 55);

        // SP 15: Trà Sữa Matcha Latte Hòa Tan DalatFarm (Matcha & liên quan)
        SanPhamEntity sp15 = taoSanPham(dmMatcha.getId(), "Trà Sữa Matcha Latte Hòa Tan DalatFarm", "tra-sua-matcha-latte-hoa-tan",
                "Matcha non Cầu Đất hòa quyện cùng sữa béo thơm dịu mát, chỉ mất 30 giây để có ly latte chuẩn quán.",
                "Sử dụng bột matcha vụ xuân nguyên chất kết hợp với bột kem sữa thực vật cao cấp, không chất tạo màu hóa học, vị ngọt êm dịu, dùng nóng hoặc lạnh đều thơm ngon.",
                "https://images.unsplash.com/photo-1536256263959-770b48d82b0a?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp15.getId(), "Hộp 10 gói x 20g tiện lợi", "MATCHA-LATTE-10", "Hộp 200g (10 gói x 20g)", BigDecimal.valueOf(85000), 120);
        taoBienThe(sp15.getId(), "Hộp 20 gói x 20g tiết kiệm", "MATCHA-LATTE-20", "Hộp 400g (20 gói x 20g)", BigDecimal.valueOf(155000), 80);

        // SP 16: Bột Cacao Mộc Nguyên Chất Đà Lạt (Matcha & liên quan)
        SanPhamEntity sp16 = taoSanPham(dmMatcha.getId(), "Bột Cacao Mộc Nguyên Chất Cao Nguyên", "bot-cacao-moc-nguyen-chat",
                "100% bột cacao mộc không đường, thơm béo đắng êm dịu, giàu chất chống oxy hóa cho tim mạch.",
                "Hạt cacao được lên men tự nhiên trong thùng gỗ và ép bơ lạnh giữ lại trọn vẹn hương vị mộc mạc cao nguyên và các khoáng chất magie, kẽm, sắt có lợi cho giấc ngủ.",
                "https://images.unsplash.com/photo-1542990253-0d0f5be5f0ed?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp16.getId(), "Túi zip 250g", "CACAO-250G", "Túi zip tráng bạc 250g", BigDecimal.valueOf(115000), 95);
        taoBienThe(sp16.getId(), "Hũ pet 500g", "CACAO-500G", "Hũ pet nắp nhôm 500g", BigDecimal.valueOf(210000), 60);

        // SP 17: Hồng Chẻ Sấy Dẻo Tự Nhiên DalatFarm (Trái cây sấy & mứt)
        SanPhamEntity sp17 = taoSanPham(dmSayMut.getId(), "Hồng Chẻ Sấy Dẻo Tự Nhiên DalatFarm", "hong-che-say-deo-tu-nhien",
                "Quả hồng chín cây chẻ múi cau sấy dẻo nhiệt thấp, ngọt thanh tự nhiên, dẻo quánh thơm lừng.",
                "Được làm từ những quả hồng trứng chín đỏ mọng nước tại Đơn Dương, chẻ múi cau và sấy dẻo chậm trong 48 giờ. Giữ nguyên vị ngọt thanh mật hồng, không gắt, dẻo mềm đầu lưỡi.",
                "https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp17.getId(), "Hộp 250g tiện lợi", "HONG-CHE-250G", "Hộp đóng gói 250g", BigDecimal.valueOf(95000), 100);
        taoBienThe(sp17.getId(), "Hộp 500g tiết kiệm", "HONG-CHE-500G", "Hộp đóng gói 500g", BigDecimal.valueOf(175000), 75);

        // SP 18: Xoài Sấy Dẻo Không Đường Hóa Học (Trái cây sấy & mứt)
        SanPhamEntity sp18 = taoSanPham(dmSayMut.getId(), "Xoài Sấy Dẻo Không Đường Hóa Học", "xoai-say-deo-khong-duong",
                "Từng lát xoài vàng ươm, dẻo mềm chua ngọt hài hòa, giữ trọn vị xoài chín cây tự nhiên.",
                "Xoài tươi chín vàng được tuyển chọn từng quả, thái lát đều tay và áp dụng công nghệ sấy dẻo nhiệt thấp giúp lát xoài dẻo dai, không bị khô xơ và giữ nguyên hàm lượng vitamin A, C.",
                "https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp18.getId(), "Túi zip 100g", "XOAI-100G", "Túi zip 100g", BigDecimal.valueOf(45000), 150);
        taoBienThe(sp18.getId(), "Túi zip 250g", "XOAI-250G", "Túi zip 250g", BigDecimal.valueOf(95000), 110);
        taoBienThe(sp18.getId(), "Hộp thiếc 500g sang trọng", "XOAI-500G", "Hộp thiếc 500g", BigDecimal.valueOf(185000), 65);

        // SP 19: Mít Sấy Giòn Nguyên Miếng Cầu Đất (Trái cây sấy & mứt)
        SanPhamEntity sp19 = taoSanPham(dmSayMut.getId(), "Mít Sấy Giòn Nguyên Miếng DalatFarm", "mit-say-gion-nguyen-mieng",
                "Mít nghệ sấy chân không giòn rụm, vàng tươi, thơm ngát đặc trưng không ngấm dầu mỡ.",
                "Công nghệ sấy chân không hiện đại giúp từng múi mít vàng óng giữ được độ giòn xốp tự nhiên, vị ngọt đậm đà mà không gây ngấy dầu mỡ.",
                "https://images.unsplash.com/photo-1628088062854-d1870b4553da?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp19.getId(), "Túi zip 150g", "MIT-150G", "Túi zip 150g", BigDecimal.valueOf(48000), 140);
        taoBienThe(sp19.getId(), "Túi zip 300g", "MIT-300G", "Túi zip 300g", BigDecimal.valueOf(89000), 95);
        taoBienThe(sp19.getId(), "Túi lớn 500g", "MIT-500G", "Túi lớn 500g", BigDecimal.valueOf(140000), 80);

        // SP 20: Khoai Lang Mật Tà Nung Sấy Dẻo (Trái cây sấy & mứt)
        SanPhamEntity sp20 = taoSanPham(dmSayMut.getId(), "Khoai Lang Mật Tà Nung Sấy Dẻo", "khoai-lang-mat-ta-nung-say-deo",
                "Khoai lang mật Tà Nung ruột cam ứa mật tự nhiên, dẻo mềm bùi ngọt khó cưỡng.",
                "Khoai lang mật được ủ đủ ngày cho mật tươm đều, sau đó hấp chín và sấy nhiệt dẻo quánh. Từng lát khoai thơm lừng, ngọt tự nhiên giàu chất xơ tốt cho hệ tiêu hóa.",
                "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp20.getId(), "Túi hút chân không 250g", "KHOAI-250G", "Túi hút chân không 250g", BigDecimal.valueOf(65000), 110);
        taoBienThe(sp20.getId(), "Túi 500g tiết kiệm", "KHOAI-500G", "Túi hút chân không 500g", BigDecimal.valueOf(120000), 70);

        // SP 21: Mứt Vỏ Bưởi Chanh Dây DalatFarm (Trái cây sấy & mứt)
        SanPhamEntity sp21 = taoSanPham(dmSayMut.getId(), "Mứt Vỏ Bưởi Chanh Dây DalatFarm", "mut-vo-buoi-chanh-day",
                "Vỏ bưởi sấy dẻo ngâm dịch chanh dây Đà Lạt chua thanh the nhẹ, hỗ trợ giảm ho và giữ dáng.",
                "Khử vị đắng bằng phương pháp tự nhiên, kết hợp vị chua thơm thanh mát của chanh dây Đơn Dương. Món ăn vặt thơm the dễ chịu, giàu tinh dầu bưởi tốt cho cổ họng.",
                "https://images.unsplash.com/photo-1557800636-894a64c1696f?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp21.getId(), "Hũ pet 150g", "VO-BUOI-150G", "Hũ pet 150g", BigDecimal.valueOf(55000), 120);
        taoBienThe(sp21.getId(), "Hũ pet 300g", "VO-BUOI-300G", "Hũ pet 300g", BigDecimal.valueOf(98000), 85);

        // SP 22: Chuối Laba Sấy Dẻo Tiến Vua (Trái cây sấy & mứt)
        SanPhamEntity sp22 = taoSanPham(dmSayMut.getId(), "Chuối Laba Sấy Dẻo Tiến Vua", "chuoi-laba-say-deo-tien-vua",
                "Chuối Laba đặc sản tiến vua Đà Lạt sấy dẻo nguyên trái, thơm ngọt đậm đà dẻo quánh.",
                "Chuối Laba được trồng trên các triền đồi đất đỏ bazan, trái cong ngắn nhưng thịt dẻo quánh và thơm ngọt vượt trội. Sấy nguyên trái dẻo mềm hấp dẫn.",
                "https://images.unsplash.com/photo-1528825871115-3581a5387919?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp22.getId(), "Túi zip 250g", "CHUOI-250G", "Túi zip 250g", BigDecimal.valueOf(50000), 130);
        taoBienThe(sp22.getId(), "Hộp 500g", "CHUOI-500G", "Hộp 500g", BigDecimal.valueOf(95000), 90);

        // SP 23: Hạt Bí DalatFarm Rang Củi Tự Nhiên (Hạt dinh dưỡng)
        SanPhamEntity sp23 = taoSanPham(dmHat.getId(), "Hạt Bí DalatFarm Rang Củi Tự Nhiên", "hat-bi-dalatfarm-rang-cui",
                "Hạt bí nếp hạt mẩy đều, rang củi thủ công không tẩm phẩm màu, vị bùi thơm ngậy.",
                "Hạt bí được thu gom từ các vườn bí đỏ cao nguyên, phơi ráo và rang củi giữ độ bùi thơm giòn tan tự nhiên. Giàu kẽm, magie và chất chống oxy hóa cho sức khỏe gia đình.",
                "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp23.getId(), "Hộp 200g biếu tặng", "HAT-BI-200G", "Hộp 200g", BigDecimal.valueOf(100000), 90);
        taoBienThe(sp23.getId(), "Hũ 500g gia đình", "HAT-BI-500G", "Hũ 500g", BigDecimal.valueOf(220000), 65);

        // SP 24: Hạt Điều Rang Muối Vỏ Lụa Loại A (Hạt dinh dưỡng)
        SanPhamEntity sp24 = taoSanPham(dmHat.getId(), "Hạt Điều Rang Muối Vỏ Lụa Loại A", "hat-dieu-rang-muoi-vo-lua",
                "Hạt điều cùi trắng ngà loại A giữ nguyên vỏ lụa, rang muối hạt củi thơm giòn béo ngậy.",
                "Hạt điều nguyên hạt không vỡ vụn, lớp vỏ lụa giữ hạt không bị mặn gắt mà giòn rụm bùi béo tự nhiên. Món ăn dinh dưỡng và quà tặng sang trọng mang đậm dấu ấn Việt.",
                "https://images.unsplash.com/photo-1527515862127-a4fc05baf7a5?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp24.getId(), "Hũ pet 250g", "DIEU-250G", "Hũ pet 250g", BigDecimal.valueOf(95000), 110);
        taoBienThe(sp24.getId(), "Hũ pet 500g", "DIEU-500G", "Hũ pet 500g", BigDecimal.valueOf(180000), 85);

        // SP 25: Hạt Dẻ Cười Sấy Nứt Vỏ Tự Nhiên (Hạt dinh dưỡng)
        SanPhamEntity sp25 = taoSanPham(dmHat.getId(), "Hạt Dẻ Cười Sấy Nứt Vỏ Tự Nhiên", "hat-de-cuoi-say-nut-vo",
                "Hạt dẻ cười vỏ ngà tự nhiên không tẩy trắng, nhân hạt xanh ngọc bùi béo giòn rụm.",
                "Hạt dẻ cười nứt vỏ tự nhiên trên cây, sấy chín với chút muối khoáng nhẹ giữ nguyên độ bùi béo và sắc xanh diệp lục giàu vitamin B6, kali và protein thực vật.",
                "https://images.unsplash.com/photo-1567620832903-9fc6debc209f?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp25.getId(), "Hũ pet 250g", "DE-CUOI-250G", "Hũ pet 250g", BigDecimal.valueOf(135000), 80);
        taoBienThe(sp25.getId(), "Hũ pet 500g", "DE-CUOI-500G", "Hũ pet 500g", BigDecimal.valueOf(260000), 50);

        // 6. Tạo đơn hàng mẫu sẵn có trên giao diện quản trị
        taoDonHangMau(pxDalatP1, ttLamDong, sp1, bpKm.getId(), "NDL-261119-88123", "CHO_XAC_NHAN", "Nguyễn Văn Tuấn", "0981234567",
                "15 Trần Phú, Phường 1", "Giao trong giờ hành chính", BigDecimal.valueOf(170000), BigDecimal.valueOf(15000), BigDecimal.valueOf(185000));

        taoDonHangMau(pxHcmQ1, ttHcm, sp3, bpKm.getId(), "NDL-261119-77456", "DANG_GIAO", "Trần Thị Mai Lan", "0918765432",
                "45 Nguyễn Huệ, Quận 1", "Gọi trước khi đến", BigDecimal.valueOf(290000), BigDecimal.valueOf(30000), BigDecimal.valueOf(320000));

        DonHangEntity donHoanTat = taoDonHangMau(pxDalatP10, ttLamDong, sp6, bpKm.getId(), "NDL-261119-99901", "GIAO_THANH_CONG", "Lê Hoàng Yến", "0903456789",
                "22 Quang Trung, Phường 10", "Hàng làm quà biếu", BigDecimal.valueOf(260000), BigDecimal.valueOf(15000), BigDecimal.valueOf(275000));
        donHoanTat.setDeliveredAt(OffsetDateTime.now().minusHours(2));
        donHangRepository.save(donHoanTat);

        // Cấp review token mẫu cho đơn hoàn tất (24h)
        List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHangId(donHoanTat.getId());
        for (ChiTietDonHangEntity ct : chiTiets) {
            QuyenTruyCapDonHangEntity g = new QuyenTruyCapDonHangEntity();
            g.setDonHangId(donHoanTat.getId());
            g.setChiTietDonHangId(ct.getId());
            g.setMucDich("GUI_NHAN_XET");
            g.setTokenHash("demo-review-token-hash-" + ct.getId());
            g.setExpiresAt(OffsetDateTime.now().plus(Duration.ofHours(22)));
            quyenTruyCapRepository.save(g);
        }

        // 7. Khởi tạo Vouchers khuyến mãi (Port từ Fitfood)
        taoVoucher("NUTRIDALAT10", "Giảm 10% Đặc Sản Đà Lạt", "Giảm 10% tối đa 100.000₫ cho đơn từ 200.000₫",
                BigDecimal.valueOf(10), null, BigDecimal.valueOf(200000), BigDecimal.valueOf(100000));
        taoVoucher("FREESHIP", "Ưu Đãi 30K", "Giảm 30.000₫ tiền hàng cho đơn từ 150.000₫",
                null, BigDecimal.valueOf(30000), BigDecimal.valueOf(150000), null);
        taoVoucher("CHAOXUAN", "Khai Xuân Như Ý - Giảm 50K", "Giảm 50.000₫ trực tiếp cho đơn từ 500.000₫",
                null, BigDecimal.valueOf(50000), BigDecimal.valueOf(500000), null);

        // 8. Thêm các đơn hàng mẫu đa dạng ngày tháng để hiển thị biểu đồ thống kê
        DonHangEntity d1 = taoDonHangMau(pxDalatP10, ttLamDong, sp1, bpKm.getId(), "NDL-DEMO-001", "GIAO_THANH_CONG", "Nguyễn Văn Tuấn", "0912345678",
                "12 Lê Đại Hành, Đà Lạt", "Giao sáng", BigDecimal.valueOf(380000), BigDecimal.valueOf(15000), BigDecimal.valueOf(395000));
        d1.setCreatedAt(OffsetDateTime.now().minusDays(5));
        donHangRepository.save(d1);

        DonHangEntity d2 = taoDonHangMau(pxDalatP10, ttLamDong, sp2, bpKm.getId(), "NDL-DEMO-002", "GIAO_THANH_CONG", "Trần Thị Mai", "0987654321",
                "88 Phan Đình Phùng, Đà Lạt", "", BigDecimal.valueOf(520000), BigDecimal.valueOf(15000), BigDecimal.valueOf(535000));
        d2.setCreatedAt(OffsetDateTime.now().minusDays(3));
        donHangRepository.save(d2);

        DonHangEntity d3 = taoDonHangMau(pxHcmQ1, ttHcm, sp4, bpKm.getId(), "NDL-DEMO-003", "DANG_GIAO", "Phạm Quốc Bảo", "0933221100",
                "102 Pasteur, Quận 1", "Hàng dễ vỡ", BigDecimal.valueOf(450000), BigDecimal.valueOf(30000), BigDecimal.valueOf(480000));
        d3.setCreatedAt(OffsetDateTime.now().minusDays(1));
        donHangRepository.save(d3);

        log.info("Khoi tao du lieu demo hoan tat! San sang chay thu nghiem he thong.");
    }

    private void taoVoucher(String ma, String ten, String moTa, BigDecimal phanTram, BigDecimal soTien, BigDecimal donMin, BigDecimal maxGiam) {
        if (khuyenMaiRepository.findByMaKhuyenMaiIgnoreCase(ma).isEmpty()) {
            KhuyenMaiEntity km = new KhuyenMaiEntity(
                    ma, ten, moTa, phanTram, soTien, donMin, maxGiam,
                    OffsetDateTime.now().minusDays(30), OffsetDateTime.now().plusMonths(6), true
            );
            khuyenMaiRepository.save(km);
        }
    }

    private QuyenEntity taoQuyen(String ma, String ten) {
        return taoQuyen(ma, ten, ten);
    }

    private QuyenEntity taoQuyen(String ma, String ten, String moTa) {
        return quyenRepository.findByMa(ma).orElseGet(() -> {
            QuyenEntity q = new QuyenEntity();
            q.setMa(ma);
            q.setTen(ten);
            q.setMoTa(moTa);
            return quyenRepository.save(q);
        });
    }

    private VaiTroEntity taoVaiTro(String ma, String ten) {
        return vaiTroRepository.findByMa(ma).orElseGet(() -> {
            VaiTroEntity vt = new VaiTroEntity();
            vt.setMa(ma);
            vt.setTen(ten);
            vt.setDangHoatDong(true);
            return vaiTroRepository.save(vt);
        });
    }

    private void taoTaiKhoan(String user, String pass, String hoTen, String email, Set<VaiTroEntity> vaiTros) {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.findByTenDangNhap(user).orElseGet(TaiKhoanNoiBoEntity::new);
        tk.setTenDangNhap(user);
        tk.setMatKhauHash(passwordEncoder.encode(pass));
        tk.setHoTen(hoTen);
        tk.setEmail(email);
        tk.setDangHoatDong(true);
        tk.setVaiTros(new HashSet<>(vaiTros));
        taiKhoanRepository.save(tk);
    }

    private TinhThanhEntity taoTinh(String ma, String ten) {
        return tinhThanhRepository.findByMa(ma).orElseGet(() -> {
            TinhThanhEntity tt = new TinhThanhEntity();
            tt.setMa(ma);
            tt.setTen(ten);
            tt.setDangHieuLuc(true);
            return tinhThanhRepository.save(tt);
        });
    }

    private PhuongXaEntity taoPhuong(String ma, String ten, TinhThanhEntity tinh, KhuVucVanChuyenEntity kv) {
        return phuongXaRepository.findByMa(ma).orElseGet(() -> {
            PhuongXaEntity px = new PhuongXaEntity();
            px.setMa(ma);
            px.setTen(ten);
            px.setTinhThanhId(tinh.getId());
            px.setKhuVucVanChuyenId(kv.getId());
            px.setTinhThanh(tinh);
            px.setKhuVucVanChuyen(kv);
            px.setDangHieuLuc(true);
            return phuongXaRepository.save(px);
        });
    }

    private DanhMucEntity taoDanhMuc(String ten, String slug, String moTa, int thuTu) {
        return danhMucRepository.findBySlug(slug).orElseGet(() -> {
            DanhMucEntity dm = new DanhMucEntity();
            dm.setTen(ten);
            dm.setSlug(slug);
            dm.setMoTa(moTa);
            dm.setThuTu(thuTu);
            dm.setDangHoatDong(true);
            return danhMucRepository.save(dm);
        });
    }

    private SanPhamEntity taoSanPham(Long dmId, String ten, String slug, String moTaNgan, String moTa, String anhUrl) {
        return sanPhamRepository.findBySlug(slug).orElseGet(() -> {
            SanPhamEntity sp = new SanPhamEntity();
            sp.setDanhMucId(dmId);
            sp.setTen(ten);
            sp.setSlug(slug);
            sp.setMoTaNgan(moTaNgan);
            sp.setMoTa(moTa);
            sp.setTrangThai("CONG_KHAI");
            SanPhamEntity savedSp = sanPhamRepository.save(sp);

            AnhSanPhamEntity anh = new AnhSanPhamEntity();
            anh.setSanPhamId(savedSp.getId());
            anh.setObjectKey(anhUrl);
            anh.setLaAnhDaiDien(true);
            anh.setThuTu(1);
            anhSanPhamRepository.save(anh);

            return savedSp;
        });
    }

    private void taoBienThe(Long spId, String ten, String sku, String quyCach, BigDecimal gia, int ton) {
        if (bienTheRepository.findBySku(sku).isEmpty()) {
            BienTheSanPhamEntity bt = new BienTheSanPhamEntity();
            bt.setSanPhamId(spId);
            bt.setTenBienThe(ten);
            bt.setSku(sku);
            bt.setQuyCach(quyCach);
            bt.setGiaBan(gia);
            bt.setSoLuongTon(ton);
            bt.setDangKinhDoanh(true);
            bienTheRepository.save(bt);
        }
    }

    private DonHangEntity taoDonHangMau(
            PhuongXaEntity px, TinhThanhEntity tinh, SanPhamEntity sp, Long bangPhiId,
            String ma, String trangThai, String hoTen, String sdt, String diaChi,
            String ghiChu, BigDecimal tienHang, BigDecimal phiShip, BigDecimal tongCod
    ) {
        DonHangEntity d = new DonHangEntity();
        d.setMaDonHang(ma);
        d.setTrangThai(trangThai);
        d.setHoTenNguoiNhan(hoTen);
        d.setSoDienThoai(sdt);
        d.setTinhThanhId(tinh.getId());
        d.setPhuongXaId(px.getId());
        d.setDiaChiChiTiet(diaChi);
        d.setMaTinhSnapshot(tinh.getMa());
        d.setTenTinhSnapshot(tinh.getTen());
        d.setMaPhuongXaSnapshot(px.getMa());
        d.setTenPhuongXaSnapshot(px.getTen());
        d.setBangPhiVanChuyenId(bangPhiId);
        d.setLoaiQuyTacPhi("KM_STEP");
        d.setNguonKhoangCach("GEOAPIFY_PRECISE");
        d.setKhoangCachKm(BigDecimal.valueOf(3.5));
        d.setPhuongThucTinhPhi("KM_STEP");
        d.setKhuVucVanChuyenSnapshot("TAY_NGUYEN");
        d.setPhuongThucThanhToan("COD");
        d.setGhiChuGiaoHang(ghiChu);
        d.setTienHang(tienHang);
        d.setPhiVanChuyen(phiShip);
        d.setTongCod(tongCod);
        d.setSoNgayGiaoMin((short) 1);
        d.setSoNgayGiaoMax((short) 3);
        d.setKhoaIdempotency(UUID.randomUUID().toString());
        d.setHashYeuCau(UUID.randomUUID().toString());
        DonHangEntity savedD = donHangRepository.save(d);

        List<BienTheSanPhamEntity> bts = bienTheRepository.findBySanPhamIdAndDeletedAtIsNullOrderByGiaBanAsc(sp.getId());
        BienTheSanPhamEntity bt = bts.isEmpty() ? null : bts.get(0);

        ChiTietDonHangEntity ct = new ChiTietDonHangEntity();
        ct.setDonHangId(savedD.getId());
        ct.setBienTheSanPhamId(bt != null ? bt.getId() : 1L);
        ct.setTenSanPhamSnapshot(sp.getTen());
        ct.setTenBienTheSnapshot(bt != null ? bt.getTenBienThe() : "Quy cách tiêu chuẩn");
        ct.setSkuSnapshot(bt != null ? bt.getSku() : "DEMO-SKU-01");
        ct.setQuyCachSnapshot(bt != null ? bt.getQuyCach() : "Hộp chuẩn");
        ct.setSoLuong(2);
        ct.setDonGia(tienHang.divide(BigDecimal.valueOf(2)));
        ct.setThanhTien(tienHang);
        chiTietDonHangRepository.save(ct);

        QuyenTruyCapDonHangEntity grantBill = new QuyenTruyCapDonHangEntity();
        grantBill.setDonHangId(savedD.getId());
        grantBill.setMucDich("XEM_DON");
        grantBill.setTokenHash("demo-bill-token-hash-" + ma);
        quyenTruyCapRepository.save(grantBill);

        LichSuDonHangEntity ls = new LichSuDonHangEntity();
        ls.setDonHangId(savedD.getId());
        ls.setTrangThaiMoi(trangThai);
        ls.setHanhDong("KHOI_TAO_DON");
        ls.setNguonThaoTac("KHACH_HANG");
        lichSuDonHangRepository.save(ls);

        return savedD;
    }

    private void taoHangVanChuyenNeuChuaCo(
            String maHang, String tenHang, boolean dangBat, boolean macDinh, boolean sandbox,
            String maDichVu, String tenDichVu, int thuTu, String ghiChu
    ) {
        if (hangVanChuyenRepository.findByMaHang(maHang).isPresent()) {
            return;
        }
        CauHinhHangVanChuyenEntity entity = new CauHinhHangVanChuyenEntity();
        entity.setMaHang(maHang);
        entity.setTenHang(tenHang);
        entity.setDangBat(dangBat);
        entity.setMacDinh(macDinh);
        entity.setCheDoSandbox(sandbox);
        entity.setHoTroCod(true);
        entity.setMaDichVuMacDinh(maDichVu);
        entity.setTenDichVuMacDinh(tenDichVu);
        entity.setThuTu(thuTu);
        entity.setGhiChuCauHinh(ghiChu);
        hangVanChuyenRepository.save(entity);
    }
}
