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
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Dang khoi tao du lieu demo san sang cho profile 'local'...");

        // 1. Quyền & Vai trò RBAC
        QuyenEntity qXemDon = taoQuyen("DON_HANG_XEM", "Xem danh sách đơn");
        QuyenEntity qXacNhan = taoQuyen("DON_HANG_XAC_NHAN", "Xác nhận đơn và trừ tồn kho");
        QuyenEntity qBanGiao = taoQuyen("DON_HANG_CAP_NHAT_TRANG_THAI", "Cập nhật trạng thái đơn");
        QuyenEntity qGiaoThanhCong = taoQuyen("DON_HANG_XAC_NHAN_GIAO", "Xác nhận giao hàng thành công");
        QuyenEntity qHuyDon = taoQuyen("DON_HANG_HUY", "Hủy đơn hàng và hoàn tồn kho");
        QuyenEntity qGiaoThatBai = taoQuyen("DON_HANG_XU_LY_GIAO_THAT_BAI", "Xử lý giao thất bại");
        QuyenEntity qNhapHoan = taoQuyen("DON_HANG_XU_LY_HOAN", "Tiếp nhận hàng hoàn kho");
        QuyenEntity qSpXem = taoQuyen("SAN_PHAM_XEM", "Xem sản phẩm nội bộ");
        QuyenEntity qTonKhoXem = taoQuyen("TON_KHO_XEM", "Xem tồn kho");

        VaiTroEntity vtAdmin = taoVaiTro("ADMIN", "Quản trị viên toàn hệ thống");
        VaiTroEntity vtBanHang = taoVaiTro("NHAN_VIEN_BAN_HANG", "Nhân viên xử lý bán hàng");
        VaiTroEntity vtKho = taoVaiTro("NHAN_VIEN_KHO", "Nhân viên thủ kho");

        vtBanHang.setQuyens(new HashSet<>(List.of(qXemDon, qXacNhan, qBanGiao, qGiaoThanhCong, qHuyDon, qGiaoThatBai)));
        vaiTroRepository.save(vtBanHang);

        vtKho.setQuyens(new HashSet<>(List.of(qXemDon, qNhapHoan, qTonKhoXem)));
        vaiTroRepository.save(vtKho);

        // 2. Tài khoản nhân sự
        taoTaiKhoan("admin", "Admin@123456", "Vũ Quốc Cường (Admin)", "admin@nutridalat.vn", Set.of(vtAdmin));
        taoTaiKhoan("nv_banhang", "BanHang@123456", "Vũ Minh Hiếu (NV Bán hàng)", "banhang@nutridalat.vn", Set.of(vtBanHang));
        taoTaiKhoan("nv_kho", "KhoHang@123456", "Vũ Minh Hoàng (NV Kho)", "kho@nutridalat.vn", Set.of(vtKho));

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
        taoVoucher("FREESHIP", "Miễn Phí Giao Hàng 30K", "Giảm 30.000₫ phí ship cho đơn từ 150.000₫",
                null, BigDecimal.valueOf(30000), BigDecimal.valueOf(150000), null);
        taoVoucher("CHAOXUAN", "Khai Xuân Như Ý - Giảm 50K", "Giảm 50.000₫ trực tiếp cho đơn từ 500.000₫",
                null, BigDecimal.valueOf(50000), BigDecimal.valueOf(500000), null);

        // 8. Thêm các đơn hàng mẫu đa dạng ngày tháng để hiển thị biểu đồ thống kê
        DonHangEntity d1 = taoDonHangMau(pxDalatP10, ttLamDong, sp1, bpKm.getId(), "NDL-DEMO-001", "GIAO_THANH_CONG", "Nguyễn Văn Tuấn", "0912345678",
                "12 Lê Đại Hành, Đà Lạt", "Giao sáng", BigDecimal.valueOf(380000), BigDecimal.valueOf(15000), BigDecimal.valueOf(395000));
        d1.setCreatedAt(OffsetDateTime.now().minusDays(5));
        d1.setPhuongThucThanhToan("VNPAY");
        d1.setTrangThaiThanhToan("DA_THANH_TOAN");
        donHangRepository.save(d1);

        DonHangEntity d2 = taoDonHangMau(pxDalatP10, ttLamDong, sp2, bpKm.getId(), "NDL-DEMO-002", "GIAO_THANH_CONG", "Trần Thị Mai", "0987654321",
                "88 Phan Đình Phùng, Đà Lạt", "", BigDecimal.valueOf(520000), BigDecimal.valueOf(15000), BigDecimal.valueOf(535000));
        d2.setCreatedAt(OffsetDateTime.now().minusDays(3));
        d2.setPhuongThucThanhToan("COD");
        d2.setTrangThaiThanhToan("DA_THANH_TOAN");
        donHangRepository.save(d2);

        DonHangEntity d3 = taoDonHangMau(pxHcmQ1, ttHcm, sp4, bpKm.getId(), "NDL-DEMO-003", "DANG_GIAO", "Phạm Quốc Bảo", "0933221100",
                "102 Pasteur, Quận 1", "Hàng dễ vỡ", BigDecimal.valueOf(450000), BigDecimal.valueOf(30000), BigDecimal.valueOf(480000));
        d3.setCreatedAt(OffsetDateTime.now().minusDays(1));
        d3.setPhuongThucThanhToan("VNPAY");
        d3.setTrangThaiThanhToan("DA_THANH_TOAN");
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
        return quyenRepository.findByMa(ma).orElseGet(() -> {
            QuyenEntity q = new QuyenEntity();
            q.setMa(ma);
            q.setTen(ten);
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
        if (taiKhoanRepository.findByTenDangNhap(user).isEmpty()) {
            TaiKhoanNoiBoEntity tk = new TaiKhoanNoiBoEntity();
            tk.setTenDangNhap(user);
            tk.setMatKhauHash(passwordEncoder.encode(pass));
            tk.setHoTen(hoTen);
            tk.setEmail(email);
            tk.setDangHoatDong(true);
            tk.setVaiTros(new HashSet<>(vaiTros));
            taiKhoanRepository.save(tk);
        }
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
}
