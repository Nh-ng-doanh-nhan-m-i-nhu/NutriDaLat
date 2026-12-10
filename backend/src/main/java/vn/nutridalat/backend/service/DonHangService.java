package vn.nutridalat.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.common.QuoteTokenHetHanException;
import vn.nutridalat.backend.common.XungDotGiaCuocException;
import vn.nutridalat.backend.common.XungDotIdempotencyException;
import vn.nutridalat.backend.dto.donhang.*;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;
import vn.nutridalat.backend.service.vanchuyen.CongVanChuyen;
import vn.nutridalat.backend.service.vanchuyen.QuyDoiKienHangService;
import vn.nutridalat.backend.service.vanchuyen.ThongSoKienHang;
import vn.nutridalat.backend.service.vanchuyen.TrangThaiVanDonHelper;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DonHangService {

    private final DonHangRepository donHangRepository;
    private final ChiTietDonHangRepository chiTietDonHangRepository;
    private final BienTheSanPhamRepository bienTheRepository;
    private final PhuongXaRepository phuongXaRepository;
    private final LichSuDonHangRepository lichSuDonHangRepository;
    private final LanGiaoHangRepository lanGiaoHangRepository;
    private final PhieuHoanHangRepository phieuHoanHangRepository;
    private final ChiTietHangHoanRepository chiTietHangHoanRepository;
    private final BienDongTonKhoRepository bienDongTonKhoRepository;
    private final QuyenTruyCapDonHangRepository quyenTruyCapRepository;
    private final NhanXetSanPhamRepository nhanXetRepository;
    private final AnhNhanXetRepository anhNhanXetRepository;
    private final VanChuyenService vanChuyenService;
    private final KhuyenMaiService khuyenMaiService;
    private final QuyDoiKienHangService quyDoiKienHangService;
    private final CauHinhHangVanChuyenRepository hangVanChuyenRepository;
    private final NhatKyWebhookVanChuyenRepository webhookVanChuyenRepository;
    private final ObjectMapper objectMapper;
    private final VietQrService vietQrService;
    private final List<CongThanhToan> cacCongThanhToan;
    private final TaiKhoanKhachHangRepository taiKhoanKhachHangRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public DonHangService(
            DonHangRepository donHangRepository,
            ChiTietDonHangRepository chiTietDonHangRepository,
            BienTheSanPhamRepository bienTheRepository,
            PhuongXaRepository phuongXaRepository,
            LichSuDonHangRepository lichSuDonHangRepository,
            LanGiaoHangRepository lanGiaoHangRepository,
            PhieuHoanHangRepository phieuHoanHangRepository,
            ChiTietHangHoanRepository chiTietHangHoanRepository,
            BienDongTonKhoRepository bienDongTonKhoRepository,
            QuyenTruyCapDonHangRepository quyenTruyCapRepository,
            NhanXetSanPhamRepository nhanXetRepository,
            AnhNhanXetRepository anhNhanXetRepository,
            VanChuyenService vanChuyenService,
            KhuyenMaiService khuyenMaiService,
            QuyDoiKienHangService quyDoiKienHangService,
            CauHinhHangVanChuyenRepository hangVanChuyenRepository,
            NhatKyWebhookVanChuyenRepository webhookVanChuyenRepository,
            ObjectMapper objectMapper,
            VietQrService vietQrService,
            List<CongThanhToan> cacCongThanhToan,
            TaiKhoanKhachHangRepository taiKhoanKhachHangRepository
    ) {
        this.donHangRepository = donHangRepository;
        this.chiTietDonHangRepository = chiTietDonHangRepository;
        this.bienTheRepository = bienTheRepository;
        this.phuongXaRepository = phuongXaRepository;
        this.lichSuDonHangRepository = lichSuDonHangRepository;
        this.lanGiaoHangRepository = lanGiaoHangRepository;
        this.phieuHoanHangRepository = phieuHoanHangRepository;
        this.chiTietHangHoanRepository = chiTietHangHoanRepository;
        this.bienDongTonKhoRepository = bienDongTonKhoRepository;
        this.quyenTruyCapRepository = quyenTruyCapRepository;
        this.nhanXetRepository = nhanXetRepository;
        this.anhNhanXetRepository = anhNhanXetRepository;
        this.vanChuyenService = vanChuyenService;
        this.khuyenMaiService = khuyenMaiService;
        this.quyDoiKienHangService = quyDoiKienHangService;
        this.hangVanChuyenRepository = hangVanChuyenRepository;
        this.webhookVanChuyenRepository = webhookVanChuyenRepository;
        this.objectMapper = objectMapper;
        this.vietQrService = vietQrService;
        this.cacCongThanhToan = List.copyOf(cacCongThanhToan);
        this.taiKhoanKhachHangRepository = taiKhoanKhachHangRepository;
    }

    @Transactional(readOnly = true)
    public Optional<KetQuaDatHangResponse> layDonDaDat(TaoDonHangRequest request) {
        return layDonDaDat(request, null);
    }

    @Transactional(readOnly = true)
    public Optional<KetQuaDatHangResponse> layDonDaDat(TaoDonHangRequest request, Long taiKhoanKhachHangId) {
        return timDonDaDat(request.khoaIdempotency(), tinhHashYeuCau(request, taiKhoanKhachHangId));
    }

    private String tinhHashYeuCau(TaoDonHangRequest request) {
        return tinhSha256Hex(objectMapper.valueToTree(request).toString());
    }

    private String tinhHashYeuCau(TaoDonHangRequest request, Long taiKhoanKhachHangId) {
        String requestHash = tinhHashYeuCau(request);
        return taiKhoanKhachHangId == null ? requestHash
                : tinhSha256Hex(requestHash + ":tai-khoan-khach:" + taiKhoanKhachHangId);
    }

    private Optional<KetQuaDatHangResponse> timDonDaDat(String khoaIdempotency, String hashYeuCau) {
        return donHangRepository.findByKhoaIdempotency(khoaIdempotency).map(donHang -> {
            if (!donHang.getHashYeuCau().equals(hashYeuCau)) {
                throw new XungDotIdempotencyException();
            }
            return new KetQuaDatHangResponse(
                    donHang.getMaDonHang(), donHang.getTienHang(), donHang.getPhiVanChuyen(), donHang.getTongCod(),
                    "", null, donHang.getSoNgayGiaoMin(), donHang.getSoNgayGiaoMax());
        });
    }

    /**
     * FR-013, FR-014, FR-015: Đặt hàng với phương thức khả dụng và tài khoản khách tùy chọn.
     */
    @Transactional
    public KetQuaDatHangResponse taoDonHangCod(TaoDonHangRequest request, String clientIp) {
        return taoDonHangCod(request, clientIp, null);
    }

    @Transactional
    public KetQuaDatHangResponse taoDonHangCod(TaoDonHangRequest request, String clientIp, Long taiKhoanKhachHangId) {
        String phuongThuc = request.phuongThucThanhToan() == null || request.phuongThucThanhToan().isBlank()
                ? "COD" : request.phuongThucThanhToan().trim().toUpperCase(Locale.ROOT);
        String hashYeuCau = tinhHashYeuCau(request, taiKhoanKhachHangId);
        Optional<KetQuaDatHangResponse> ketQuaDaDat = timDonDaDat(request.khoaIdempotency(), hashYeuCau);
        if (ketQuaDaDat.isPresent()) {
            return ketQuaDaDat.get();
        }

        boolean thanhToanQuaCong = cacCongThanhToan.stream()
                .anyMatch(c -> c.ma().equals(phuongThuc) && c.khaDung());
        if (!"COD".equals(phuongThuc) && !("VIETQR".equals(phuongThuc) && vietQrService.khaDung())
                && !thanhToanQuaCong) {
            throw new IllegalArgumentException("Phương thức thanh toán hiện không khả dụng.");
        }

        // 2. Xác thực địa giới hành chính xã - tỉnh (INT-01)
        PhuongXaEntity px = phuongXaRepository.findByIdAndTinhThanhId(request.phuongXaId(), request.tinhThanhId())
                .orElseThrow(() -> new IllegalArgumentException("Địa giới hành chính (phường/xã, tỉnh/thành) không hợp lệ"));

        // 3. Thẩm định Quote Token và tính toán lại toàn bộ cước phí (DB-D14, AUTH-014)
        VanChuyenService.PayloadBaoGia quote = vanChuyenService.giaiMaVaKiemTraQuoteToken(request.quoteToken());
        if (!quote.tinhThanhId().equals(request.tinhThanhId()) || !quote.phuongXaId().equals(request.phuongXaId())) {
            throw new IllegalArgumentException("Địa chỉ giao hàng không khớp với báo giá Quote Token!");
        }

        // 4. Kiểm tra tồn kho và tính lại tiền hàng từ CSDL (tuyệt đối không tin tưởng client)
        BigDecimal tienHang = BigDecimal.ZERO;
        List<DongHangTaoMoi> danhSachDongMoi = new ArrayList<>();

        for (TaoDonHangRequest.DongHangDatDto item : request.danhSachDongHang()) {
            BienTheSanPhamEntity bt = bienTheRepository.findById(item.bienTheId())
                    .orElseThrow(() -> new IllegalArgumentException("Biến thể ID " + item.bienTheId() + " không tồn tại"));

            if (!Boolean.TRUE.equals(bt.getDangKinhDoanh()) || bt.getDeletedAt() != null) {
                throw new IllegalStateException("Sản phẩm [" + bt.getTenBienThe() + "] hiện đã ngừng kinh doanh");
            }

            // Quy tắc BR-011: Khách chỉ được đặt hàng khi biến thể có tồn kho > 10
            if (bt.getSoLuongTon() == null || bt.getSoLuongTon() <= 10) {
                throw new IllegalStateException("Sản phẩm [" + bt.getTenBienThe() + "] hiện đang tạm hết hàng (tồn <= 10)");
            }

            BigDecimal donGia = bt.getGiaBan();
            BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(item.soLuong()));
            tienHang = tienHang.add(thanhTien);

            SanPhamEntity sp = bt.getSanPham();
            String tenSp = sp != null ? sp.getTen() : "Đặc sản Đà Lạt";

            danhSachDongMoi.add(new DongHangTaoMoi(
                    bt.getId(), tenSp, bt.getTenBienThe(), bt.getSku(), bt.getQuyCach(),
                    item.soLuong(), donGia, thanhTien
            ));
        }

        // 5. Tính toán mã khuyến mãi (nếu có) và cước vận chuyển theo hãng đã chọn
        ThongSoKienHang kienHang = quyDoiKienHangService.quyDoiTuYeuCauDatHang(request.danhSachDongHang());
        String pttt = phuongThuc;
        if ("API_HANG".equals(quote.nguonKhoangCach())
                && (!pttt.equals(quote.phuongThucThanhToan())
                || !Objects.equals(quote.khoiLuongGram(), kienHang.tongKhoiLuongGram()))) {
            throw new QuoteTokenHetHanException("Thông tin kiện hàng hoặc thanh toán đã thay đổi. Vui lòng lấy báo giá mới.");
        }
        VanChuyenService.KetQuaTinhPhi cuocHienTai = vanChuyenService.tinhPhiChoHang(
                request.tinhThanhId(),
                request.phuongXaId(),
                request.diaChiChiTiet(),
                quote.maHangVanChuyen(),
                quote.maDichVuVanChuyen(),
                pttt,
                kienHang
        );
        BigDecimal phiVanChuyen = cuocHienTai.phiVanChuyen();
        BigDecimal tienGiamGia = BigDecimal.ZERO;
        String maKhuyenMaiApDung = null;

        if (request.maKhuyenMai() != null && !request.maKhuyenMai().isBlank()) {
            var kmResult = khuyenMaiService.kiemTraVaTinhGiamGia(request.maKhuyenMai(), tienHang);
            if (kmResult.hopLe()) {
                tienGiamGia = kmResult.tienGiamThucTe();
                maKhuyenMaiApDung = kmResult.maKhuyenMai();
            }
        }

        BigDecimal tongCodThucTe = tienHang.subtract(tienGiamGia).add(phiVanChuyen);

        if (tongCodThucTe.compareTo(request.tongCodXacNhan()) > 0) {
            // Tổng COD thực tế tăng so với mức khách đã xác nhận trên UI -> Từ chối HTTP 409 Conflict
            throw new XungDotGiaCuocException(
                    "Tổng tiền thực tế (" + tongCodThucTe + "đ) đã thay đổi tăng so với mức xác nhận ("
                            + request.tongCodXacNhan() + "đ). Vui lòng xác nhận lại đơn hàng.",
                    request.tongCodXacNhan(),
                    tongCodThucTe
            );
        }

        // 6. Tạo đơn hàng mới
        String maDonHang = sinhMaDonHang();
        DonHangEntity donHang = new DonHangEntity();
        if (taiKhoanKhachHangId != null) {
            TaiKhoanKhachHangEntity owner = taiKhoanKhachHangRepository.findById(taiKhoanKhachHangId)
                    .orElseThrow(() -> new IllegalStateException("Tài khoản khách không còn hoạt động"));
            donHang.setTaiKhoanKhachHang(owner);
        }
        donHang.setMaDonHang(maDonHang);
        donHang.setKhoaIdempotency(request.khoaIdempotency());
        donHang.setHashYeuCau(hashYeuCau);
        donHang.setTrangThai("CHO_XAC_NHAN");
        donHang.setPhuongThucThanhToan(phuongThuc);
        if ("VIETQR".equals(phuongThuc)) {
            vietQrService.ganTaiKhoanNhan(donHang, tongCodThucTe);
        }
        if (thanhToanQuaCong) {
            if (tongCodThucTe.signum() <= 0) {
                throw new IllegalArgumentException("Đơn thanh toán online phải có tổng tiền lớn hơn 0.");
            }
            String ngay = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")).format(DateTimeFormatter.ofPattern("yyMMdd"));
            donHang.setThanhToanMaPhien(ngay + "_" + UUID.randomUUID().toString().replace("-", ""));
            donHang.setThanhToanTrangThai("CHO_THANH_TOAN");
        }
        donHang.setHoTenNguoiNhan(request.hoTenNguoiNhan().trim());
        donHang.setSoDienThoai(request.soDienThoai().trim());
        donHang.setTinhThanhId(request.tinhThanhId());
        donHang.setPhuongXaId(request.phuongXaId());
        donHang.setMaTinhSnapshot(px.getTinhThanh().getMa());
        donHang.setTenTinhSnapshot(px.getTinhThanh().getTen());
        donHang.setMaPhuongXaSnapshot(px.getMa());
        donHang.setTenPhuongXaSnapshot(px.getTen());
        donHang.setDiaChiChiTiet(request.diaChiChiTiet().trim());
        donHang.setGhiChuGiaoHang(request.ghiChuGiaoHang());
        donHang.setBangPhiVanChuyenId(cuocHienTai.bangPhiVanChuyenId());
        donHang.setLoaiQuyTacPhi(cuocHienTai.loaiQuyTacPhi());
        donHang.setKhoangCachKm(cuocHienTai.khoangCachKm());
        donHang.setNguonKhoangCach(cuocHienTai.nguonKhoangCach());
        donHang.setPhuongThucTinhPhi(cuocHienTai.phuongThucTinhPhi());
        donHang.setKhuVucVanChuyenSnapshot(px.getKhuVucVanChuyen() != null ? px.getKhuVucVanChuyen().getMaVung() : "MAC_DINH");
        donHang.setMaHangVanChuyen(cuocHienTai.maHangVanChuyen() != null ? cuocHienTai.maHangVanChuyen() : "NOI_BO");
        donHang.setTenHangVanChuyen(cuocHienTai.tenHangVanChuyen());
        donHang.setMaDichVuVanChuyen(cuocHienTai.maDichVuVanChuyen());
        donHang.setTenDichVuVanChuyen(cuocHienTai.tenDichVuVanChuyen());
        donHang.setKhoiLuongGram(cuocHienTai.khoiLuongGram());
        donHang.setThoiGianGiaoDuKien(cuocHienTai.thoiGianGiaoDuKien());
        donHang.setTrangThaiVanDonDoiTac("CHUA_TAO");
        donHang.setTienHang(tienHang);
        donHang.setMaKhuyenMai(maKhuyenMaiApDung);
        donHang.setTienGiamGia(tienGiamGia);
        donHang.setPhiVanChuyen(phiVanChuyen);
        donHang.setTongCod(tongCodThucTe);
        donHang.setSoNgayGiaoMin(cuocHienTai.soNgayMin());
        donHang.setSoNgayGiaoMax(cuocHienTai.soNgayMax());

        DonHangEntity savedDonHang = donHangRepository.save(donHang);

        // 7. Tạo các dòng chi tiết đơn hàng
        for (DongHangTaoMoi d : danhSachDongMoi) {
            ChiTietDonHangEntity ctdh = new ChiTietDonHangEntity();
            ctdh.setDonHangId(savedDonHang.getId());
            ctdh.setBienTheSanPhamId(d.bienTheId());
            ctdh.setTenSanPhamSnapshot(d.tenSanPham());
            ctdh.setTenBienTheSnapshot(d.tenBienThe());
            ctdh.setSkuSnapshot(d.sku());
            ctdh.setQuyCachSnapshot(d.quyCach());
            ctdh.setSoLuong(d.soLuong());
            ctdh.setDonGia(d.donGia());
            ctdh.setThanhTien(d.thanhTien());
            chiTietDonHangRepository.save(ctdh);
        }

        // 8. Ghi lịch sử chuyển trạng thái khởi tạo
        LichSuDonHangEntity lsdh = new LichSuDonHangEntity();
        lsdh.setDonHangId(savedDonHang.getId());
        lsdh.setTrangThaiCu(null);
        lsdh.setTrangThaiMoi("CHO_XAC_NHAN");
        lsdh.setHanhDong("TAO_DON_HANG");
        lsdh.setNguonThaoTac("KHACH_HANG");
        if (clientIp != null && !clientIp.isBlank()) {
            lsdh.setMetadata(objectMapper.valueToTree(Map.of("clientIpHash", tinhSha256Hex(clientIp))).toString());
        }
        lichSuDonHangRepository.save(lsdh);

        // 9. Cấp token truy cập xem Bill (D-02, SEC-013)
        String rawBillToken = sinhTokenNgauNhien32Bytes();
        String billTokenHash = tinhSha256Hex(rawBillToken);

        QuyenTruyCapDonHangEntity grantBill = new QuyenTruyCapDonHangEntity();
        grantBill.setDonHangId(savedDonHang.getId());
        grantBill.setChiTietDonHangId(null);
        grantBill.setMucDich("XEM_DON");
        grantBill.setTokenHash(billTokenHash);
        quyenTruyCapRepository.save(grantBill);

        String duongDanBill = "/tra-cuu-don-hang?token=" + rawBillToken;

        return new KetQuaDatHangResponse(
                savedDonHang.getMaDonHang(),
                savedDonHang.getTienHang(),
                savedDonHang.getPhiVanChuyen(),
                savedDonHang.getTongCod(),
                rawBillToken,
                duongDanBill,
                savedDonHang.getSoNgayGiaoMin(),
                savedDonHang.getSoNgayGiaoMax()
        );
    }

    /**
     * FR-046: Nhân viên gọi điện xác nhận đơn và thực hiện trừ tồn kho an toàn (DB-T01, DB-T02)
     */
    @Transactional
    public void xacNhanDonHang(Long donHangId, Long actorId) {
        // Khóa bi quan đơn hàng
        DonHangEntity donHang = donHangRepository.findByIdWithLock(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));
        xacNhanVaTruTonKho(donHang, actorId, "NHAN_VIEN", "Nhân viên gọi điện xác nhận và trừ tồn kho");
    }

    private void xacNhanVaTruTonKho(DonHangEntity donHang, Long actorId, String nguon, String lyDo) {
        Long donHangId = donHang.getId();
        if (!"CHO_XAC_NHAN".equals(donHang.getTrangThai())) {
            throw new IllegalStateException("Đơn hàng không ở trạng thái Chờ xác nhận (hiện tại: " + donHang.getTrangThai() + ")");
        }

        if (!"COD".equals(donHang.getPhuongThucThanhToan())
                && !"DA_THANH_TOAN".equals(donHang.getTrangThaiThanhToan())) {
            throw new IllegalStateException("Chỉ xác nhận đơn trả trước sau khi đã thanh toán.");
        }

        List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHangId(donHangId);
        List<Long> bienTheIds = chiTiets.stream().map(ChiTietDonHangEntity::getBienTheSanPhamId).distinct().toList();

        // Khóa bi quan danh sách biến thể theo thứ tự ID tăng dần để chống deadlock (DB-T02, DB-T03)
        List<BienTheSanPhamEntity> bienThes = bienTheRepository.findAllByIdInOrderByIdAscWithLock(bienTheIds);
        Map<Long, BienTheSanPhamEntity> mapBienThe = new HashMap<>();
        bienThes.forEach(b -> mapBienThe.put(b.getId(), b));

        // Kiểm tra điều kiện trừ tồn: tồn > 10 VÀ tồn >= số lượng đặt (BR-003, TC-AUTH-010)
        for (ChiTietDonHangEntity ct : chiTiets) {
            BienTheSanPhamEntity bt = mapBienThe.get(ct.getBienTheSanPhamId());
            if (bt == null || bt.getSoLuongTon() <= 10 || bt.getSoLuongTon() < ct.getSoLuong()) {
                throw new IllegalStateException("Biến thể [" + ct.getTenBienTheSnapshot() +
                        "] không đủ tồn kho để xác nhận đơn (tồn hiện tại: " + (bt != null ? bt.getSoLuongTon() : 0) +
                        ", đặt: " + ct.getSoLuong() + "). Yêu cầu tồn > 10 và >= số lượng đặt.");
            }
        }

        // Trừ tồn và ghi sổ cái kho
        for (ChiTietDonHangEntity ct : chiTiets) {
            BienTheSanPhamEntity bt = mapBienThe.get(ct.getBienTheSanPhamId());
            int tonTruoc = bt.getSoLuongTon();
            int tonSau = tonTruoc - ct.getSoLuong();

            bt.setSoLuongTon(tonSau);
            bt.setUpdatedAt(OffsetDateTime.now());
            bienTheRepository.save(bt);

            BienDongTonKhoEntity bd = new BienDongTonKhoEntity();
            bd.setBienTheSanPhamId(bt.getId());
            bd.setChiTietDonHangId(ct.getId());
            bd.setLoaiBienDong("XUAT_BAN_DON");
            bd.setSoLuongThayDoi(-ct.getSoLuong());
            bd.setTonTruoc(tonTruoc);
            bd.setTonSau(tonSau);
            bd.setKhoaIdempotency(UUID.randomUUID().toString());
            bd.setActorTaiKhoanId(actorId);
            bienDongTonKhoRepository.save(bd);
        }

        donHang.setTrangThai("DANG_CHUAN_BI");
        donHang.setConfirmedAt(OffsetDateTime.now());
        donHang.setUpdatedAt(OffsetDateTime.now());
        donHangRepository.save(donHang);

        ghiLichSu(donHangId, "CHO_XAC_NHAN", "DANG_CHUAN_BI", "XAC_NHAN_DON", lyDo, actorId, nguon);
    }

    /**
     * FR-033: Bàn giao đơn cho vận chuyển (mặc định dùng hãng đã chọn trên đơn)
     */
    @Transactional
    public void chuyenSangDangGiao(Long donHangId, Long actorId) {
        chuyenSangDangGiao(donHangId, null, null, actorId);
    }

    /**
     * FR-033 / Issue #43: Bàn giao đơn cho vận chuyển, có thể chỉ định hãng/dịch vụ lúc bàn giao
     */
    @Transactional
    public void chuyenSangDangGiao(Long donHangId, String maHangOverride, String maDichVuOverride, Long actorId) {
        DonHangEntity donHang = donHangRepository.findByIdWithLock(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        if (!"DANG_CHUAN_BI".equals(donHang.getTrangThai())) {
            throw new IllegalStateException("Đơn hàng phải ở trạng thái Đang chuẩn bị để bàn giao shipper");
        }

        String maHang = (maHangOverride != null && !maHangOverride.isBlank())
                ? maHangOverride.trim().toUpperCase()
                : (donHang.getMaHangVanChuyen() != null ? donHang.getMaHangVanChuyen() : "NOI_BO");
        String maDichVu = (maDichVuOverride != null && !maDichVuOverride.isBlank())
                ? maDichVuOverride.trim()
                : donHang.getMaDichVuVanChuyen();

        CauHinhHangVanChuyenEntity cauHinh = vanChuyenService.layHoacKhoiTaoCauHinhHang(maHang);
        if (Boolean.FALSE.equals(cauHinh.getDangBat())) {
            throw new IllegalStateException("Hãng vận chuyển " + maHang + " đang bị tắt");
        }

        PhuongXaEntity px = donHang.getPhuongXaId() != null
                ? phuongXaRepository.findById(donHang.getPhuongXaId()).orElse(null)
                : null;

        List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHangId(donHangId);
        ThongSoKienHang kienHang = quyDoiKienHangService.quyDoiTuChiTietDon(chiTiets, donHang.getTienHang());
        if (maDichVu == null || maDichVu.isBlank()) {
            maDichVu = cauHinh.getMaDichVuMacDinh();
        }
        donHang.setMaHangVanChuyen(maHang);
        donHang.setTenHangVanChuyen(cauHinh.getTenHang());
        donHang.setMaDichVuVanChuyen(maDichVu);
        donHang.setKhoiLuongGram(kienHang.tongKhoiLuongGram());

        CongVanChuyen cong = vanChuyenService.timCongVanChuyen(maHang)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy adapter cho hãng: " + maHang));
        CongVanChuyen.KetQuaTaoVanDon kqTao = cong.taoVanDon(donHang, px, kienHang, cauHinh);

        OffsetDateTime now = OffsetDateTime.now();
        donHang.setMaVanDonDoiTac(kqTao.maVanDonDoiTac());
        donHang.setTrangThaiVanDonDoiTac(kqTao.trangThaiDoiTac());
        donHang.setDuongDanInNhan(kqTao.duongDanInNhan());
        if (kqTao.phiThucTe() != null) {
            donHang.setPhiVanChuyenDoiTac(kqTao.phiThucTe());
        }
        donHang.setTrangThai("DANG_GIAO");
        donHang.setHandedToCarrierAt(now);
        donHang.setUpdatedAt(now);
        donHangRepository.save(donHang);

        LanGiaoHangEntity lanGiao = new LanGiaoHangEntity();
        lanGiao.setDonHangId(donHang.getId());
        lanGiao.setLanThu((short) 1);
        lanGiao.setKetQua("DANG_XU_LY");
        lanGiao.setMaHangVanChuyen(maHang);
        lanGiao.setMaVanDonDoiTac(kqTao.maVanDonDoiTac());
        lanGiao.setTrangThaiDoiTac(kqTao.trangThaiDoiTac());
        lanGiao.setDuongDanInNhan(kqTao.duongDanInNhan());
        lanGiao.setThoiDiemBanGiao(now);
        lanGiao.setActorTaiKhoanId(actorId);
        lanGiaoHangRepository.save(lanGiao);

        ghiLichSu(donHang.getId(), "DANG_CHUAN_BI", "DANG_GIAO", "BAN_GIAO_VAN_CHUYEN",
                "Bàn giao vận chuyển (" + maHang + " - " + kqTao.maVanDonDoiTac() + ")", actorId, "NHAN_VIEN");
    }

    /**
     * Issue #43: Đổi hãng/dịch vụ vận chuyển trên đơn trước khi bàn giao shipper
     */
    @Transactional
    public void doiHangVanChuyen(Long donHangId, String maHangMoi, String maDichVuMoi, boolean tinhLaiPhi, Long actorId) {
        DonHangEntity donHang = donHangRepository.findByIdWithLock(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        if (!"CHO_XAC_NHAN".equals(donHang.getTrangThai()) && !"DANG_CHUAN_BI".equals(donHang.getTrangThai())) {
            throw new IllegalStateException("Chỉ có thể đổi hãng vận chuyển khi đơn ở trạng thái Chờ xác nhận hoặc Đang chuẩn bị");
        }
        if (donHang.getMaVanDonDoiTac() != null && !donHang.getMaVanDonDoiTac().isBlank()) {
            throw new IllegalStateException("Đơn hàng đã có vận đơn đối tác, không thể đổi hãng");
        }

        String maHangChuan = maHangMoi.trim().toUpperCase();
        CauHinhHangVanChuyenEntity cauHinh = vanChuyenService.layHoacKhoiTaoCauHinhHang(maHangChuan);
        var cong = vanChuyenService.timCongVanChuyen(maHangChuan)
                .orElseThrow(() -> new IllegalStateException("Hãng vận chuyển chưa được hỗ trợ."));
        if (!Boolean.TRUE.equals(cauHinh.getDangBat()) || !cong.daCauHinhKhoaEnv()
                || ("COD".equals(donHang.getPhuongThucThanhToan()) && !Boolean.TRUE.equals(cauHinh.getHoTroCod()))) {
            throw new IllegalStateException("Hãng vận chuyển hiện không khả dụng cho đơn hàng.");
        }

        String maHangCu = donHang.getMaHangVanChuyen();
        donHang.setMaHangVanChuyen(maHangChuan);
        donHang.setTenHangVanChuyen(cauHinh.getTenHang());
        donHang.setMaDichVuVanChuyen(maDichVuMoi != null && !maDichVuMoi.isBlank() ? maDichVuMoi.trim() : cauHinh.getMaDichVuMacDinh());

        if (tinhLaiPhi && donHang.getPhuongXaId() != null) {
            List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHangId(donHangId);
            ThongSoKienHang kienHang = quyDoiKienHangService.quyDoiTuChiTietDon(chiTiets, donHang.getTienHang());
            VanChuyenService.KetQuaTinhPhi luaChon = vanChuyenService.tinhPhiChoHang(
                    donHang.getTinhThanhId(),
                    donHang.getPhuongXaId(),
                    donHang.getDiaChiChiTiet(),
                    maHangChuan,
                    donHang.getMaDichVuVanChuyen(),
                    donHang.getPhuongThucThanhToan(),
                    kienHang);
            donHang.setMaDichVuVanChuyen(luaChon.maDichVuVanChuyen());
            donHang.setTenDichVuVanChuyen(luaChon.tenDichVuVanChuyen());
            donHang.setPhiVanChuyenDoiTac(luaChon.phiVanChuyen());
            donHang.setSoNgayGiaoMin(luaChon.soNgayMin());
            donHang.setSoNgayGiaoMax(luaChon.soNgayMax());
            donHang.setThoiGianGiaoDuKien(luaChon.thoiGianGiaoDuKien());
            donHang.setKhoiLuongGram(kienHang.tongKhoiLuongGram());
        }

        donHang.setUpdatedAt(OffsetDateTime.now());
        donHangRepository.save(donHang);

        ghiLichSu(donHang.getId(), donHang.getTrangThai(), donHang.getTrangThai(), "DOI_HANG_VAN_CHUYEN",
                "Đổi hãng vận chuyển từ " + maHangCu + " sang " + maHangChuan, actorId, "NHAN_VIEN");
    }

    /**
     * Issue #43: Đồng bộ trạng thái vận đơn từ hãng vận chuyển
     */
    @Transactional
    public String dongBoTrangThaiVanDon(Long donHangId) {
        DonHangEntity donHang = donHangRepository.findByIdWithLock(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        if (donHang.getMaVanDonDoiTac() == null || donHang.getMaVanDonDoiTac().isBlank()) {
            throw new IllegalStateException("Đơn hàng chưa có mã vận đơn đối tác");
        }

        String maHang = donHang.getMaHangVanChuyen() != null ? donHang.getMaHangVanChuyen() : "NOI_BO";
        CauHinhHangVanChuyenEntity cauHinh = hangVanChuyenRepository.findByMaHang(maHang).orElse(null);
        CongVanChuyen cong = vanChuyenService.timCongVanChuyen(maHang)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy adapter cho hãng: " + maHang));
        CongVanChuyen.KetQuaTraCuuVanDon kq = cong.traCuuVanDon(donHang, cauHinh);
        String trangThaiMoi = kq.trangThaiDoiTac();

        if (!TrangThaiVanDonHelper.choPhepChuyen(
                maHang, donHang.getTrangThaiVanDonDoiTac(), donHang.getTrangThai(), trangThaiMoi)) {
            return donHang.getTrangThaiVanDonDoiTac();
        }

        donHang.setTrangThaiVanDonDoiTac(trangThaiMoi);
        donHang.setUpdatedAt(OffsetDateTime.now());
        donHangRepository.save(donHang);

        lanGiaoHangRepository.findTopByDonHangIdOrderByLanThuDesc(donHangId).ifPresent(lg -> {
            if (maHang.equalsIgnoreCase(lg.getMaHangVanChuyen())) {
                lg.setTrangThaiDoiTac(trangThaiMoi);
                lanGiaoHangRepository.save(lg);
            }
        });
        return trangThaiMoi;
    }

    public record KetQuaWebhook(
            boolean daXuLyMoi,
            boolean daCapNhatTrangThai,
            String ketQuaXuLy,
            String trangThaiHienTai,
            String maVanDonDoiTac
    ) {}

    /**
     * Issue #43: Xử lý webhook cập nhật trạng thái từ hãng vận chuyển (idempotent, đúng phạm vi hãng, không lùi trạng thái)
     */
    @Transactional
    public KetQuaWebhook xuLyWebhookVanChuyen(
            String maHang,
            String maSuKien,
            String maVanDonDoiTac,
            String trangThaiMoi,
            String payloadJson
    ) {
        String maHangChuan = maHang.trim().toUpperCase(Locale.ROOT);
        String maVanDonChuan = maVanDonDoiTac != null && !maVanDonDoiTac.isBlank() ? maVanDonDoiTac.trim() : null;
        String maSuKienChuan = (maSuKien != null && !maSuKien.isBlank())
                ? maSuKien.trim()
                : "HASH:" + tinhSha256Hex(maHangChuan + "|" + (payloadJson != null ? payloadJson : ""));

        Optional<NhatKyWebhookVanChuyenEntity> suKienCu =
                webhookVanChuyenRepository.findByMaHangVanChuyenAndMaSuKienNgoai(maHangChuan, maSuKienChuan);
        if (suKienCu.isPresent()) {
            return new KetQuaWebhook(false, false, "TRUNG_LAP", suKienCu.get().getTrangThaiDoiTac(), maVanDonChuan);
        }

        DonHangEntity donHang = maVanDonChuan != null
                ? donHangRepository.findByMaVanDonDoiTacWithLock(maVanDonChuan).orElse(null)
                : null;
        if (donHang != null) {
            String hangCuaDon = donHang.getMaHangVanChuyen() != null
                    ? donHang.getMaHangVanChuyen().trim().toUpperCase(Locale.ROOT)
                    : "NOI_BO";
            if (!maHangChuan.equals(hangCuaDon)) {
                throw new IllegalArgumentException(
                        "Mã vận đơn " + maVanDonChuan + " thuộc hãng " + hangCuaDon
                                + ", không khớp phạm vi webhook " + maHangChuan);
            }
        }

        String trangThaiChuanMoi = TrangThaiVanDonHelper.chuanHoa(maHangChuan, trangThaiMoi);

        NhatKyWebhookVanChuyenEntity log = new NhatKyWebhookVanChuyenEntity();
        log.setMaHangVanChuyen(maHangChuan);
        log.setMaSuKienNgoai(maSuKienChuan);
        log.setMaVanDonDoiTac(maVanDonChuan);
        log.setDonHangId(donHang != null ? donHang.getId() : null);
        log.setTrangThaiDoiTac(trangThaiMoi);
        log.setTrangThaiChuan(trangThaiChuanMoi);
        log.setNoiDungTho(payloadJson != null ? payloadJson : "{}");

        if (donHang == null) {
            log.setKetQuaXuLy("KHONG_TIM_THAY_DON");
            webhookVanChuyenRepository.saveAndFlush(log);
            return new KetQuaWebhook(true, false, "KHONG_TIM_THAY_DON", trangThaiMoi, maVanDonChuan);
        }

        boolean choPhepCapNhat = TrangThaiVanDonHelper.choPhepChuyen(
                maHangChuan, donHang.getTrangThaiVanDonDoiTac(), donHang.getTrangThai(), trangThaiMoi);
        log.setKetQuaXuLy(choPhepCapNhat ? "DA_CAP_NHAT" : "BO_QUA_LUI_TRANG_THAI");
        webhookVanChuyenRepository.saveAndFlush(log);

        if (!choPhepCapNhat) {
            return new KetQuaWebhook(
                    false, false, "BO_QUA_LUI_TRANG_THAI",
                    donHang.getTrangThaiVanDonDoiTac(), maVanDonChuan);
        }

        donHang.setTrangThaiVanDonDoiTac(trangThaiMoi);
        donHang.setUpdatedAt(OffsetDateTime.now());
        donHangRepository.save(donHang);

        lanGiaoHangRepository.findTopByDonHangIdOrderByLanThuDesc(donHang.getId()).ifPresent(lg -> {
            if (maHangChuan.equalsIgnoreCase(lg.getMaHangVanChuyen())) {
                lg.setTrangThaiDoiTac(trangThaiMoi);
                lanGiaoHangRepository.save(lg);
            }
        });
        return new KetQuaWebhook(true, true, "DA_CAP_NHAT", trangThaiMoi, maVanDonChuan);
    }

    /**
     * FR-034: Ghi nhận giao thành công, kích hoạt cấp Review Grant 24h (BR-008, D-03)
     */
    @Transactional
    public void ghiNhanGiaoThanhCong(Long donHangId, Long actorId) {
        DonHangEntity donHang = donHangRepository.findByIdWithLock(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        if (!"DANG_GIAO".equals(donHang.getTrangThai())) {
            throw new IllegalStateException("Đơn hàng phải ở trạng thái Đang giao");
        }

        OffsetDateTime now = OffsetDateTime.now();
        donHang.setTrangThai("GIAO_THANH_CONG");
        donHang.setDeliveredAt(now);
        donHang.setUpdatedAt(now);
        donHangRepository.save(donHang);

        lanGiaoHangRepository.findTopByDonHangIdOrderByLanThuDesc(donHangId).ifPresent(lg -> {
            lg.setKetQua("THANH_CONG");
            lg.setThoiDiemKetThuc(now);
            lanGiaoHangRepository.save(lg);
        });

        // Tự động cấp Review Grant cho từng dòng hàng trong đơn (thời hạn 24h, BR-008, D-03)
        List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHangId(donHangId);
        for (ChiTietDonHangEntity ct : chiTiets) {
            String rawReviewToken = sinhTokenNgauNhien32Bytes();
            QuyenTruyCapDonHangEntity grantReview = new QuyenTruyCapDonHangEntity();
            grantReview.setDonHangId(donHang.getId());
            grantReview.setChiTietDonHangId(ct.getId());
            grantReview.setMucDich("GUI_NHAN_XET");
            grantReview.setTokenHash(tinhSha256Hex(rawReviewToken));
            grantReview.setExpiresAt(now.plus(Duration.ofHours(24)));
            quyenTruyCapRepository.save(grantReview);
        }

        ghiLichSu(donHang.getId(), "DANG_GIAO", "GIAO_THANH_CONG", "GIAO_THANH_CONG", "Giao hàng thành công", actorId, "NHAN_VIEN");
    }

    /**
     * FR-049: Ghi nhận giao hàng thất bại
     */
    @Transactional
    public void ghiNhanGiaoThatBai(Long donHangId, String lyDo, Long actorId) {
        DonHangEntity donHang = donHangRepository.findByIdWithLock(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        if (!"DANG_GIAO".equals(donHang.getTrangThai())) {
            throw new IllegalStateException("Đơn hàng phải ở trạng thái Đang giao");
        }

        OffsetDateTime now = OffsetDateTime.now();
        donHang.setTrangThai("GIAO_THAT_BAI");
        donHang.setUpdatedAt(now);
        donHangRepository.save(donHang);

        lanGiaoHangRepository.findTopByDonHangIdOrderByLanThuDesc(donHangId).ifPresent(lg -> {
            lg.setKetQua("THAT_BAI");
            lg.setThoiDiemKetThuc(now);
            lg.setLyDoThatBai(lyDo);
            lanGiaoHangRepository.save(lg);
        });

        ghiLichSu(donHang.getId(), "DANG_GIAO", "GIAO_THAT_BAI", "GIAO_THAT_BAI", lyDo, actorId, "NHAN_VIEN");
    }

    /**
     * Chuyển sang chờ hoàn hàng sau 72h giao thất bại (D-12, FR-049)
     */
    @Transactional
    public void chuyenSangChoHoanHang(Long donHangId, Long actorId) {
        DonHangEntity donHang = donHangRepository.findByIdWithLock(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        if (!"GIAO_THAT_BAI".equals(donHang.getTrangThai())) {
            throw new IllegalStateException("Đơn hàng phải ở trạng thái Giao thất bại để chuyển chờ hoàn");
        }

        donHang.setTrangThai("CHO_HOAN_HANG");
        donHang.setUpdatedAt(OffsetDateTime.now());
        donHangRepository.save(donHang);

        // Tạo phiếu hoàn hàng tổng hợp (D-06: mỗi đơn tối đa 1 phiếu)
        if (phieuHoanHangRepository.findByDonHangId(donHangId).isEmpty()) {
            PhieuHoanHangEntity ph = new PhieuHoanHangEntity();
            ph.setDonHangId(donHang.getId());
            ph.setTrangThai("CHO_TIEP_NHAN");
            phieuHoanHangRepository.save(ph);
        }

        ghiLichSu(donHang.getId(), "GIAO_THAT_BAI", "CHO_HOAN_HANG", "CHUYEN_CHO_HOAN", "Chuyển chờ hoàn hàng về kho", actorId, "NHAN_VIEN");
    }

    /**
     * FR-050, D-06, BLOCK-01: Tiếp nhận hàng hoàn tại kho và phân loại chất lượng
     */
    @Transactional
    public void tiepNhanHangHoanKho(Long donHangId, List<DongHangHoanRequest> dongHoans, String ghiChuKiemTra, Long actorId) {
        DonHangEntity donHang = donHangRepository.findByIdWithLock(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        if (!"CHO_HOAN_HANG".equals(donHang.getTrangThai())) {
            throw new IllegalStateException("Đơn hàng phải ở trạng thái Chờ hoàn hàng");
        }

        PhieuHoanHangEntity phieuHoan = phieuHoanHangRepository.findByDonHangId(donHangId)
                .orElseGet(() -> {
                    PhieuHoanHangEntity ph = new PhieuHoanHangEntity();
                    ph.setDonHangId(donHangId);
                    ph.setTrangThai("CHO_TIEP_NHAN");
                    return phieuHoanHangRepository.save(ph);
                });

        for (DongHangHoanRequest d : dongHoans) {
            if (d.soLuongThucNhan() != (d.soLuongDatChuan() + d.soLuongKhongDat())) {
                throw new IllegalArgumentException("Số lượng thực nhận phải bằng chuẩn + không đạt");
            }

            ChiTietHangHoanEntity cthh = new ChiTietHangHoanEntity();
            cthh.setPhieuHoanHangId(phieuHoan.getId());
            cthh.setChiTietDonHangId(d.chiTietDonHangId());
            cthh.setBienTheSanPhamId(d.bienTheId());
            cthh.setDonHangId(donHangId); // BLOCK-01 Option A: bắt buộc NOT NULL
            cthh.setSoLuongThucNhan(d.soLuongThucNhan());
            cthh.setSoLuongDatChuan(d.soLuongDatChuan());
            cthh.setSoLuongKhongDat(d.soLuongKhongDat());
            cthh.setLyDoPhanLoai(d.lyDoPhanLoai());
            ChiTietHangHoanEntity savedCthh = chiTietHangHoanRepository.save(cthh);

            // Chỉ số lượng đạt chuẩn mới được nhập lại kho (thống nhất D-06)
            if (d.soLuongDatChuan() > 0) {
                BienTheSanPhamEntity bt = bienTheRepository.findByIdWithLock(d.bienTheId())
                        .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy biến thể"));

                int tonTruoc = bt.getSoLuongTon();
                int tonSau = tonTruoc + d.soLuongDatChuan();

                bt.setSoLuongTon(tonSau);
                bt.setUpdatedAt(OffsetDateTime.now());
                bienTheRepository.save(bt);

                BienDongTonKhoEntity bd = new BienDongTonKhoEntity();
                bd.setBienTheSanPhamId(bt.getId());
                bd.setChiTietHangHoanId(savedCthh.getId());
                bd.setLoaiBienDong("NHAP_HANG_HOAN_DAT_CHUAN");
                bd.setSoLuongThayDoi(d.soLuongDatChuan());
                bd.setTonTruoc(tonTruoc);
                bd.setTonSau(tonSau);
                bd.setKhoaIdempotency(UUID.randomUUID().toString());
                bd.setActorTaiKhoanId(actorId);
                bienDongTonKhoRepository.save(bd);
            }
        }

        phieuHoan.setTrangThai("HOAN_TAT");
        phieuHoan.setThoiDiemXacNhanNhan(OffsetDateTime.now());
        phieuHoan.setActorTiepNhanId(actorId);
        phieuHoan.setGhiChuKiemTra(ghiChuKiemTra);
        phieuHoan.setUpdatedAt(OffsetDateTime.now());
        phieuHoanHangRepository.save(phieuHoan);

        donHang.setTrangThai("DA_HOAN_HANG");
        donHang.setUpdatedAt(OffsetDateTime.now());
        donHangRepository.save(donHang);

        ghiLichSu(donHang.getId(), "CHO_HOAN_HANG", "DA_HOAN_HANG", "HOAN_TAT_HOAN_HANG", "Kho tiếp nhận và nhập tồn hàng đạt chuẩn", actorId, "NHAN_VIEN");
    }

    /**
     * FR-048, BR-018: Hủy đơn hàng hợp lệ, bắt buộc ghi lý do, hoàn tồn nếu đã trừ
     */
    @Transactional
    public void huyDonHang(Long donHangId, String lyDo, Long actorId, String nguonThaoTac) {
        if (lyDo == null || lyDo.trim().isEmpty()) {
            throw new IllegalArgumentException("Lý do hủy đơn là bắt buộc (BR-018)");
        }

        DonHangEntity donHang = donHangRepository.findByIdWithLock(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        String trangThaiCu = donHang.getTrangThai();
        if ("DA_HUY".equals(trangThaiCu) || "DA_HOAN_HANG".equals(trangThaiCu) || "GIAO_THANH_CONG".equals(trangThaiCu)) {
            throw new IllegalStateException("Không thể hủy đơn hàng ở trạng thái " + trangThaiCu);
        }

        if ("VNPAY".equals(donHang.getPhuongThucThanhToan())
                && !"THAT_BAI".equals(donHang.getTrangThaiThanhToan())) {
            throw new IllegalStateException("Hãy đối soát giao dịch thanh toán cũ trước khi xử lý hủy đơn.");
        }

        if ("VIETQR".equals(donHang.getPhuongThucThanhToan())
                && "DA_THANH_TOAN".equals(donHang.getTrangThaiThanhToan())) {
            throw new IllegalStateException("Hãy xử lý đối soát giao dịch VietQR đã nhận trước khi hủy đơn.");
        }

        if (donHang.getThanhToanMaPhien() != null
                && ("DA_THANH_TOAN".equals(donHang.getTrangThaiThanhToan())
                || (donHang.getThanhToanLienKet() != null && !"THAT_BAI".equals(donHang.getTrangThaiThanhToan())))) {
            throw new IllegalStateException("Hãy đối soát cổng thanh toán trước khi hủy đơn.");
        }

        // Nếu đơn đã ở DANG_CHUAN_BI (đã trừ tồn kho), bắt buộc hoàn lại tồn kho
        if ("DANG_CHUAN_BI".equals(trangThaiCu)) {
            List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHangId(donHangId);
            for (ChiTietDonHangEntity ct : chiTiets) {
                BienTheSanPhamEntity bt = bienTheRepository.findByIdWithLock(ct.getBienTheSanPhamId())
                        .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy biến thể"));

                int tonTruoc = bt.getSoLuongTon();
                int tonSau = tonTruoc + ct.getSoLuong();

                bt.setSoLuongTon(tonSau);
                bt.setUpdatedAt(OffsetDateTime.now());
                bienTheRepository.save(bt);

                BienDongTonKhoEntity bd = new BienDongTonKhoEntity();
                bd.setBienTheSanPhamId(bt.getId());
                bd.setChiTietDonHangId(ct.getId());
                bd.setLoaiBienDong("HOAN_TRA_DON_HUY");
                bd.setSoLuongThayDoi(ct.getSoLuong());
                bd.setTonTruoc(tonTruoc);
                bd.setTonSau(tonSau);
                bd.setKhoaIdempotency(UUID.randomUUID().toString());
                bd.setLyDo("Hoàn tồn do hủy đơn: " + lyDo);
                bd.setActorTaiKhoanId(actorId);
                bienDongTonKhoRepository.save(bd);
            }
        }

        // Nếu đơn đã tạo vận đơn đối tác thì gọi hủy vận đơn phía hãng
        if (donHang.getMaVanDonDoiTac() != null && !donHang.getMaVanDonDoiTac().isBlank()) {
            String maHang = donHang.getMaHangVanChuyen() != null ? donHang.getMaHangVanChuyen() : "NOI_BO";
            try {
                CauHinhHangVanChuyenEntity cauHinh = hangVanChuyenRepository.findByMaHang(maHang).orElse(null);
                vanChuyenService.timCongVanChuyen(maHang)
                        .ifPresent(cong -> cong.huyVanDon(donHang, lyDo, cauHinh));
                donHang.setTrangThaiVanDonDoiTac("DA_HUY");
            } catch (Exception ignored) {
                // Không chặn luồng hủy đơn nội bộ nếu API đối tác lỗi tạm thời
            }
        }

        donHang.setTrangThai("DA_HUY");
        donHang.setCancelledAt(OffsetDateTime.now());
        donHang.setUpdatedAt(OffsetDateTime.now());
        donHangRepository.save(donHang);

        ghiLichSu(donHang.getId(), trangThaiCu, "DA_HUY", "HUY_DON", lyDo, actorId, nguonThaoTac);
    }

    /**
     * FR-016, FR-017, D-02: Tra cứu Bill công khai qua Token an toàn
     */
    @Transactional(readOnly = true)
    public TraCuuBillResponse traCuuBillCongKhai(String rawToken, String maDonHang) {
        return chuyenThanhTraCuuBillResponse(layDonCoQuyenXemBill(rawToken, maDonHang));
    }

    @Transactional(readOnly = true)
    public VietQrResponse layVietQrChoDon(String rawToken) {
        var don = layDonCoQuyenXemBill(rawToken, null);
        if (!"VIETQR".equals(don.getPhuongThucThanhToan())
                || !"CHO_THANH_TOAN".equals(don.getTrangThaiThanhToan())
                || !"CHO_XAC_NHAN".equals(don.getTrangThai())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn hàng hiện không chờ chuyển khoản VietQR.");
        }
        return vietQrService.taoQr(don);
    }

    private DonHangEntity layDonCoQuyenXemBill(String rawToken, String maDonHang) {
        return donHangRepository.findById(layIdDonCoQuyenXemBill(rawToken))
                .filter(d -> maDonHang == null || maDonHang.isBlank() || d.getMaDonHang().equals(maDonHang.trim()))
                .orElseThrow(() -> new AccessDeniedException("Quyền xem Bill không hợp lệ"));
    }

    Long layIdDonCoQuyenXemBill(String rawToken) {
        OffsetDateTime hienTai = OffsetDateTime.now();
        return quyenTruyCapRepository.findByTokenHash(tinhSha256Hex(rawToken))
                .filter(g -> "XEM_DON".equals(g.getMucDich()) && g.getRevokedAt() == null
                        && (g.getExpiresAt() == null || g.getExpiresAt().isAfter(hienTai)))
                .map(QuyenTruyCapDonHangEntity::getDonHangId)
                .orElseThrow(() -> new AccessDeniedException("Quyền xem Bill không hợp lệ"));
    }

    private TraCuuBillResponse chuyenThanhTraCuuBillResponse(DonHangEntity d) {
        List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHangId(d.getId());

        // Kiểm tra điều kiện mở quyền nhận xét (BR-008, 24h sau giao thành công)
        boolean coQuyenNhanXet = "GIAO_THANH_CONG".equals(d.getTrangThai())
                && d.getDeliveredAt() != null
                && Duration.between(d.getDeliveredAt(), OffsetDateTime.now()).toHours() < 24;

        List<TraCuuBillResponse.DongHangChiTietDto> dtos = chiTiets.stream()
                .map(ct -> {
                    String reviewToken = null;
                    if (coQuyenNhanXet) {
                        reviewToken = quyenTruyCapRepository.findByChiTietDonHangIdAndMucDich(ct.getId(), "GUI_NHAN_XET")
                                .filter(g -> g.getConsumedAt() == null && g.getRevokedAt() == null)
                                .map(QuyenTruyCapDonHangEntity::getTokenHash)
                                .orElse(null);
                    }
                    return new TraCuuBillResponse.DongHangChiTietDto(
                            ct.getId(), ct.getTenSanPhamSnapshot(), ct.getTenBienTheSnapshot(),
                            ct.getSkuSnapshot(), ct.getQuyCachSnapshot(), ct.getSoLuong(),
                            ct.getDonGia(), ct.getThanhTien(), reviewToken
                    );
                })
                .toList();

        // D-02, SEC-013: Che số điện thoại người nhận (098***1234)
        String sdtMasked = cheSoDienThoai(d.getSoDienThoai());
        String diaChiDayDu = d.getDiaChiChiTiet() + ", " + d.getTenPhuongXaSnapshot() + ", " + d.getTenTinhSnapshot();

        return new TraCuuBillResponse(
                d.getMaDonHang(), d.getHoTenNguoiNhan(), sdtMasked, diaChiDayDu,
                d.getGhiChuGiaoHang(), d.getTrangThai(), d.getTienHang(),
                d.getMaKhuyenMai(), d.getTienGiamGia() != null ? d.getTienGiamGia() : BigDecimal.ZERO,
                d.getPhiVanChuyen(),
                d.getTongCod(),
                d.getPhuongThucThanhToan() != null ? d.getPhuongThucThanhToan() : "COD",
                d.getTrangThaiThanhToan(),
                d.getSoNgayGiaoMin(), d.getSoNgayGiaoMax(), d.getCreatedAt(),
                d.getDeliveredAt(), dtos,
                d.getMaHangVanChuyen(), d.getTenHangVanChuyen(),
                d.getTenDichVuVanChuyen(), d.getMaVanDonDoiTac(), d.getTrangThaiVanDonDoiTac(),
                d.getThoiGianGiaoDuKien()
        );
    }

    /**
     * FR-020, FR-021, D-03 Phương án 2: Gửi nhận xét sau xác minh số điện thoại 10 chữ số
     */
    @Transactional
    public void guiNhanXetKhachHang(GuiNhanXetRequest request) {
        String tokenHash = tinhSha256Hex(request.tokenNhanXet());
        QuyenTruyCapDonHangEntity grant = quyenTruyCapRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Quyền nhận xét không hợp lệ hoặc không tồn tại"));

        if (!"GUI_NHAN_XET".equals(grant.getMucDich()) || !grant.getChiTietDonHangId().equals(request.chiTietDonHangId())) {
            throw new IllegalArgumentException("Token nhận xét không khớp với dòng sản phẩm được chọn");
        }

        if (grant.getConsumedAt() != null) {
            throw new IllegalStateException("Quyền nhận xét của dòng sản phẩm này đã được sử dụng (tối đa 1 nhận xét/dòng)");
        }

        if (grant.getRevokedAt() != null || (grant.getExpiresAt() != null && grant.getExpiresAt().isBefore(OffsetDateTime.now()))) {
            throw new IllegalStateException("Thời hạn nhận xét đã kết thúc (quá 24 giờ kể từ khi giao thành công)");
        }

        DonHangEntity donHang = donHangRepository.findById(grant.getDonHangId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        if (!"GIAO_THANH_CONG".equals(donHang.getTrangThai())) {
            throw new IllegalStateException("Chỉ có thể nhận xét sau khi đơn hàng đã giao thành công");
        }

        // Xác minh danh tính người nhận xét qua số điện thoại 10 chữ số (D-03 Phương án 2)
        String sdtChuanHoa = request.soDienThoai().trim().replace("+84", "0");
        String sdtDonChuanHoa = donHang.getSoDienThoai().trim().replace("+84", "0");
        if (!sdtChuanHoa.equals(sdtDonChuanHoa)) {
            throw new IllegalArgumentException("Số điện thoại xác minh không khớp với số điện thoại nhận đơn hàng");
        }

        // Đánh dấu grant đã tiêu thụ
        grant.setConsumedAt(OffsetDateTime.now());
        quyenTruyCapRepository.save(grant);

        // Lưu nhận xét
        NhanXetSanPhamEntity nx = new NhanXetSanPhamEntity();
        nx.setChiTietDonHangId(request.chiTietDonHangId());
        nx.setQuyenTruyCapDonHangId(grant.getId());
        nx.setNoiDung(request.noiDung().trim());
        nx.setTrangThai("CHO_DUYET");
        NhanXetSanPhamEntity savedNx = nhanXetRepository.save(nx);

        if (request.danhSachAnh() != null) {
            for (GuiNhanXetRequest.AnhNhanXetDto a : request.danhSachAnh()) {
                AnhNhanXetEntity anh = new AnhNhanXetEntity();
                anh.setNhanXetId(savedNx.getId());
                anh.setObjectKey(a.objectKey());
                anh.setThuTu(a.thuTu());
                anh.setMimeType(a.mimeType());
                anh.setKichThuocBytes(a.kichThuocBytes());
                anhNhanXetRepository.save(anh);
            }
        }
    }

    /**
     * FR-045: Danh sách đơn hàng phía Quản trị
     */
    public org.springframework.data.domain.Page<DonHangQuanTriDto> layDanhSachDonHangQuanTri(
            String trangThai, String tuKhoa, org.springframework.data.domain.Pageable pageable
    ) {
        return donHangRepository.timKiemQuanTri(trangThai, tuKhoa, pageable)
                .map(d -> new DonHangQuanTriDto(
                        d.getId(), d.getMaDonHang(), d.getHoTenNguoiNhan(), d.getSoDienThoai(),
                        d.getDiaChiChiTiet(), d.getTenPhuongXaSnapshot(), d.getTenTinhSnapshot(),
                        d.getGhiChuGiaoHang(), d.getTrangThai(), d.getTienHang(),
                        d.getMaKhuyenMai(), d.getTienGiamGia() != null ? d.getTienGiamGia() : BigDecimal.ZERO,
                        d.getPhiVanChuyen(),
                        d.getTongCod(),
                        d.getPhuongThucThanhToan() != null ? d.getPhuongThucThanhToan() : "COD",
                        d.getTrangThaiThanhToan(),
                        d.getSoNgayGiaoMin(), d.getSoNgayGiaoMax(), d.getCreatedAt(),
                        d.getConfirmedAt(), d.getHandedToCarrierAt(), d.getDeliveredAt(), d.getCancelledAt(),
                        Collections.emptyList(), Collections.emptyList(),
                        d.getMaHangVanChuyen(), d.getTenHangVanChuyen(), d.getMaDichVuVanChuyen(),
                        d.getTenDichVuVanChuyen(), d.getMaVanDonDoiTac(), d.getTrangThaiVanDonDoiTac(),
                        d.getDuongDanInNhan(), d.getKhoiLuongGram(), d.getThoiGianGiaoDuKien()
                ));
    }

    /**
     * FR-045: Chi tiết đơn hàng nội bộ
     */
    public DonHangQuanTriDto layChiTietDonHangQuanTri(Long donHangId) {
        DonHangEntity d = donHangRepository.findById(donHangId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

        List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHangId(donHangId);
        List<DonHangQuanTriDto.DongHangDto> dongHangs = chiTiets.stream()
                .map(ct -> new DonHangQuanTriDto.DongHangDto(
                        ct.getId(), ct.getBienTheSanPhamId(), ct.getTenSanPhamSnapshot(),
                        ct.getTenBienTheSnapshot(), ct.getSkuSnapshot(), ct.getQuyCachSnapshot(),
                        ct.getSoLuong(), ct.getDonGia(), ct.getThanhTien()
                ))
                .toList();

        List<LichSuDonHangEntity> lichSus = lichSuDonHangRepository.findByDonHangIdOrderByCreatedAtDesc(donHangId);
        List<DonHangQuanTriDto.LichSuDto> lsDtos = lichSus.stream()
                .map(ls -> new DonHangQuanTriDto.LichSuDto(
                        ls.getId(), ls.getTrangThaiCu(), ls.getTrangThaiMoi(), ls.getHanhDong(),
                        ls.getLyDo(), ls.getNguonThaoTac(), ls.getActorTaiKhoanId(), ls.getCreatedAt()
                ))
                .toList();

        return new DonHangQuanTriDto(
                d.getId(), d.getMaDonHang(), d.getHoTenNguoiNhan(), d.getSoDienThoai(),
                d.getDiaChiChiTiet(), d.getTenPhuongXaSnapshot(), d.getTenTinhSnapshot(),
                d.getGhiChuGiaoHang(), d.getTrangThai(), d.getTienHang(),
                d.getMaKhuyenMai(), d.getTienGiamGia() != null ? d.getTienGiamGia() : BigDecimal.ZERO,
                d.getPhiVanChuyen(),
                d.getTongCod(),
                d.getPhuongThucThanhToan() != null ? d.getPhuongThucThanhToan() : "COD",
                d.getTrangThaiThanhToan(),
                d.getSoNgayGiaoMin(), d.getSoNgayGiaoMax(), d.getCreatedAt(),
                d.getConfirmedAt(), d.getHandedToCarrierAt(), d.getDeliveredAt(), d.getCancelledAt(),
                dongHangs, lsDtos,
                d.getMaHangVanChuyen(), d.getTenHangVanChuyen(), d.getMaDichVuVanChuyen(),
                d.getTenDichVuVanChuyen(), d.getMaVanDonDoiTac(), d.getTrangThaiVanDonDoiTac(),
                d.getDuongDanInNhan(), d.getKhoiLuongGram(), d.getThoiGianGiaoDuKien()
        );
    }

    @Transactional
    public void xacNhanChuyenKhoanVietQr(Long id, XacNhanVietQrRequest request, Long actorId) {
        var don = donHangRepository.findByIdWithLock(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng."));
        if (!"VIETQR".equals(don.getPhuongThucThanhToan())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn hàng không dùng VietQR.");
        }
        if (don.getTongCod().compareTo(request.soTienThucNhan()) != 0) {
            throw new IllegalArgumentException("Số tiền thực nhận phải bằng tổng tiền của đơn.");
        }
        if ("DA_THANH_TOAN".equals(don.getTrangThaiThanhToan()) && don.getConfirmedAt() != null) {
            return;
        }
        if (!"CHO_XAC_NHAN".equals(don.getTrangThai())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn hiện không ở trạng thái chờ xác nhận.");
        }

        if (!"DA_THANH_TOAN".equals(don.getTrangThaiThanhToan())) {
            // Giữ tham chiếu duy nhất theo đơn cho dữ liệu đối soát hiện có.
            don.setVietqrMaGiaoDich("NOI-BO-VIETQR-" + id);
            don.setVietqrXacNhanAt(OffsetDateTime.now());
            ghiLichSu(id, don.getTrangThai(), don.getTrangThai(), "XAC_NHAN_VIETQR",
                    "Quản trị viên xác nhận đã nhận đủ tiền chuyển khoản", actorId, "ADMIN");
        }
        xacNhanVaTruTonKho(don, actorId, "ADMIN", "Xác nhận đơn và trừ tồn kho sau khi nhận đủ tiền VietQR");
    }

    void ghiLichSu(Long donHangId, String cu, String moi, String hd, String lyDo, Long actorId, String nguon) {
        LichSuDonHangEntity ls = new LichSuDonHangEntity();
        ls.setDonHangId(donHangId);
        ls.setTrangThaiCu(cu);
        ls.setTrangThaiMoi(moi);
        ls.setHanhDong(hd);
        ls.setLyDo(lyDo);
        ls.setActorTaiKhoanId(actorId);
        ls.setNguonThaoTac(nguon);
        ls.setMetadata("{}");
        lichSuDonHangRepository.save(ls);
    }

    private String cheSoDienThoai(String phone) {
        if (phone == null || phone.length() < 7) return "***";
        return phone.substring(0, 3) + "***" + phone.substring(phone.length() - 4);
    }

    private String sinhMaDonHang() {
        String ngay = DateTimeFormatter.ofPattern("yyMMdd").format(OffsetDateTime.now());
        int randomNum = 10000 + secureRandom.nextInt(90000);
        return "NDL-" + ngay + "-" + randomNum;
    }

    private String sinhTokenNgauNhien32Bytes() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private String tinhSha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Lỗi thuật toán băm SHA-256: " + e.getMessage(), e);
        }
    }

    private record DongHangTaoMoi(
            Long bienTheId, String tenSanPham, String tenBienThe, String sku, String quyCach,
            Integer soLuong, BigDecimal donGia, BigDecimal thanhTien
    ) {}
}
