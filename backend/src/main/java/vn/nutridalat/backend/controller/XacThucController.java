package vn.nutridalat.backend.controller;

import vn.nutridalat.backend.service.DinhDanhDangNhap;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.server.ResponseStatusException;
import vn.nutridalat.backend.dto.khachhang.DangNhapTaiKhoanKhachRequest;
import vn.nutridalat.backend.service.TaiKhoanKhachHangService;
import vn.nutridalat.backend.service.GioiHanTanSuatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.auth.DangNhapRequest;
import vn.nutridalat.backend.dto.auth.DangNhapResponse;
import vn.nutridalat.backend.dto.auth.DoiMatKhauRequest;
import vn.nutridalat.backend.dto.auth.ThongTinNguoiDungResponse;
import vn.nutridalat.backend.entity.NhatKyHoatDongEntity;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.repository.NhatKyHoatDongRepository;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;
import vn.nutridalat.backend.security.JwtService;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/xac-thuc")
public class XacThucController {
    private final DinhDanhDangNhap dinhDanhDangNhap;
    private final TaiKhoanKhachHangService khach;
    private final GioiHanTanSuatService gioiHan;

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TaiKhoanNoiBoRepository taiKhoanRepository;
    private final PasswordEncoder passwordEncoder;
    private final NhatKyHoatDongRepository nhatKyRepository;

    public XacThucController(
            DinhDanhDangNhap dinhDanhDangNhap,
            TaiKhoanKhachHangService khach,
            GioiHanTanSuatService gioiHan,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            TaiKhoanNoiBoRepository taiKhoanRepository,
            PasswordEncoder passwordEncoder,
            NhatKyHoatDongRepository nhatKyRepository
    ) {
        this.dinhDanhDangNhap = dinhDanhDangNhap;
        this.khach = khach;
        this.gioiHan = gioiHan;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.taiKhoanRepository = taiKhoanRepository;
        this.passwordEncoder = passwordEncoder;
        this.nhatKyRepository = nhatKyRepository;
    }

    @PostMapping("/dang-nhap-chung")
    public PhanHoiApi<?> dangNhapChung(@Valid @RequestBody DangNhapRequest request, HttpServletRequest http) {
        gioiHan.kiemTraVaGhiNhan("khach:dang-nhap-ip:" + http.getRemoteAddr(), 30, 900,
                "Đăng nhập quá nhiều lần. Vui lòng thử lại sau.");
        String ten = dinhDanhDangNhap.chuanHoa(request.tenDangNhap());
        var tenNoiBo = dinhDanhDangNhap.tenNoiBo(ten);
        boolean coKhach = dinhDanhDangNhap.coKhach(ten);
        // Chỉ xác thực khi xác định được duy nhất một tài khoản, kể cả tài khoản bị khóa.
        if (tenNoiBo.size() + (coKhach ? 1 : 0) != 1) {
            // Giữ chi phí băm tương tự trường hợp sai mật khẩu, không thử miền khác.
            passwordEncoder.encode("khong-co-tai-khoan-duy-nhat");
            throw new BadCredentialsException("Thông tin đăng nhập không chính xác");
        }
        try {
            if (coKhach) {
                var phien = khach.dangNhap(new DangNhapTaiKhoanKhachRequest(ten, request.matKhau()));
                return PhanHoiApi.thanhCong(Map.of("loai", "KHACH_HANG", "phien", phien));
            }
            var phien = xacThucNoiBo(new DangNhapRequest(tenNoiBo.getFirst(), request.matKhau()));
            return PhanHoiApi.thanhCong(Map.of("loai", "NOI_BO", "phien", phien));
        } catch (AuthenticationException | ResponseStatusException ex) {
            throw new BadCredentialsException("Thông tin đăng nhập không chính xác");
        }
    }

