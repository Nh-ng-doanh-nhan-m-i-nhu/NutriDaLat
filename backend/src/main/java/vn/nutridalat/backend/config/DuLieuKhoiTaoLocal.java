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

        SanPhamEntity sp26 = taoSanPham(dmTra.getId(), "Trà Ô Long Tứ Quý Cầu Đất", "tra-o-long-tu-quy-cau-dat",
                "Búp trà Ô Long Tứ Quý viên tròn xanh mướt, hương hoa lan thanh khiết, hậu ngọt sâu lắng.",
                "Trồng trên độ cao 1.650m tại Cầu Đất, thu hái thủ công 1 tôm 2 lá non. Quy trình lên men bán phần giữ trọn tinh chất polyphenol, nước trà vàng xanh trong vắt, càng pha càng ngọt hậu.",
                "https://images.unsplash.com/photo-1576092768241-dec231879fc3?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp26.getId(), "Gói hút chân không 100g", "OLONG-TQ-100G", "Gói bạc 100g", BigDecimal.valueOf(120000), 90);
        taoBienThe(sp26.getId(), "Hộp thiếc 250g cao cấp", "OLONG-TQ-250G", "Hộp thiếc 250g", BigDecimal.valueOf(280000), 60);

        // SP 27: Trà Ô Long Kim Tuyên Sữa
        SanPhamEntity sp27 = taoSanPham(dmTra.getId(), "Trà Ô Long Kim Tuyên Hương Sữa", "tra-o-long-kim-tuyen-sua",
                "Giống trà Kim Tuyên thuần chủng tỏa hương sữa non tự nhiên mà không cần tẩm ướp hương liệu.",
                "Nhờ khí hậu sương mù quanh năm và thổ nhưỡng bazan Cầu Đất, lá trà Kim Tuyên tích tụ hợp chất lactone tạo mùi thơm béo nhẹ như sữa tươi cùng vị chát cực êm.",
                "https://images.unsplash.com/photo-1556679343-c7306c1976bc?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp27.getId(), "Gói hút chân không 100g", "OLONG-KT-100G", "Gói bạc 100g", BigDecimal.valueOf(135000), 85);
        taoBienThe(sp27.getId(), "Hộp gỗ quà tặng 250g", "OLONG-KT-250G", "Hộp gỗ 250g", BigDecimal.valueOf(310000), 45);

        // SP 28: Trà Sen Tây Hồ Ướp Búp Cầu Đất
        SanPhamEntity sp28 = taoSanPham(dmTra.getId(), "Trà Sen Ướp Búp Xanh Cầu Đất", "tra-sen-uop-bup-xanh-cau-dat",
                "Trà xanh móc câu Cầu Đất ướp gạo sen Bách Diệp, hương thơm thanh tao sang trọng.",
                "Sự giao thoa giữa búp trà xanh vùng cao Đà Lạt và nhị sen tươi tuyển chọn. Nước trà xanh vàng óng ánh, vị tiền chát hậu ngọt quyện hương sen dịu dàng thư thái.",
                "https://images.unsplash.com/photo-1594631252845-29fc4cc8cde9?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp28.getId(), "Hộp 100g", "TRA-SEN-100G", "Hộp giấy mỹ thuật 100g", BigDecimal.valueOf(145000), 75);
        taoBienThe(sp28.getId(), "Hộp 200g biếu tặng", "TRA-SEN-200G", "Hộp thiếc 200g", BigDecimal.valueOf(270000), 50);

        // SP 29: Trà Hoa Cúc Đường Phèn Mật Ong
        SanPhamEntity sp29 = taoSanPham(dmTra.getId(), "Trà Hoa Cúc Chi Sấy Lạnh Đà Lạt", "tra-hoa-cuc-chi-say-lanh",
                "Hoa cúc chi vàng ươm nguyên bông sấy thăng hoa, thanh nhiệt sáng mắt, an thần dễ ngủ.",
                "Những nụ cúc chi trồng hữu cơ tại Thái Phiên - Đà Lạt được sấy lạnh giữ nguyên hình dáng, màu vàng tươi và tinh dầu tự nhiên. Thích hợp uống buổi tối giúp giảm căng thẳng.",
                "https://images.unsplash.com/photo-1597481499750-3e6b22637e12?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp29.getId(), "Hũ thủy tinh 80g", "TRA-CUC-80G", "Hũ thủy tinh 80g", BigDecimal.valueOf(95000), 100);
        taoBienThe(sp29.getId(), "Túi zip 200g", "TRA-CUC-200G", "Túi zip 200g", BigDecimal.valueOf(190000), 70);

        // SP 30: Trà Gừng Mật Ong Hòa Tan DalatFarm
        SanPhamEntity sp30 = taoSanPham(dmTra.getId(), "Trà Gừng Sẻ Cao Nguyên Sấy Mộc", "tra-gung-se-cao-nguyen",
                "Gừng sẻ củ nhỏ cay nồng kết hợp cỏ ngọt tự nhiên, làm ấm cơ thể và hỗ trợ tiêu hóa.",
                "Gừng sẻ trồng trên đất đồi Lâm Đồng giàu tinh dầu gingerol, thái lát mỏng sấy nhiệt thấp cùng lá cỏ ngọt Stevia giúp vị cay ấm dễ uống, không dùng đường tinh luyện.",
                "https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp30.getId(), "Túi zip 150g", "TRA-GUNG-150G", "Túi zip 150g", BigDecimal.valueOf(75000), 110);
        taoBienThe(sp30.getId(), "Hộp 300g", "TRA-GUNG-300G", "Hộp giấy 300g", BigDecimal.valueOf(135000), 80);

        // SP 31: Trà Thảo Mộc Ngủ Ngon Lạc Tiên Tâm Sen
        SanPhamEntity sp31 = taoSanPham(dmTra.getId(), "Trà Thảo Mộc An Thần Đà Lạt", "tra-thao-moc-an-than-da-lat",
                "Phối trộn lạc tiên, hoa cúc, táo đỏ và cỏ ngọt giúp thư giãn hệ thần kinh, ngủ sâu giấc.",
                "Công thức thảo mộc 100% tự nhiên không caffeine, hương thơm dịu nhẹ từ hoa cúc và táo đỏ Đà Lạt giúp xua tan mệt mỏi sau ngày dài làm việc.",
                "https://images.unsplash.com/photo-1563822249548-9a72b6353cd1?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp31.getId(), "Hộp 20 túi lọc", "TRA-ANTHAN-20", "Hộp 20 túi lọc tam giác", BigDecimal.valueOf(85000), 120);
        taoBienThe(sp31.getId(), "Túi rời 200g", "TRA-ANTHAN-200G", "Túi zip 200g", BigDecimal.valueOf(115000), 90);

        // SP 32: Trà Dâu Tằm Hibiscus Đỏ Đà Lạt
        SanPhamEntity sp32 = taoSanPham(dmTra.getId(), "Trà Hoa Atiso Đỏ Hibiscus Đà Lạt", "tra-hoa-atiso-do-hibiscus",
                "Đài hoa Hibiscus đỏ thẫm sấy dẻo nhẹ, vị chua thanh giàu vitamin C và chất chống oxy hóa.",
                "Trồng sạch tại Đơn Dương, đài hoa dày mọng được sấy giữ nguyên sắc đỏ ruby tự nhiên. Có thể pha trà nóng hoặc ủ lạnh làm thức uống giải nhiệt mùa hè.",
                "https://images.unsplash.com/photo-1597481499750-3e6b22637e12?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp32.getId(), "Hũ pet 150g", "HIBISCUS-150G", "Hũ pet 150g", BigDecimal.valueOf(79000), 95);
        taoBienThe(sp32.getId(), "Túi zip 300g", "HIBISCUS-300G", "Túi zip 300g", BigDecimal.valueOf(140000), 65);

        // SP 33: Trà Đen Bá Tước Earl Grey Cầu Đất
        SanPhamEntity sp33 = taoSanPham(dmTra.getId(), "Hồng Trà Bá Tước Vỏ Cam Đà Lạt", "hong-tra-ba-tuoc-vo-cam",
                "Hồng trà Cầu Đất ủ tinh dầu cam Bergamot và vỏ cam vàng sấy, hương thơm quý phái.",
                "Lá hồng trà lên men toàn phần kết hợp tinh dầu cam tự nhiên tạo nên thức uống kinh điển, lý tưởng để pha trà sữa hoặc thưởng thức kèm bánh ngọt buổi chiều.",
                "https://images.unsplash.com/photo-1576092768241-dec231879fc3?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp33.getId(), "Hộp thiếc 120g", "EARL-GREY-120G", "Hộp thiếc 120g", BigDecimal.valueOf(110000), 80);
        taoBienThe(sp33.getId(), "Túi lớn 500g pha chế", "EARL-GREY-500G", "Túi bạc 500g", BigDecimal.valueOf(320000), 40);

        // SP 34: Cao Atiso Lá Tươi Đà Lạt Cô Đặc
        SanPhamEntity sp34 = taoSanPham(dmTra.getId(), "Cao Mềm Atiso Lá Tươi Đà Lạt", "cao-mem-atiso-la-tuoi",
                "Chiết xuất 100% lá tươi atiso cô đặc chân không, mát gan, giải độc, giảm nóng trong hiệu quả.",
                "Nấu từ lá atiso tươi thu hái đúng lứa tại phường 11 Đà Lạt, cô đặc ở nhiệt độ kiểm soát để không làm cháy dược tính, tan nhanh trong nước ấm.",
                "https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp34.getId(), "Hũ thủy tinh 200g", "CAO-ATISO-200G", "Hũ thủy tinh 200g", BigDecimal.valueOf(145000), 75);
        taoBienThe(sp34.getId(), "Hộp 5 hũ x 100g", "CAO-ATISO-500G", "Hộp quà 500g", BigDecimal.valueOf(340000), 45);

        // SP 35: Trà Xanh Thái Nguyên - Cầu Đất Tuyển Chọn
        SanPhamEntity sp35 = taoSanPham(dmTra.getId(), "Trà Xanh Búp Non Cầu Đất Mộc", "tra-xanh-bup-non-cau-dat",
                "Búp trà xanh sao tay truyền thống giữ nguyên lớp tuyết trắng, vị chát dịu, ngọt hậu bền bỉ.",
                "Thu hái vào sáng sớm khi sương còn đọng trên lá, sao bằng chảo gang nhiệt chuẩn giúp cánh trà xoăn chặt, nước xanh trong và dậy hương cốm non.",
                "https://images.unsplash.com/photo-1556679343-c7306c1976bc?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp35.getId(), "Túi hút chân không 200g", "TRA-XANH-200G", "Túi bạc 200g", BigDecimal.valueOf(90000), 100);
        taoBienThe(sp35.getId(), "Túi hút chân không 500g", "TRA-XANH-500G", "Túi bạc 500g", BigDecimal.valueOf(210000), 70);

        // ================= NHÓM CÀ PHÊ CẦU ĐẤT (SP 36 - SP 45) =================

        // SP 36: Cà Phê Arabica Cầu Đất Chế Biến Ướt (Washed)
        SanPhamEntity sp36 = taoSanPham(dmCaPhe.getId(), "Cà Phê Arabica Cầu Đất Washed", "ca-phe-arabica-cau-dat-washed",
                "100% Arabica Bourbon & Catimor vùng Cầu Đất, chua thanh tao nhã, hương hoa cam và caramel.",
                "Chế biến ướt tiêu chuẩn Specialty Coffee, rang mức Medium giúp giữ trọn độ acid trái cây tươi sáng, hậu vị ngọt sạch kéo dài nơi cuống họng.",
                "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp36.getId(), "Gói hạt 250g", "ARA-WASH-250H", "Gói van 1 chiều 250g (Hạt)", BigDecimal.valueOf(145000), 85);
        taoBienThe(sp36.getId(), "Gói bột Pour Over 250g", "ARA-WASH-250B", "Gói van 1 chiều 250g (Bột)", BigDecimal.valueOf(145000), 80);

        // SP 37: Cà Phê Arabica Chế Biến Mật Ong (Honey Process)
        SanPhamEntity sp37 = taoSanPham(dmCaPhe.getId(), "Cà Phê Arabica Honey Cầu Đất", "ca-phe-arabica-honey-cau-dat",
                "Giữ lại lớp chất nhầy quả chín khi phơi giàn, tạo vị ngọt mật ong đậm đà và body dày dặn.",
                "Quả cà phê chín đỏ 100% được xát vỏ và phơi trên giàn lưới trong nhà kính 18 ngày, tạo nên hương vị trái cây chín mọng hòa quyện socola sữa.",
                "https://images.unsplash.com/photo-1587734195503-904fca47e0e9?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp37.getId(), "Gói hạt 250g", "ARA-HONEY-250H", "Gói van 1 chiều 250g (Hạt)", BigDecimal.valueOf(165000), 70);
        taoBienThe(sp37.getId(), "Gói hạt 500g", "ARA-HONEY-500H", "Gói van 1 chiều 500g (Hạt)", BigDecimal.valueOf(310000), 50);

        // SP 38: Cà Phê Arabica Natural Lên Men Tự Nhiên
        SanPhamEntity sp38 = taoSanPham(dmCaPhe.getId(), "Cà Phê Arabica Natural Hương Rượu Vang", "ca-phe-arabica-natural-vang",
                "Phơi nguyên quả chín trên giàn cao, bùng nổ hương dâu rừng, mít chín và rượu vang đỏ.",
                "Quy trình lên men tự nhiên nguyên trái giúp đường từ thịt quả thẩm thấu sâu vào nhân hạt, mang lại trải nghiệm Pour Over độc đáo đầy mê hoặc.",
                "https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp38.getId(), "Gói hạt 250g", "ARA-NAT-250H", "Gói van 1 chiều 250g (Hạt)", BigDecimal.valueOf(180000), 60);

        // SP 39: Cà Phê Espresso House Blend DalatFarm
        SanPhamEntity sp39 = taoSanPham(dmCaPhe.getId(), "Cà Phê Espresso Crema Dày DalatFarm", "ca-phe-espresso-crema-dalatfarm",
                "Phối trộn 60% Arabica Cầu Đất & 40% Robusta Honey, lớp crema vàng hổ phách dày mịn.",
                "Rang chuẩn mức Medium-Dark dành riêng cho máy pha Espresso, cân bằng hoàn hảo giữa hương thơm quyến rũ và độ đậm đà khi kết hợp cùng sữa tươi.",
                "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp39.getId(), "Gói hạt 500g", "ESP-BLEND-500H", "Gói van 1 chiều 500g (Hạt)", BigDecimal.valueOf(240000), 95);
        taoBienThe(sp39.getId(), "Gói hạt 1kg cho quán", "ESP-BLEND-1000H", "Gói van 1 chiều 1kg (Hạt)", BigDecimal.valueOf(450000), 60);

        // SP 40: Cà Phê Phin Giấy Túi Lọc Drip Bag Cầu Đất
        SanPhamEntity sp40 = taoSanPham(dmCaPhe.getId(), "Cà Phê Phin Giấy Drip Bag Cầu Đất", "ca-phe-phin-giay-drip-bag",
                "Cà phê rang xay nguyên chất đóng phin giấy tiện lợi, chỉ cần nước sôi là có ly cà phê chuẩn vị.",
                "Sử dụng 100% Arabica Cầu Đất xay chuẩn cỡ hạt pha Drip, đóng gói ni-tơ giữ trọn hương thơm tươi mới cho dân văn phòng và người hay đi du lịch.",
                "https://images.unsplash.com/photo-1587734195503-904fca47e0e9?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp40.getId(), "Hộp 10 gói x 12g", "DRIP-BAG-10", "Hộp 10 phin giấy", BigDecimal.valueOf(115000), 110);
        taoBienThe(sp40.getId(), "Hộp 20 gói x 12g", "DRIP-BAG-20", "Hộp 20 phin giấy", BigDecimal.valueOf(215000), 75);

        // SP 41: Cà Phê Cold Brew Túi Ủ Lạnh Đà Lạt
        SanPhamEntity sp41 = taoSanPham(dmCaPhe.getId(), "Cà Phê Túi Lọc Ủ Lạnh Cold Brew", "ca-phe-tui-loc-u-lanh-cold-brew",
                "Ủ lạnh trong ngăn mát 12-16 tiếng cho vị cà phê mượt mà, ít đắng, thơm hương cam thảo và socola.",
                "Hạt Arabica Cầu Đất rang nhẹ xay thô đóng túi lọc không dệt an toàn, giảm 65% độ axit so với pha nóng, cực kỳ êm dịu cho dạ dày.",
                "https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp41.getId(), "Hộp 5 túi x 25g", "COLD-BREW-5", "Hộp 5 túi ủ lạnh", BigDecimal.valueOf(95000), 90);
        taoBienThe(sp41.getId(), "Hộp 10 túi x 25g", "COLD-BREW-10", "Hộp 10 túi ủ lạnh", BigDecimal.valueOf(180000), 65);

        // SP 42: Cà Phê Muối Hòa Tan Đặc Sản DalatFarm
        SanPhamEntity sp42 = taoSanPham(dmCaPhe.getId(), "Cà Phê Muối Hòa Tan DalatFarm", "ca-phe-muoi-hoa-tan-dalatfarm",
                "Vị mặn nhẹ tinh tế của muối biển hòa quyện cà phê Robusta đậm đà và kem béo mịn màng.",
                "Công thức cà phê muối chuẩn vị hiện đại trong gói hòa tan tiện lợi, làm nổi bật vị ngọt hậu của cà phê mà không gây ngấy.",
                "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp42.getId(), "Hộp 12 gói x 18g", "CF-MUOI-12", "Hộp 12 gói", BigDecimal.valueOf(75000), 130);
        taoBienThe(sp42.getId(), "Hộp 24 gói x 18g", "CF-MUOI-24", "Hộp 24 gói", BigDecimal.valueOf(140000), 85);

        // SP 43: Cà Phê Sữa Dừa Hòa Tan Cao Nguyên
        SanPhamEntity sp43 = taoSanPham(dmCaPhe.getId(), "Cà Phê Sữa Dừa Hòa Tan DalatFarm", "ca-phe-sua-dua-hoa-tan",
                "Cốt dừa Bến Tre sấy lạnh béo thơm kết hợp cà phê Lâm Đồng rang đậm, uống đá cực cuốn.",
                "Hương dừa tự nhiên thơm ngát quyện cùng vị đắng thanh của cà phê nguyên chất, mang lại cảm giác sảng khoái ngay từ ngụm đầu tiên.",
                "https://images.unsplash.com/photo-1587734195503-904fca47e0e9?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp43.getId(), "Hộp 12 gói x 20g", "CF-DUA-12", "Hộp 12 gói", BigDecimal.valueOf(79000), 120);

        // SP 44: Cà Phê Đen Hòa Tan Sấy Lạnh Freeze-Dried
        SanPhamEntity sp44 = taoSanPham(dmCaPhe.getId(), "Cà Phê Đen Sấy Lạnh Nguyên Chất", "ca-phe-den-say-lanh-nguyen-chat",
                "Công nghệ sấy thăng hoa ở -40°C giữ trọn 99% hương thơm như cà phê vừa pha máy.",
                "Không đường, không phụ gia, tinh thể cà phê tan nhanh trong cả nước lạnh lẫn nước nóng, phù hợp làm Americano tại nhà trong 5 giây.",
                "https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp44.getId(), "Hũ thủy tinh 100g", "CF-FREEZE-100G", "Hũ thủy tinh 100g", BigDecimal.valueOf(155000), 75);

        // SP 45: Cà Phê Moka Cầu Đất Thượng Hạng
        SanPhamEntity sp45 = taoSanPham(dmCaPhe.getId(), "Cà Phê Moka Cầu Đất Hoàng Gia", "ca-phe-moka-cau-dat-hoang-gia",
                "Nữ hoàng cà phê Việt Nam với hương thơm nồng nàn quyến rũ, vị chua thanh và hậu ngọt sâu.",
                "Giống Moka cổ quý hiếm trồng tại vùng đất lạnh Cầu Đất, sản lượng hạn chế, đem lại tách cà phê tinh tế bậc nhất cho người sành điệu.",
                "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp45.getId(), "Hộp thiếc 250g (Hạt)", "CF-MOKA-250H", "Hộp thiếc 250g", BigDecimal.valueOf(220000), 40);
        taoBienThe(sp45.getId(), "Hộp thiếc 250g (Bột)", "CF-MOKA-250B", "Hộp thiếc 250g", BigDecimal.valueOf(220000), 40);

        // ================= NHÓM MATCHA & CACAO (SP 46 - SP 52) =================

        // SP 46: Bột Matcha Nguyên Chất Vụ Xuân Cầu Đất (Ceremonial)
        SanPhamEntity sp46 = taoSanPham(dmMatcha.getId(), "Bột Matcha Vụ Xuân Cầu Đất Ceremonial", "bot-matcha-vu-xuan-ceremonial",
                "Bột trà xanh matcha nghiền cối đá granite siêu mịn, màu xanh ngọc bích, vị umami ngọt hậu.",
                "Lá trà Tencha che bóng 21 ngày trước thu hoạch vụ xuân, tách gân lá và nghiền chậm giữ nguyên hàm lượng L-Theanine và diệp lục cao nhất.",
                "https://images.unsplash.com/photo-1536256263959-770b48d82b0a?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp46.getId(), "Hũ thiếc 50g", "MATCHA-CER-50G", "Hũ thiếc chống sáng 50g", BigDecimal.valueOf(165000), 70);
        taoBienThe(sp46.getId(), "Hũ thiếc 100g", "MATCHA-CER-100G", "Hũ thiếc chống sáng 100g", BigDecimal.valueOf(310000), 45);

        // SP 47: Bột Matcha Làm Bánh & Pha Chế (Culinary)
        SanPhamEntity sp47 = taoSanPham(dmMatcha.getId(), "Bột Matcha Pha Chế & Làm Bánh DalatFarm", "bot-matcha-pha-che-lam-banh",
                "Bột matcha nguyên chất 100% không pha tạp, vị trà đậm rõ nét lý tưởng cho pha chế và làm bánh.",
                "Giữ màu xanh đẹp mắt khi nướng bánh Tiramisu, Nama Chocolate hoặc pha trà sữa matcha đá xay cho quán cà phê và gia đình.",
                "https://images.unsplash.com/photo-1536256263959-770b48d82b0a?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp47.getId(), "Túi zip bạc 100g", "MATCHA-CUL-100G", "Túi bạc 100g", BigDecimal.valueOf(110000), 110);
        taoBienThe(sp47.getId(), "Túi zip bạc 500g", "MATCHA-CUL-500G", "Túi bạc 500g", BigDecimal.valueOf(480000), 50);

        // SP 48: Bột Houjicha Trà Rang Nhật Bản - Cầu Đất
        SanPhamEntity sp48 = taoSanPham(dmMatcha.getId(), "Bột Trà Rang Houjicha Cầu Đất", "bot-tra-rang-houjicha-cau-dat",
                "Lá trà xanh Cầu Đất rang ở nhiệt độ cao rồi nghiền mịn, hương khói caramel ấm áp, cực ít caffeine.",
                "Hương thơm nồng nàn gợi nhớ socola nướng và hạt dẻ rang, thích hợp pha Houjicha Latte uống buổi tối mà không gây mất ngủ.",
                "https://images.unsplash.com/photo-1542990253-0d0f5be5f0ed?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp48.getId(), "Túi zip bạc 100g", "HOUJICHA-100G", "Túi bạc 100g", BigDecimal.valueOf(125000), 80);
        taoBienThe(sp48.getId(), "Túi zip bạc 250g", "HOUJICHA-250G", "Túi bạc 250g", BigDecimal.valueOf(280000), 55);

        // SP 49: Cacao Sữa Hạt Nhân Hòa Tan DalatFarm
        SanPhamEntity sp49 = taoSanPham(dmMatcha.getId(), "Cacao Sữa Óc Chó Hạnh Nhân Hòa Tan", "cacao-sua-oc-cho-hanh-nhan",
                "Bột cacao nguyên chất kết hợp sữa thực vật từ hạt óc chó và hạnh nhân, bổ dưỡng ít ngọt.",
                "Thức uống dinh dưỡng giàu Omega-3 và chất chống oxy hóa cho bữa sáng năng lượng hoặc bữa phụ lành mạnh cho cả gia đình.",
                "https://images.unsplash.com/photo-1542990253-0d0f5be5f0ed?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp49.getId(), "Hộp 10 gói x 25g", "CACAO-HAT-10", "Hộp 250g", BigDecimal.valueOf(98000), 95);

        // SP 50: Bột Ngũ Cốc Hạt Sen Gạo Lứt Đà Lạt
        SanPhamEntity sp50 = taoSanPham(dmMatcha.getId(), "Bột Ngũ Cốc 12 Loại Hạt Rang Mộc", "bot-ngu-coc-12-loai-hat",
                "Xay mịn từ hạt sen, đậu đỏ, óc chó, macca, hạnh nhân và gạo lứt huyết rồng rang chín thơm bùi.",
                "Không đường, không chất bảo quản, giàu đạm thực vật và chất xơ giúp no lâu, hỗ trợ kiểm soát cân nặng và lợi sữa cho mẹ sau sinh.",
                "https://images.unsplash.com/photo-1542990253-0d0f5be5f0ed?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp50.getId(), "Hũ thiếc 500g", "NGUCOC-500G", "Hũ thiếc 500g", BigDecimal.valueOf(145000), 90);

        // SP 51: Bột Rau Má Đậu Xanh Sấy Lạnh Đà Lạt
        SanPhamEntity sp51 = taoSanPham(dmMatcha.getId(), "Bột Rau Má Đậu Xanh Sấy Lạnh Nguyên Chất", "bot-rau-ma-dau-xanh-say-lanh",
                "Rau má tươi Đà Lạt sấy lạnh nghiền siêu mịn kết hợp đậu xanh bùi béo, thanh nhiệt giải độc.",
                "Công nghệ sấy lạnh giữ nguyên màu xanh tươi và dưỡng chất của rau má tươi, hòa tan nhanh trong nước mát chỉ sau 10 giây khuấy đều.",
                "https://images.unsplash.com/photo-1536256263959-770b48d82b0a?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp51.getId(), "Hộp 15 gói x 15g", "RAUMA-15", "Hộp 225g", BigDecimal.valueOf(89000), 100);

        // SP 52: Socola Đen Nguyên Chất 75% Cacao Lâm Đồng
        SanPhamEntity sp52 = taoSanPham(dmMatcha.getId(), "Socola Đen Thủ Công 75% Cacao Lâm Đồng", "socola-den-thu-cong-75-cacao",
                "Socola Bean-to-Bar từ hạt cacao Lâm Đồng lên men chuẩn, vị đắng thanh kèm hậu chua trái cây nhẹ.",
                "Không dùng chất béo thay thế bơ cacao, tan chảy mượt mà trong miệng, giàu flavonoid tốt cho tim mạch và tâm trạng.",
                "https://images.unsplash.com/photo-1542990253-0d0f5be5f0ed?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp52.getId(), "Thanh 80g hộp giấy", "CHOCO-75-80G", "Thanh 80g", BigDecimal.valueOf(85000), 80);

        // ================= NHÓM TRÁI CÂY SẤY & MỨT (SP 53 - SP 65) =================

        // SP 53: Hồng Treo Gió Công Nghệ Nhật Bản Đà Lạt
        SanPhamEntity sp53 = taoSanPham(dmSayMut.getId(), "Hồng Treo Gió Công Nghệ Nhật Bản Loại 1", "hong-treo-gio-cong-nghe-nhat",
                "Hồng vuông Đồng Nai - Đà Lạt treo gió tự nhiên 25 ngày, vỏ dai mịn, ruột tươm mật dẻo quánh.",
                "Tuyển chọn những quả hồng chín già không tì vết, gọt vỏ và treo trong nhà kính đón nắng gió cao nguyên. Bên trong ứa mật ngọt lịm như thạch.",
                "https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp53.getId(), "Hộp hút chân không 250g", "HONG-TREO-250G", "Hộp 250g (6-8 quả)", BigDecimal.valueOf(135000), 85);
        taoBienThe(sp53.getId(), "Hộp quà cao cấp 500g", "HONG-TREO-500G", "Hộp 500g (12-15 quả)", BigDecimal.valueOf(255000), 60);

        // SP 54: Dâu Tây Sấy Dẻo Nguyên Trái Đà Lạt
        SanPhamEntity sp54 = taoSanPham(dmSayMut.getId(), "Dâu Tây Đà Lạt Sấy Dẻo Nguyên Trái", "dau-tay-da-lat-say-deo",
                "Dâu tây New Zealand trồng thủy canh Đà Lạt sấy dẻo giữ nguyên trái, chua ngọt thơm lừng.",
                "Từng trái dâu đỏ mọng được sên nhẹ với đường phèn rồi sấy nhiệt thấp giúp giữ trọn hương thơm đặc trưng và độ dẻo mềm hấp dẫn.",
                "https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp54.getId(), "Hũ pet 150g", "DAU-DEO-150G", "Hũ pet 150g", BigDecimal.valueOf(95000), 90);
        taoBienThe(sp54.getId(), "Hũ pet 300g", "DAU-DEO-300G", "Hũ pet 300g", BigDecimal.valueOf(180000), 65);

        // SP 55: Dâu Tây Sấy Giòn Thăng Hoa
        SanPhamEntity sp55 = taoSanPham(dmSayMut.getId(), "Dâu Tây Sấy Giòn Thăng Hoa Nguyên Quả", "dau-tay-say-gion-thang-hoa",
                "Công nghệ sấy thăng hoa -35°C giữ nguyên hình dáng, màu đỏ tươi và vị chua ngọt giòn tan.",
                "100% dâu tây tươi Đà Lạt không thêm đường, giòn xốp tan ngay trong miệng, thích hợp ăn vặt healthy hoặc ăn kèm sữa chua ngũ cốc.",
                "https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp55.getId(), "Túi zip bạc 50g", "DAU-THANGHOA-50G", "Túi bạc 50g", BigDecimal.valueOf(89000), 75);
        taoBienThe(sp55.getId(), "Hũ pet 100g", "DAU-THANGHOA-100G", "Hũ pet 100g", BigDecimal.valueOf(165000), 50);

        // SP 56: Thơm (Dứa) Mật Sấy Dẻo Muối Ớt
        SanPhamEntity sp56 = taoSanPham(dmSayMut.getId(), "Thơm Mật Sấy Dẻo Vị Muối Ớt Tây Ninh", "thom-mat-say-deo-muoi-ot",
                "Khoanh thơm mật vàng ươm dẻo mềm áo lớp muối ớt cay nhẹ kích thích vị giác cực đã.",
                "Sự kết hợp thú vị giữa vị chua ngọt đậm đà của thơm chín cây và chút mặn cay hài hòa, món ăn vặt chống ngán được giới trẻ cực kỳ yêu thích.",
                "https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp56.getId(), "Túi zip 200g", "THOM-MUOIOT-200G", "Túi zip 200g", BigDecimal.valueOf(65000), 120);
        taoBienThe(sp56.getId(), "Hũ pet 400g", "THOM-MUOIOT-400G", "Hũ pet 400g", BigDecimal.valueOf(120000), 80);

        // SP 57: Chanh Dây Sấy Dẻo Nguyên Vỏ Đà Lạt
        SanPhamEntity sp57 = taoSanPham(dmSayMut.getId(), "Chanh Dây Đơn Dương Sấy Dẻo Chua Ngọt", "chanh-day-don-duong-say-deo",
                "Cơm chanh dây tươi sấy dẻo giữ trọn hương thơm nồng nàn và vị chua thanh sảng khoái.",
                "Chế biến từ chanh dây tím trồng tại Đơn Dương, giàu vitamin C và chất xơ, dẻo mềm thơm ngát hương nhiệt đới.",
                "https://images.unsplash.com/photo-1557800636-894a64c1696f?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp57.getId(), "Túi zip 200g", "CHANHDAY-200G", "Túi zip 200g", BigDecimal.valueOf(78000), 100);

        // SP 58: Mứt Dâu Tằm Nguyên Trái Đà Lạt
        SanPhamEntity sp58 = taoSanPham(dmSayMut.getId(), "Mứt Dâu Tằm Nguyên Trái Sên Đường Phèn", "mut-dau-tam-nguyen-trai",
                "Trái dâu tằm chín mọng sên thủ công cùng đường phèn, dùng pha nước giải khát hoặc phết bánh mì.",
                "Thu hái từ các vườn dâu tằm vùng ven Đà Lạt, giữ nguyên từng trái dâu căng mọng, vị chua ngọt thanh mát giàu anthocyanin chống lão hóa.",
                "https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp58.getId(), "Hũ thủy tinh 300g", "MUT-DAUTAM-300G", "Hũ thủy tinh 300g", BigDecimal.valueOf(75000), 110);
        taoBienThe(sp58.getId(), "Hũ thủy tinh 500g", "MUT-DAUTAM-500G", "Hũ thủy tinh 500g", BigDecimal.valueOf(115000), 75);

        // SP 59: Mứt Dâu Tây Đà Lạt Thủ Công
        SanPhamEntity sp59 = taoSanPham(dmSayMut.getId(), "Mứt Dâu Tây Đà Lạt Nguyên Miếng", "mut-dau-tay-da-lat-nguyen-mieng",
                "Sên từ 70% thịt dâu tây tươi Đà Lạt, không phẩm màu, không hương liệu nhân tạo.",
                "Kết cấu sánh mịn xen lẫn miếng dâu tây mềm ngọt, lý tưởng để phết bánh mì sandwich buổi sáng hoặc làm nhân bánh ngọt.",
                "https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp59.getId(), "Hũ thủy tinh 280g", "MUT-DAUTAY-280G", "Hũ thủy tinh 280g", BigDecimal.valueOf(85000), 95);

        // SP 60: Khoai Lang Tím Nhật Sấy Giòn Chân Không
        SanPhamEntity sp60 = taoSanPham(dmSayMut.getId(), "Khoai Lang Tím Đà Lạt Sấy Giòn", "khoai-lang-tim-da-lat-say-gion",
                "Khoai lang tím ruột đậm thái lát sấy chân không giòn rụm, vị bùi ngọt tự nhiên không tẩm đường.",
                "Giữ nguyên sắc tím đẹp mắt và hàm lượng chất chống oxy hóa cao, giòn tan vui miệng mà không gây ngấy dầu.",
                "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp60.getId(), "Túi zip 200g", "KHOAI-TIM-200G", "Túi zip 200g", BigDecimal.valueOf(45000), 130);
        taoBienThe(sp60.getId(), "Túi zip 400g", "KHOAI-TIM-400G", "Túi zip 400g", BigDecimal.valueOf(82000), 90);

        // SP 61: Trái Cây Thập Cẩm Sấy Giòn Đà Lạt
        SanPhamEntity sp61 = taoSanPham(dmSayMut.getId(), "Trái Cây Rau Củ Thập Cẩm Sấy Giòn", "trai-cay-rau-cu-thap-cam-say-gion",
                "Tổng hợp mít, chuối, khoai lang vàng, khoai tím, cà rốt và đậu bắp Đà Lạt sấy giòn rụm.",
                "Sấy chân không ở nhiệt độ thấp giúp rau củ giữ được màu sắc tự nhiên, độ giòn xốp và dưỡng chất vitamin thiết yếu.",
                "https://images.unsplash.com/photo-1628088062854-d1870b4553da?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp61.getId(), "Túi zip 250g", "THAP-CAM-250G", "Túi zip 250g", BigDecimal.valueOf(55000), 140);
        taoBienThe(sp61.getId(), "Túi zip 500g", "THAP-CAM-500G", "Túi zip 500g", BigDecimal.valueOf(105000), 100);

        // SP 62: Mứt Gừng Huế - Đà Lạt Cay Ấm Truyền Thống
        SanPhamEntity sp62 = taoSanPham(dmSayMut.getId(), "Mứt Gừng Sẻ Sấy Dẻo Cay Ấm", "mut-gung-se-say-deo-cay-am",
                "Lát gừng sẻ non dẻo mềm, cay ấm dịu nhẹ quyện đường mía thô, nhâm nhi cùng trà nóng cực hợp.",
                "Không tẩy trắng bằng hóa chất, giữ màu vàng ngà tự nhiên của củ gừng già cao nguyên, hỗ trợ giữ ấm cổ họng và tiêu hóa tốt.",
                "https://images.unsplash.com/photo-1557800636-894a64c1696f?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp62.getId(), "Hũ pet 200g", "MUT-GUNG-200G", "Hũ pet 200g", BigDecimal.valueOf(62000), 90);

        // SP 63: Kiwi Xanh Sấy Dẻo Chua Ngọt
        SanPhamEntity sp63 = taoSanPham(dmSayMut.getId(), "Kiwi Xanh Sấy Dẻo Tự Nhiên", "kiwi-xanh-say-deo-tu-nhien",
                "Lát kiwi cắt khoanh tròn đẹp mắt, dẻo mềm chua thanh giàu vitamin C và chất xơ.",
                "Sấy nhiệt thấp giữ nguyên hạt kiwi giòn nhẹ bên trong, vị chua ngọt cân bằng giúp giải ngấy hiệu quả.",
                "https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp63.getId(), "Túi zip 200g", "KIWI-200G", "Túi zip 200g", BigDecimal.valueOf(72000), 85);

        // SP 64: Mứt Hoa Hồng Đà Lạt Sên Đường Phèn
        SanPhamEntity sp64 = taoSanPham(dmSayMut.getId(), "Mứt Cánh Hoa Hồng Hữu Cơ Đà Lạt", "mut-canh-hoa-hong-huu-co",
                "Cánh hoa hồng cổ Đà Lạt trồng sạch sên đường phèn, hương thơm quyến rũ, dưỡng nhan thanh nhiệt.",
                "Thu hái cánh hoa hồng nhung vào sáng sớm, sên chậm tạo nên loại mứt thơm ngát dùng pha trà hoa hồng hoặc ăn kèm sữa chua.",
                "https://images.unsplash.com/photo-1597481499750-3e6b22637e12?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp64.getId(), "Hũ thủy tinh 250g", "MUT-HOAHONG-250G", "Hũ thủy tinh 250g", BigDecimal.valueOf(92000), 70);

        // SP 65: Cà Chua Bi Đà Lạt Sấy Dẻo
        SanPhamEntity sp65 = taoSanPham(dmSayMut.getId(), "Cà Chua Bi Đà Lạt Sấy Dẻo Nguyên Trái", "ca-chua-bi-da-lat-say-deo",
                "Cà chua bi đỏ mọng trồng nhà kính Đà Lạt sấy dẻo, vị chua ngọt dịu nhẹ giàu Lycopene đẹp da.",
                "Món ăn vặt lành mạnh ít calo, giữ nguyên độ căng mọng bên trong, thơm dịu như mứt trái cây cao cấp.",
                "https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp65.getId(), "Hũ pet 200g", "CACHUA-200G", "Hũ pet 200g", BigDecimal.valueOf(68000), 95);

        // ================= NHÓM HẠT DINH DƯỠNG (SP 66 - SP 75) =================

        // SP 66: Hạt Macca Lâm Hà Nứt Vỏ Tự Nhiên
        SanPhamEntity sp66 = taoSanPham(dmHat.getId(), "Hạt Macca Lâm Hà - Đà Lạt Nứt Vỏ", "hat-macca-lam-ha-nut-vo",
                "Nữ hoàng hạt khô trồng tại Lâm Hà, nhân trắng sữa giòn rụm, béo ngậy tan ngay đầu lưỡi.",
                "Thu hoạch đúng độ già, sấy nứt vỏ tự nhiên giúp tách hạt dễ dàng, giàu Omega 3-6-9 cực tốt cho tim mạch, trí não và mẹ bầu.",
                "https://images.unsplash.com/photo-1527515862127-a4fc05baf7a5?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp66.getId(), "Túi hút chân không 250g", "MACCA-250G", "Túi 250g kèm dụng cụ tách", BigDecimal.valueOf(95000), 110);
        taoBienThe(sp66.getId(), "Hộp thiếc 500g biếu tặng", "MACCA-500G", "Hộp thiếc 500g", BigDecimal.valueOf(180000), 80);

        // SP 67: Nhân Hạt Macca Tách Vỏ Sấy Chín
        SanPhamEntity sp67 = taoSanPham(dmHat.getId(), "Nhân Hạt Macca Tách Vỏ Sấy Mộc", "nhan-hat-macca-tach-vo",
                "100% nhân macca nguyên hạt loại A không vỡ vụn, tiện lợi thưởng thức ngay không cần tách vỏ.",
                "Sấy chín ở nhiệt độ thấp giữ trọn độ giòn béo nguyên bản và không bị hôi dầu, phù hợp làm sữa hạt hoặc ăn vặt mỗi ngày.",
                "https://images.unsplash.com/photo-1527515862127-a4fc05baf7a5?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp67.getId(), "Hũ pet 200g", "NHAN-MACCA-200G", "Hũ pet 200g", BigDecimal.valueOf(145000), 75);
        taoBienThe(sp67.getId(), "Hũ pet 400g", "NHAN-MACCA-400G", "Hũ pet 400g", BigDecimal.valueOf(275000), 50);

        // SP 68: Hạt Hạnh Nhân Rang Bơ Mật Ong
        SanPhamEntity sp68 = taoSanPham(dmHat.getId(), "Hạt Hạnh Nhân Mỹ Rang Bơ Mật Ong", "hat-hanh-nhan-rang-bo-mat-ong",
                "Hạnh nhân nguyên hạt giòn rụm áo lớp bơ lạt và mật ong rừng thơm lừng, béo bùi khó cưỡng.",
                "Hạt to đều, rang sấy giòn tan thấm vị ngọt dịu của mật ong hoa cà phê Tây Nguyên, bổ sung vitamin E và protein thực vật.",
                "https://images.unsplash.com/photo-1567620832903-9fc6debc209f?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp68.getId(), "Hũ pet 250g", "HANHNHAN-BO-250G", "Hũ pet 250g", BigDecimal.valueOf(110000), 95);
        taoBienThe(sp68.getId(), "Hũ pet 500g", "HANHNHAN-BO-500G", "Hũ pet 500g", BigDecimal.valueOf(205000), 65);

        // SP 69: Hạt Hạnh Nhân Rang Mộc Không Gia Vị
        SanPhamEntity sp69 = taoSanPham(dmHat.getId(), "Hạt Hạnh Nhân Nguyên Vị Rang Mộc", "hat-hanh-nhan-nguyen-vi-rang-moc",
                "100% hạnh nhân rang mộc không muối không đường, giữ trọn vị bùi béo tự nhiên cho người ăn kiêng.",
                "Phù hợp chế độ Eat Clean, Keto, tiểu đường hoặc dùng nấu sữa hạt dinh dưỡng tại nhà.",
                "https://images.unsplash.com/photo-1567620832903-9fc6debc209f?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp69.getId(), "Hũ pet 250g", "HANHNHAN-MOC-250G", "Hũ pet 250g", BigDecimal.valueOf(105000), 90);
        taoBienThe(sp69.getId(), "Hũ pet 500g", "HANHNHAN-MOC-500G", "Hũ pet 500g", BigDecimal.valueOf(195000), 60);

        // SP 70: Nhân Hạt Óc Chó Vàng Chandler
        SanPhamEntity sp70 = taoSanPham(dmHat.getId(), "Nhân Hạt Óc Chó Vàng Sấy Giòn", "nhan-hat-oc-cho-vang-say-gion",
                "Nhân óc chó vàng tỷ lệ nguyên nửa hạt cao, vị bùi béo thanh nhẹ, không chát gắt.",
                "Nguồn bổ sung axit béo Omega-3 thực vật dồi dào cho sự phát triển trí não của trẻ nhỏ, thai nhi và sức khỏe tim mạch.",
                "https://images.unsplash.com/photo-1527515862127-a4fc05baf7a5?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp70.getId(), "Hũ pet 200g", "OC-CHO-200G", "Hũ pet 200g", BigDecimal.valueOf(115000), 85);
        taoBienThe(sp70.getId(), "Hũ pet 400g", "OC-CHO-400G", "Hũ pet 400g", BigDecimal.valueOf(215000), 55);

        // SP 71: Hạt Sen Tươi Đà Lạt Sấy Giòn Ăn Liền
        SanPhamEntity sp71 = taoSanPham(dmHat.getId(), "Hạt Sen Tươi Sấy Giòn Nguyên Hạt", "hat-sen-tuoi-say-gion",
                "Hạt sen bở tơi sấy chân không giòn rụm, vị bùi ngọt thanh tao, ăn vặt cực kỳ tốt cho giấc ngủ.",
                "Đã tách sạch tim sen nên không bị đắng, giòn tan vui miệng, giàu đạm và khoáng chất giúp an thần bồi bổ cơ thể.",
                "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp71.getId(), "Hũ pet 200g", "HAT-SEN-200G", "Hũ pet 200g", BigDecimal.valueOf(95000), 90);
        taoBienThe(sp71.getId(), "Hũ pet 400g", "HAT-SEN-400G", "Hũ pet 400g", BigDecimal.valueOf(180000), 60);

        // SP 72: Hạt Điều Tỏi Ớt Lá Chanh Giòn Rụm
        SanPhamEntity sp72 = taoSanPham(dmHat.getId(), "Hạt Điều Rang Tỏi Ớt Lá Chanh", "hat-dieu-rang-toi-ot-la-chanh",
                "Hạt điều loại A giòn béo quyện cùng tỏi phi thơm lừng, lá chanh thái chỉ và ớt cay dịu.",
                "Vị mặn ngọt cay thơm hòa quyện hài hòa, không chiên ngập dầu nên ăn hoài không ngán, cực hợp làm món nhắm ngày lễ Tết.",
                "https://images.unsplash.com/photo-1527515862127-a4fc05baf7a5?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp72.getId(), "Hũ pet 250g", "DIEU-TOIOT-250G", "Hũ pet 250g", BigDecimal.valueOf(105000), 100);
        taoBienThe(sp72.getId(), "Hũ pet 500g", "DIEU-TOIOT-500G", "Hũ pet 500g", BigDecimal.valueOf(195000), 70);

        // SP 73: Granola Siêu Hạt Yến Mạch Mật Ong
        SanPhamEntity sp73 = taoSanPham(dmHat.getId(), "Granola Siêu Hạt Nướng Mật Ong DalatFarm", "granola-sieu-hat-nuong-mat-ong",
                "65% các loại hạt cao cấp (macca, óc chó, hạnh nhân, điều, bí xanh) nướng giòn cùng yến mạch và mật ong.",
                "Không đường tinh luyện, nướng chậm ở nhiệt độ thấp giữ độ giòn rụm thơm lừng, bữa sáng hoàn hảo khi ăn cùng sữa chua hoặc trái cây tươi.",
                "https://images.unsplash.com/photo-1567620832903-9fc6debc209f?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp73.getId(), "Hũ pet 350g", "GRANOLA-350G", "Hũ pet 350g", BigDecimal.valueOf(125000), 110);
        taoBienThe(sp73.getId(), "Túi zip 500g", "GRANOLA-500G", "Túi zip 500g", BigDecimal.valueOf(165000), 85);

        // SP 74: Mix 6 Loại Hạt Dinh Dưỡng Cao Cấp (Trail Mix)
        SanPhamEntity sp74 = taoSanPham(dmHat.getId(), "Hỗn Hợp 6 Loại Hạt Dinh Dưỡng Tuyển Chọn", "hon-hop-6-loai-hat-dinh-duong",
                "Kết hợp nhân macca, óc chó vàng, hạnh nhân, hạt điều, hạt bí xanh và nam việt quất sấy.",
                "Cân bằng dinh dưỡng hoàn hảo giữa vị béo bùi của hạt rang mộc và vị chua ngọt thanh của quả mọng, tiện lợi bổ sung năng lượng mỗi ngày.",
                "https://images.unsplash.com/photo-1527515862127-a4fc05baf7a5?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp74.getId(), "Hũ pet 300g", "MIX-HAT-300G", "Hũ pet 300g", BigDecimal.valueOf(135000), 95);
        taoBienThe(sp74.getId(), "Hũ pet 500g", "MIX-HAT-500G", "Hũ pet 500g", BigDecimal.valueOf(210000), 70);

        // SP 75: Hạt Hướng Dương Vị Dừa Rang Củi
                SanPhamEntity sp75 = taoSanPham(dmHat.getId(), "Hạt Hướng Dương Rang Vị Dừa Thơm Béo", "hat-huong-duong-rang-vi-dua",
                "Hạt hướng dương mẩy nhân, không lép, rang tẩm nước cốt dừa tự nhiên thơm ngát không khé cổ.",
                "Tuyển chọn hạt to đều, rang chín giòn rụm với hương dừa dịu nhẹ, món ăn vặt nhâm nhi trò chuyện cùng gia đình và bạn bè.",
                "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?auto=format&fit=crop&w=600&q=80");
        taoBienThe(sp75.getId(), "Túi zip 250g", "HUONGDUONG-250G", "Túi zip 250g", BigDecimal.valueOf(45000), 150);
        taoBienThe(sp75.getId(), "Túi zip 500g", "HUONGDUONG-500G", "Túi zip 500g", BigDecimal.valueOf(85000), 100);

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
