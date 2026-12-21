package vn.nutridalat.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.server.ResponseStatusException;
import vn.nutridalat.backend.dto.khachhang.*;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;
import vn.nutridalat.backend.entity.XacThucTaiKhoanKhachEntity;
import vn.nutridalat.backend.repository.TaiKhoanKhachHangRepository;
import vn.nutridalat.backend.repository.XacThucTaiKhoanKhachRepository;
import vn.nutridalat.backend.security.JwtService;
import vn.nutridalat.backend.security.TaiKhoanKhachHangPrincipal;

@Service
public class TaiKhoanKhachHangService {
    private static final Logger log = LoggerFactory.getLogger(TaiKhoanKhachHangService.class);
    private final DinhDanhDangNhap dinhDanhDangNhap;
    private static final String XAC_MINH_EMAIL = "XAC_MINH_EMAIL";
    private static final String XAC_MINH_SDT = "XAC_MINH_SDT";
    private static final String KHOI_PHUC = "KHOI_PHUC_MAT_KHAU";

    private final TaiKhoanKhachHangRepository taiKhoanRepository;
    private final XacThucTaiKhoanKhachRepository xacThucRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final GioiHanTanSuatService gioiHanTanSuatService;
    private final GuiMaEmailKhachHang guiMaEmail;
    private final String maBiMat;
    private final SecureRandom secureRandom = new SecureRandom();

    public TaiKhoanKhachHangService(
            DinhDanhDangNhap dinhDanhDangNhap,
            TaiKhoanKhachHangRepository taiKhoanRepository,
            XacThucTaiKhoanKhachRepository xacThucRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            GioiHanTanSuatService gioiHanTanSuatService,
            GuiMaEmailKhachHang guiMaEmail,
            @Value("${nutridalat.khach-hang.code-secret:${nutridalat.jwt.secret}}") String maBiMat
    ) {
        this.dinhDanhDangNhap = dinhDanhDangNhap;
        this.taiKhoanRepository = taiKhoanRepository;
        this.xacThucRepository = xacThucRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.gioiHanTanSuatService = gioiHanTanSuatService;
        this.guiMaEmail = guiMaEmail;
        this.maBiMat = maBiMat;
    }

    @Transactional
    public KetQuaGuiMaKhachResponse dangKy(DangKyTaiKhoanKhachRequest request) {
        String email = chuanHoaEmail(request.email());
        String soDienThoai = chuanHoaSoDienThoai(request.soDienThoai());
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:dang-ky:" + sha256(String.valueOf(email) + ":" + String.valueOf(soDienThoai)),
                5, 3600, "Đã tạo quá nhiều tài khoản trong thời gian ngắn.");
        kiemTraDinhDanh(email, soDienThoai);
        kiemTraMatKhau(request.matKhau());
        if (dinhDanhDangNhap.trungNoiBo(email, soDienThoai)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email hoặc số điện thoại đã được sử dụng");
        }
        if (email == null && soDienThoai == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cần cung cấp email hoặc số điện thoại");
        }
        kiemTraKenhGui(email != null);
        if (email != null && taiKhoanRepository.existsByEmailIgnoreCase(email)
                || soDienThoai != null && taiKhoanRepository.existsBySoDienThoai(soDienThoai)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email hoặc số điện thoại đã được sử dụng");
        }

        TaiKhoanKhachHangEntity taiKhoan = new TaiKhoanKhachHangEntity();
        taiKhoan.setEmail(email);
        taiKhoan.setSoDienThoai(soDienThoai);
        taiKhoan.setHoTen(request.hoTen().trim());
        taiKhoan.setMatKhauHash(passwordEncoder.encode(request.matKhau()));
        taiKhoan.setDangHoatDong(true);
        taiKhoan.setCreatedAt(OffsetDateTime.now());
        taiKhoan.setUpdatedAt(OffsetDateTime.now());
        taiKhoan = taiKhoanRepository.save(taiKhoan);