    @PostMapping("/dang-nhap")
    public ResponseEntity<PhanHoiApi<DangNhapResponse>> dangNhap(
            @Valid @RequestBody DangNhapRequest request, HttpServletRequest http) {
        gioiHan.kiemTraVaGhiNhan("noi-bo:dang-nhap-ip:" + http.getRemoteAddr(), 30, 900,
                "Đăng nhập quá nhiều lần. Vui lòng thử lại sau.");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(xacThucNoiBo(request)));
    }

    private DangNhapResponse xacThucNoiBo(DangNhapRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.tenDangNhap(), request.matKhau())
            );

            TaiKhoanPrincipal principal = (TaiKhoanPrincipal) authentication.getPrincipal();
            String token = jwtService.sinhToken(principal);

            // Cập nhật mốc đăng nhập gần nhất
            taiKhoanRepository.findById(principal.getId()).ifPresent(tk -> {
                tk.setLanDangNhapCuoi(OffsetDateTime.now());
                taiKhoanRepository.save(tk);
            });

            // Ghi nhật ký audit đăng nhập thành công
            ghiNhatKy(principal.getId(), "DANG_NHAP_THANH_CONG", "tai_khoan_noi_bo", principal.getId().toString(), "THANH_CONG");

            List<String> vaiTros = principal.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .filter(a -> a.startsWith("ROLE_"))
                    .map(a -> a.substring(5))
                    .toList();

            List<String> quyens = principal.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .filter(a -> !a.startsWith("ROLE_"))
                    .toList();

            return new DangNhapResponse(
                    token,
                    "Bearer",
                    86400L,
                    principal.getId(),
                    principal.getUsername(),
                    principal.getHoTen(),
                    principal.getEmail(),
                    vaiTros,
                    quyens,
                    principal.isDoiMatKhauLanDau()
            );
        } catch (BadCredentialsException e) {
            ghiNhatKy(null, "DANG_NHAP_THAT_BAI", "tai_khoan_noi_bo", request.tenDangNhap(), "THAT_BAI");
            throw new BadCredentialsException("Tên đăng nhập hoặc mật khẩu không chính xác");
        }
    }

    @PostMapping("/dang-xuat")
    @PreAuthorize("!hasAuthority('ROLE_KHACH_HANG')")
    public ResponseEntity<PhanHoiApi<Map<String, String>>> dangXuat(@AuthenticationPrincipal TaiKhoanPrincipal principal) {
        if (principal != null) {
            taiKhoanRepository.findById(principal.getId()).ifPresent(tk -> {
                tk.danhDauThayDoiTaiKhoan();
                taiKhoanRepository.save(tk);
            });
            ghiNhatKy(principal.getId(), "DANG_XUAT", "tai_khoan_noi_bo", principal.getId().toString(), "THANH_CONG");
        }
        return ResponseEntity.ok(PhanHoiApi.thanhCong(Map.of("thongBao", "Đăng xuất thành công")));
    }

    @GetMapping("/thong-tin-ca-nhan")
    @PreAuthorize("!hasAuthority('ROLE_KHACH_HANG')")
    public ResponseEntity<PhanHoiApi<ThongTinNguoiDungResponse>> layThongTinCaNhan(@AuthenticationPrincipal TaiKhoanPrincipal principal) {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.timTheoTenDangNhapKemVaiTroVaQuyen(principal.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin tài khoản"));

        List<String> vaiTros = principal.getAuthorities().stream()
                .map(a -> a.getAuthority()).filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5)).toList();
        List<String> quyens = principal.getAuthorities().stream()
                .map(a -> a.getAuthority()).filter(a -> !a.startsWith("ROLE_")).toList();

        ThongTinNguoiDungResponse response = new ThongTinNguoiDungResponse(
                tk.getId(),
                tk.getTenDangNhap(),
                tk.getHoTen(),
                tk.getEmail(),
                tk.getSoDienThoai(),
                vaiTros,
                quyens,
                Boolean.TRUE.equals(tk.getDoiMatKhauLanDau())
        );

        return ResponseEntity.ok(PhanHoiApi.thanhCong(response));
    }

    @PutMapping("/doi-mat-khau")
    @PreAuthorize("!hasAuthority('ROLE_KHACH_HANG')")
    public ResponseEntity<PhanHoiApi<Map<String, String>>> doiMatKhau(
            @AuthenticationPrincipal TaiKhoanPrincipal principal,
            @Valid @RequestBody DoiMatKhauRequest request
    ) {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.findById(principal.getId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));

        if (!passwordEncoder.matches(request.matKhauCu(), tk.getMatKhauHash())) {
            throw new BadCredentialsException("Mật khẩu hiện tại không chính xác");
        }

        tk.setMatKhauHash(passwordEncoder.encode(request.matKhauMoi()));
        tk.setDoiMatKhauLanDau(false);
        tk.danhDauThayDoiTaiKhoan();
        taiKhoanRepository.save(tk);

        ghiNhatKy(tk.getId(), "DOI_MAT_KHAU", "tai_khoan_noi_bo", tk.getId().toString(), "THANH_CONG");

        String tokenMoi = jwtService.sinhToken(new TaiKhoanPrincipal(tk));
        return ResponseEntity.ok(PhanHoiApi.thanhCong(Map.of(
                "thongBao", "Đổi mật khẩu thành công",
                "token", tokenMoi
        )));
    }

    private void ghiNhatKy(Long actorId, String loaiSuKien, String doiTuong, String doiTuongId, String ketQua) {
        try {
            NhatKyHoatDongEntity nk = new NhatKyHoatDongEntity();
            nk.setActorTaiKhoanId(actorId);
            nk.setLoaiSuKien(loaiSuKien);
            nk.setDoiTuong(doiTuong);
            nk.setDoiTuongId(doiTuongId);
            nk.setKetQua(ketQua);
            nk.setMetadata("{}");
            nhatKyRepository.save(nk);
        } catch (Exception ignored) {
            // Log audit failure must not break core business flow
        }
    }
}