        String kenh = email != null ? "EMAIL" : "SO_DIEN_THOAI";
        String mucDich = email != null ? XAC_MINH_EMAIL : XAC_MINH_SDT;
        guiMaXacThuc(taiKhoan, mucDich, email != null);
        return new KetQuaGuiMaKhachResponse(
                "Đã gửi mã xác minh qua email. Bạn hãy kiểm tra hộp thư.",
                kenh,
                cheDiemDen(email != null ? email : soDienThoai, email != null)
        );
    }

    @Transactional(readOnly = true)
    public KetQuaXacThucKhachResponse dangNhap(DangNhapTaiKhoanKhachRequest request) {
        String dinhDanh = request.dinhDanh().trim();
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:dang-nhap:" + sha256(chuanHoaDinhDanh(dinhDanh)),
                10, 900, "Đăng nhập quá nhiều lần. Vui lòng thử lại sau.");
        Optional<TaiKhoanKhachHangEntity> timThay = dinhDanh.contains("@")
                ? taiKhoanRepository.findByEmailIgnoreCase(chuanHoaEmail(dinhDanh))
                : taiKhoanRepository.findBySoDienThoai(chuanHoaSoDienThoai(dinhDanh));
        TaiKhoanKhachHangEntity taiKhoan = timThay.orElseThrow(() -> new BadCredentialsException("Thông tin đăng nhập không chính xác"));
        if (request.matKhau().getBytes(StandardCharsets.UTF_8).length > 72
                || !Boolean.TRUE.equals(taiKhoan.getDangHoatDong())
                || !passwordEncoder.matches(request.matKhau(), taiKhoan.getMatKhauHash())) {
            throw new BadCredentialsException("Thông tin đăng nhập không chính xác");
        }
        boolean daXacMinh = dinhDanh.contains("@")
                ? taiKhoan.getEmailDaXacMinhAt() != null : taiKhoan.getSoDienThoaiDaXacMinhAt() != null;
        if (!daXacMinh) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vui lòng xác minh email hoặc số điện thoại trước khi đăng nhập");
        }
        TaiKhoanKhachHangPrincipal principal = new TaiKhoanKhachHangPrincipal(taiKhoan);
        return new KetQuaXacThucKhachResponse("Đăng nhập thành công", jwtService.sinhToken(principal),
                "Bearer", 86400L, thongTin(taiKhoan));
    }

    @Transactional(readOnly = true)
    public ThongTinTaiKhoanKhachResponse layHoSo(TaiKhoanKhachHangPrincipal principal) {
        return thongTin(layTaiKhoan(principal.getId()));
    }

    @Transactional
    public CapNhatHoSoKhachResponse capNhatHoSo(
            TaiKhoanKhachHangPrincipal principal, CapNhatTaiKhoanKhachRequest request
    ) {
        TaiKhoanKhachHangEntity taiKhoan = layTaiKhoan(principal.getId());
        String emailMoi = request.email() == null ? taiKhoan.getEmail() : chuanHoaEmail(request.email());
        String soMoi = request.soDienThoai() == null ? taiKhoan.getSoDienThoai() : chuanHoaSoDienThoai(request.soDienThoai());
        kiemTraDinhDanh(emailMoi, soMoi);
        if (emailMoi == null && soMoi == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tài khoản cần ít nhất một kênh liên hệ");
        }
        if (emailMoi != null && taiKhoanRepository.findByEmailIgnoreCase(emailMoi)
                .filter(other -> !other.getId().equals(taiKhoan.getId())).isPresent()
                || soMoi != null && taiKhoanRepository.findBySoDienThoai(soMoi)
                .filter(other -> !other.getId().equals(taiKhoan.getId())).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email hoặc số điện thoại đã được sử dụng");
        }
        if (dinhDanhDangNhap.trungNoiBo(emailMoi, soMoi)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email hoặc số điện thoại đã được sử dụng");
        }
        boolean doiEmail = !java.util.Objects.equals(emailMoi, taiKhoan.getEmail());
        boolean doiSo = !java.util.Objects.equals(soMoi, taiKhoan.getSoDienThoai());
        taiKhoan.setEmail(emailMoi);
        taiKhoan.setSoDienThoai(soMoi);
        taiKhoan.setHoTen(request.hoTen().trim());
        if (doiEmail) taiKhoan.setEmailDaXacMinhAt(null);
        if (doiSo) taiKhoan.setSoDienThoaiDaXacMinhAt(null);
        if (doiEmail || doiSo) {
            OffsetDateTime now = OffsetDateTime.now();
            xacThucRepository.findAllByTaiKhoanKhachHang_IdAndConsumedAtIsNull(taiKhoan.getId())
                    .forEach(ma -> ma.setConsumedAt(now));
        }
        taiKhoan.setUpdatedAt(mocCapNhatMoi(taiKhoan));
        TaiKhoanKhachHangEntity saved = taiKhoanRepository.save(taiKhoan);
        return new CapNhatHoSoKhachResponse(thongTin(saved),
                jwtService.sinhToken(new TaiKhoanKhachHangPrincipal(saved)), "Bearer", 86400L);
    }

    @Transactional
    public void dangXuat(TaiKhoanKhachHangPrincipal principal) {
        TaiKhoanKhachHangEntity taiKhoan = layTaiKhoan(principal.getId());
        taiKhoan.setUpdatedAt(mocCapNhatMoi(taiKhoan));
        taiKhoanRepository.save(taiKhoan);
    }

    @Transactional
    public KetQuaGuiMaKhachResponse guiLaiMaXacMinh(TaiKhoanKhachHangPrincipal principal, String kenh) {
        if (!"EMAIL".equals(kenh) && !"SO_DIEN_THOAI".equals(kenh)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kênh xác minh không hợp lệ");
        }
        kiemTraKenhGui("EMAIL".equals(kenh));
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:gui-lai:" + principal.getId(),
                3, 3600, "Bạn đã yêu cầu quá nhiều mã xác minh. Vui lòng thử lại sau.");
        TaiKhoanKhachHangEntity taiKhoan = layTaiKhoan(principal.getId());
        boolean guiEmail = "EMAIL".equals(kenh);
        String diemDen = guiEmail ? taiKhoan.getEmail() : taiKhoan.getSoDienThoai();
        if (diemDen == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tài khoản chưa có kênh liên hệ này");
        String mucDich = guiEmail ? XAC_MINH_EMAIL : XAC_MINH_SDT;
        guiMaXacThuc(taiKhoan, mucDich, guiEmail);
        return new KetQuaGuiMaKhachResponse("Mã xác minh đã được gửi.", kenh,
                cheDiemDen(diemDen, guiEmail));
    }

    @Transactional
    public KetQuaGuiMaKhachResponse yeuCauGuiLaiMaXacMinh(String dinhDanh, String kenh) {
        if (!"EMAIL".equals(kenh) && !"SO_DIEN_THOAI".equals(kenh)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kênh xác minh không hợp lệ");
        }
        kiemTraKenhGui("EMAIL".equals(kenh));
        String khoa = chuanHoaDinhDanh(dinhDanh);
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:yeu-cau-xac-minh:" + sha256(khoa),
                3, 3600, "Bạn đã yêu cầu quá nhiều mã xác minh. Vui lòng thử lại sau.");
        Optional<TaiKhoanKhachHangEntity> ketQua = timTaiKhoanKhongBatBuoc(dinhDanh);
        if (ketQua.isEmpty()) return phanHoiYeuCauMaChung();
        TaiKhoanKhachHangEntity taiKhoan = ketQua.get();
        boolean guiEmail = "EMAIL".equals(kenh);
        String diemDen = guiEmail ? taiKhoan.getEmail() : taiKhoan.getSoDienThoai();
        boolean daXacMinh = guiEmail ? taiKhoan.getEmailDaXacMinhAt() != null
                : taiKhoan.getSoDienThoaiDaXacMinhAt() != null;
        if (diemDen == null || daXacMinh) return phanHoiYeuCauMaChung();
        guiMaTheoYeuCauCongKhai(taiKhoan, guiEmail ? XAC_MINH_EMAIL : XAC_MINH_SDT, guiEmail);
        return phanHoiYeuCauMaChung();
    }

    @Transactional
    public void xacMinh(XacMinhTaiKhoanKhachRequest request) {
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:xac-minh:" + sha256(chuanHoaDinhDanh(request.dinhDanh())),
                5, 900, "Bạn đã nhập mã quá nhiều lần. Vui lòng yêu cầu mã mới sau.");
        String mucDich = "EMAIL".equals(request.kenh()) ? XAC_MINH_EMAIL : XAC_MINH_SDT;
        TaiKhoanKhachHangEntity taiKhoan = timTaiKhoan(request.dinhDanh());
        XacThucTaiKhoanKhachEntity xacThuc = timMa(taiKhoan, mucDich, request.maXacMinh());
        OffsetDateTime now = OffsetDateTime.now();
        if (xacThuc.getExpiresAt().isBefore(now)) {
            throw new ResponseStatusException(HttpStatus.GONE, "Mã xác minh đã hết hạn");
        }
        xacThuc.setConsumedAt(now);
        xacThucRepository.save(xacThuc);
        if (XAC_MINH_EMAIL.equals(mucDich)) taiKhoan.setEmailDaXacMinhAt(now);
        else taiKhoan.setSoDienThoaiDaXacMinhAt(now);
        taiKhoan.setUpdatedAt(mocCapNhatMoi(taiKhoan));
        taiKhoanRepository.save(taiKhoan);
    }

    @Transactional
    public KetQuaGuiMaKhachResponse yeuCauKhoiPhuc(String dinhDanh) {
        kiemTraKenhGui(true);
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:yeu-cau-khoi-phuc:" + sha256(chuanHoaDinhDanh(dinhDanh)),
                3, 3600, "Bạn đã yêu cầu quá nhiều mã khôi phục. Vui lòng thử lại sau.");
        Optional<TaiKhoanKhachHangEntity> timThay = timTaiKhoanKhongBatBuoc(dinhDanh);
        if (timThay.isPresent()) {
            TaiKhoanKhachHangEntity taiKhoan = timThay.get();
            if (taiKhoan.getEmailDaXacMinhAt() != null && taiKhoan.getEmail() != null) {
                guiMaTheoYeuCauCongKhai(taiKhoan, KHOI_PHUC, true);
            }
        }
        return new KetQuaGuiMaKhachResponse(
                "Nếu tài khoản có email đã xác minh, bạn sẽ nhận được mã khôi phục qua email.", null, null);
    }

    @Transactional
    public void datLaiMatKhau(KhoiPhucMatKhauKhachRequest request) {
        gioiHanTanSuatService.kiemTraVaGhiNhan("khach:khoi-phuc:" + sha256(chuanHoaDinhDanh(request.dinhDanh())),
                5, 900, "Bạn đã thử quá nhiều lần. Vui lòng yêu cầu mã khôi phục mới sau.");
        TaiKhoanKhachHangEntity taiKhoan = timTaiKhoan(request.dinhDanh());
        XacThucTaiKhoanKhachEntity xacThuc = timMa(taiKhoan, KHOI_PHUC, request.maXacMinh());
        OffsetDateTime now = OffsetDateTime.now();
        if (xacThuc.getExpiresAt().isBefore(now)) {
            throw new ResponseStatusException(HttpStatus.GONE, "Mã khôi phục đã hết hạn");
        }
        kiemTraMatKhau(request.matKhauMoi());
        xacThuc.setConsumedAt(now);
        xacThucRepository.save(xacThuc);
        taiKhoan.setMatKhauHash(passwordEncoder.encode(request.matKhauMoi()));
        taiKhoan.setUpdatedAt(mocCapNhatMoi(taiKhoan));
        taiKhoanRepository.save(taiKhoan);
    }

    private void guiMaTheoYeuCauCongKhai(TaiKhoanKhachHangEntity taiKhoan, String mucDich, boolean guiEmail) {
        try {
            guiMaXacThuc(taiKhoan, mucDich, guiEmail);
        } catch (ResponseStatusException ex) {
            if (!HttpStatus.SERVICE_UNAVAILABLE.equals(ex.getStatusCode())) throw ex;
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.warn("Customer verification email could not be sent for a public request");
        }
    }

    private void guiMaXacThuc(TaiKhoanKhachHangEntity taiKhoan, String mucDich, boolean guiEmail) {
        kiemTraKenhGui(guiEmail);
        OffsetDateTime now = OffsetDateTime.now();
        xacThucRepository.findAllByTaiKhoanKhachHang_IdAndMucDichAndConsumedAtIsNull(taiKhoan.getId(), mucDich)
                .forEach(old -> old.setConsumedAt(now));
        for (var ma = 0; ma < 10; ma++) {
            String code = "%06d".formatted(secureRandom.nextInt(1_000_000));
            String hash = bamMaXacMinh(taiKhoan.getId(), mucDich, code);
            if (xacThucRepository.existsByTokenHash(hash)) continue;
            XacThucTaiKhoanKhachEntity row = new XacThucTaiKhoanKhachEntity();
            row.setTaiKhoanKhachHang(taiKhoan);
            row.setMucDich(mucDich);
            row.setTokenHash(hash);
            row.setExpiresAt(now.plusMinutes(15));
            xacThucRepository.save(row);
            guiMaEmail.gui(taiKhoan.getEmail(), code, mucDich, hash);
            return;
        }
        throw new IllegalStateException("Không thể tạo mã xác minh, vui lòng thử lại");
    }

    private XacThucTaiKhoanKhachEntity timMa(TaiKhoanKhachHangEntity taiKhoan, String mucDich, String code) {
        return xacThucRepository.findFirstByTokenHashAndMucDichAndConsumedAtIsNullOrderByCreatedAtDesc(
                        bamMaXacMinh(taiKhoan.getId(), mucDich, code), mucDich)
                .filter(row -> row.getTaiKhoanKhachHang().getId().equals(taiKhoan.getId()))
                .orElseThrow(() -> new BadCredentialsException("Mã xác minh không hợp lệ"));
    }

    private TaiKhoanKhachHangEntity timTaiKhoan(String dinhDanh) {
        return timTaiKhoanKhongBatBuoc(dinhDanh)
                .orElseThrow(() -> new BadCredentialsException("Thông tin xác minh không hợp lệ"));
    }

    private Optional<TaiKhoanKhachHangEntity> timTaiKhoanKhongBatBuoc(String dinhDanh) {
        if (dinhDanh == null) return Optional.empty();
        String value = dinhDanh.trim();
        return value.contains("@") ? taiKhoanRepository.findByEmailIgnoreCase(chuanHoaEmail(value))
                : taiKhoanRepository.findBySoDienThoai(chuanHoaSoDienThoai(value));
    }

    private TaiKhoanKhachHangEntity layTaiKhoan(Long id) {
        return taiKhoanRepository.findById(id).orElseThrow(() -> new BadCredentialsException("Tài khoản không còn tồn tại"));
    }

    private OffsetDateTime mocCapNhatMoi(TaiKhoanKhachHangEntity taiKhoan) {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime last = taiKhoan.getUpdatedAt();
        if (last == null || now.toInstant().toEpochMilli() > last.toInstant().toEpochMilli()) return now;
        return last.plusNanos(1_000_000L);
    }

    private ThongTinTaiKhoanKhachResponse thongTin(TaiKhoanKhachHangEntity tk) {
        return new ThongTinTaiKhoanKhachResponse(tk.getId(), tk.getEmail(), tk.getSoDienThoai(), tk.getHoTen(),
                tk.getEmailDaXacMinhAt() != null, tk.getSoDienThoaiDaXacMinhAt() != null, tk.getCreatedAt());
    }

    private void kiemTraKenhGui(boolean guiEmail) {
        if (!guiEmail) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng dùng email để nhận mã xác minh.");
        }
        if (!guiMaEmail.khaDung()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Hiện chưa gửi được mã qua email. Vui lòng thử lại sau.");
        }
    }

    private void kiemTraDinhDanh(String email, String soDienThoai) {
        if (email != null && email.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email không hợp lệ");
        if (soDienThoai != null && (soDienThoai.length() < 9 || soDienThoai.length() > 15)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số điện thoại cần có từ 9 đến 15 chữ số");
        }
    }

    private void kiemTraMatKhau(String matKhau) {
        if (matKhau == null || matKhau.length() < 12 || matKhau.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mật khẩu cần dài ít nhất 12 ký tự và tối đa 72 byte UTF-8");
        }
    }

    private String chuanHoaEmail(String email) {
        if (email == null || email.isBlank()) return null;
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String chuanHoaSoDienThoai(String soDienThoai) {
        if (soDienThoai == null || soDienThoai.isBlank()) return null;
        String digits = soDienThoai.replaceAll("[^0-9]", "");
        if (digits.startsWith("84") && digits.length() == 11) return "0" + digits.substring(2);
        return digits;
    }

    private String chuanHoaDinhDanh(String dinhDanh) {
        if (dinhDanh == null) return "";
        return dinhDanh.contains("@") ? chuanHoaEmail(dinhDanh) : chuanHoaSoDienThoai(dinhDanh);
    }

    private String cheDiemDen(String value, boolean email) {
        if (value == null) return null;
        if (!email) return value.length() <= 4 ? "****" : value.substring(0, 3) + "***" + value.substring(value.length() - 2);
        int at = value.indexOf('@');
        return at < 1 ? "***" : value.substring(0, 1) + "***" + value.substring(at);
    }

    private KetQuaGuiMaKhachResponse phanHoiYeuCauMaChung() {
        return new KetQuaGuiMaKhachResponse("Nếu tài khoản cần xác minh, bạn sẽ nhận được mã qua email.", null, null);
    }

    private String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể băm mã xác minh", ex);
        }
    }

    private String bamMaXacMinh(Long taiKhoanId, String mucDich, String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(maBiMat.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String giaTri = taiKhoanId + ":" + mucDich + ":" + code;
            return HexFormat.of().formatHex(mac.doFinal(giaTri.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể băm mã xác minh", ex);
        }
    }
}
