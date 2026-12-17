package vn.nutridalat.backend.controller;

import vn.nutridalat.backend.service.DinhDanhDangNhap;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.taikhoan.*;
import vn.nutridalat.backend.entity.NhatKyHoatDongEntity;
import vn.nutridalat.backend.entity.QuyenEntity;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.entity.VaiTroEntity;
import vn.nutridalat.backend.repository.NhatKyHoatDongRepository;
import vn.nutridalat.backend.repository.QuyenRepository;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;
import vn.nutridalat.backend.repository.VaiTroRepository;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/quan-tri")
public class QuanTriTaiKhoanController {
    private final DinhDanhDangNhap dinhDanhDangNhap;

    private final TaiKhoanNoiBoRepository taiKhoanRepository;
    private final VaiTroRepository vaiTroRepository;
    private final QuyenRepository quyenRepository;
    private final PasswordEncoder passwordEncoder;
    private final NhatKyHoatDongRepository nhatKyRepository;

    public QuanTriTaiKhoanController(
            DinhDanhDangNhap dinhDanhDangNhap,
            TaiKhoanNoiBoRepository taiKhoanRepository,
            VaiTroRepository vaiTroRepository,
            QuyenRepository quyenRepository,
            PasswordEncoder passwordEncoder,
            NhatKyHoatDongRepository nhatKyRepository
    ) {
        this.dinhDanhDangNhap = dinhDanhDangNhap;
        this.taiKhoanRepository = taiKhoanRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.quyenRepository = quyenRepository;
        this.passwordEncoder = passwordEncoder;
        this.nhatKyRepository = nhatKyRepository;
    }

    // =========================================================================
    // 1. QUẢN LÝ TÀI KHOẢN NỘI BỘ
    // =========================================================================

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('TAI_KHOAN_QUAN_LY')")
    @GetMapping("/tai-khoan")
    @Transactional(readOnly = true)
    public ResponseEntity<PhanHoiApi<TrangTaiKhoanQuanTriDto>> layDanhSachTaiKhoan(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) String vaiTro,
            @RequestParam(required = false) String trangThai,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        String tuKhoaChuanHoa = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        String vaiTroChuanHoa = vaiTro == null || vaiTro.isBlank() ? null : vaiTro.trim();
        Boolean dangHoatDong = switch (trangThai == null ? "" : trangThai.trim().toUpperCase(Locale.ROOT)) {
            case "ACTIVE" -> true;
            case "LOCKED" -> false;
            case "", "ALL" -> null;
            default -> throw new IllegalArgumentException("Trạng thái lọc không hợp lệ");
        };
        Page<TaiKhoanNoiBoEntity> page = taiKhoanRepository.timKiemQuanTri(
                tuKhoaChuanHoa,
                vaiTroChuanHoa,
                dangHoatDong,
                PageRequest.of(Math.max(0, trang), Math.max(1, Math.min(kichThuoc, 50)), Sort.by("id").ascending())
        );
        TrangTaiKhoanQuanTriDto ketQua = new TrangTaiKhoanQuanTriDto(
                page.getContent().stream().map(this::chuyenThanhDto).toList(),
                page.getNumber(), page.getSize(), page.getTotalPages(), page.getTotalElements(),
                page.isFirst(), page.isLast(), taiKhoanRepository.count(),
                taiKhoanRepository.countByDangHoatDongTrue(), taiKhoanRepository.countByDangHoatDongFalse(),
                taiKhoanRepository.demTatCaAdmin()
        );
        return ResponseEntity.ok(PhanHoiApi.thanhCong(ketQua));
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('TAI_KHOAN_QUAN_LY')")
    @PostMapping("/tai-khoan")
    @Transactional
    public ResponseEntity<PhanHoiApi<TaiKhoanQuanTriDto>> taoTaiKhoan(
            @AuthenticationPrincipal TaiKhoanPrincipal principal,
            @Valid @RequestBody TaoTaiKhoanRequest request
    ) {
        String tenDangNhap = request.tenDangNhap().trim();
        String tenChuan = dinhDanhDangNhap.chuanHoa(tenDangNhap);
        if (!dinhDanhDangNhap.tenNoiBo(tenChuan).isEmpty() || dinhDanhDangNhap.coKhach(tenChuan)) {
            throw new IllegalArgumentException("Tên đăng nhập đã được sử dụng");
        }

        String email = request.email() == null || request.email().isBlank()
                ? null : request.email().trim().toLowerCase(Locale.ROOT);
        if (email != null && taiKhoanRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email đã được sử dụng");
        }

        Set<VaiTroEntity> vaiTros = new HashSet<>(vaiTroRepository.findAllById(request.vaiTroIds()));
        if (vaiTros.isEmpty() || vaiTros.size() != new HashSet<>(request.vaiTroIds()).size()) {
            throw new IllegalArgumentException("Cần gán ít nhất một vai trò hợp lệ");
        }

        TaiKhoanNoiBoEntity tk = new TaiKhoanNoiBoEntity();
        tk.setTenDangNhap(tenDangNhap);
        tk.setMatKhauHash(passwordEncoder.encode(request.matKhau()));
        tk.setHoTen(request.hoTen().trim());
        tk.setEmail(email);
        tk.setSoDienThoai(request.soDienThoai() != null ? request.soDienThoai().trim() : null);
        tk.setDangHoatDong(true);
        tk.setDoiMatKhauLanDau(true);
        tk.setVaiTros(vaiTros);
        tk.setCreatedAt(OffsetDateTime.now());
        tk.danhDauThayDoiTaiKhoan();

        TaiKhoanNoiBoEntity saved = taiKhoanRepository.save(tk);

        ghiNhatKy(
                principal != null ? principal.getId() : null,
                "TAO_TAI_KHOAN",
                "tai_khoan_noi_bo",
                saved.getId().toString(),
                "THANH_CONG"
        );

        return ResponseEntity.ok(PhanHoiApi.thanhCong(chuyenThanhDto(saved), "Tạo tài khoản thành công"));
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('TAI_KHOAN_QUAN_LY')")
    @PutMapping("/tai-khoan/{id}")
    @Transactional
    public ResponseEntity<PhanHoiApi<TaiKhoanQuanTriDto>> capNhatThongTinTaiKhoan(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal,
            @Valid @RequestBody CapNhatThongTinTaiKhoanRequest request
    ) {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));

        String email = request.email() == null || request.email().isBlank()
                ? null : request.email().trim().toLowerCase(Locale.ROOT);
        if (email != null && !email.equalsIgnoreCase(tk.getEmail())
                && taiKhoanRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email đã được sử dụng");
        }

        tk.setHoTen(request.hoTen().trim());
        tk.setEmail(email);
        tk.setSoDienThoai(request.soDienThoai() == null || request.soDienThoai().isBlank()
                ? null : request.soDienThoai().trim());
        tk.danhDauThayDoiTaiKhoan();
        TaiKhoanNoiBoEntity saved = taiKhoanRepository.save(tk);

        ghiNhatKy(principal != null ? principal.getId() : null, "CAP_NHAT_TAI_KHOAN",
                "tai_khoan_noi_bo", saved.getId().toString(), "THANH_CONG");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(chuyenThanhDto(saved), "Cập nhật tài khoản thành công"));
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('TAI_KHOAN_QUAN_LY')")
    @PutMapping("/tai-khoan/{id}/trang-thai")
    @Transactional
    public ResponseEntity<PhanHoiApi<TaiKhoanQuanTriDto>> capNhatTrangThai(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal,
            @Valid @RequestBody CapNhatTrangThaiRequest request
    ) {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản ID: " + id));

        if ("admin".equalsIgnoreCase(tk.getTenDangNhap()) && Boolean.FALSE.equals(request.dangHoatDong())) {
            throw new IllegalArgumentException("Không thể khóa tài khoản quản trị viên gốc (admin)");
        }

        boolean laAdmin = tk.getVaiTros().stream().anyMatch(vt -> "ADMIN".equalsIgnoreCase(vt.getMa()));
        if (laAdmin && Boolean.TRUE.equals(tk.getDangHoatDong()) && Boolean.FALSE.equals(request.dangHoatDong())) {
            taiKhoanRepository.khoaTaiKhoanQuanTriGoc()
                    .orElseThrow(() -> new IllegalStateException("Thiếu tài khoản quản trị gốc để khóa thao tác đồng thời"));
            if (taiKhoanRepository.demAdminDangHoatDong() <= 1) {
                throw new IllegalArgumentException("Không thể khóa tài khoản Admin hoạt động cuối cùng");
            }
        }

        if (principal != null && principal.getId().equals(id) && Boolean.FALSE.equals(request.dangHoatDong())) {
            throw new IllegalArgumentException("Bạn không thể tự khóa tài khoản của chính mình");
        }

        tk.setDangHoatDong(request.dangHoatDong());
        if (Boolean.FALSE.equals(request.dangHoatDong())) {
            tk.setDisabledAt(OffsetDateTime.now());
        } else {
            tk.setDisabledAt(null);
        }
        tk.danhDauThayDoiTaiKhoan();

        TaiKhoanNoiBoEntity saved = taiKhoanRepository.save(tk);

        String hanhDong = Boolean.TRUE.equals(request.dangHoatDong()) ? "MO_KHOA_TAI_KHOAN" : "KHOA_TAI_KHOAN";
        ghiNhatKy(
                principal != null ? principal.getId() : null,
                hanhDong,
                "tai_khoan_noi_bo",
                saved.getId().toString(),
                "THANH_CONG"
        );

        return ResponseEntity.ok(PhanHoiApi.thanhCong(chuyenThanhDto(saved), "Cập nhật trạng thái thành công"));
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('TAI_KHOAN_QUAN_LY')")
    @PutMapping("/tai-khoan/{id}/vai-tro")
    @Transactional
    public ResponseEntity<PhanHoiApi<TaiKhoanQuanTriDto>> capNhatVaiTro(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal,
            @Valid @RequestBody CapNhatVaiTroRequest request
    ) {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản ID: " + id));

        if (principal != null && principal.getId().equals(id)) {
            throw new IllegalArgumentException("Bạn không thể tự thay đổi vai trò của mình");
        }
        if ("admin".equalsIgnoreCase(tk.getTenDangNhap())) {
            throw new IllegalArgumentException("Không thể thay đổi vai trò tài khoản quản trị viên gốc");
        }

        Set<VaiTroEntity> vaiTros = new HashSet<>(vaiTroRepository.findAllById(request.vaiTroIds()));
        if (vaiTros.isEmpty() || vaiTros.size() != new HashSet<>(request.vaiTroIds()).size()) {
            throw new IllegalArgumentException("Cần chỉ định ít nhất một vai trò hợp lệ");
        }

        boolean dangLaAdmin = tk.getVaiTros().stream().anyMatch(vt -> "ADMIN".equalsIgnoreCase(vt.getMa()));
        boolean seLaAdmin = vaiTros.stream().anyMatch(vt -> "ADMIN".equalsIgnoreCase(vt.getMa()));
        if (dangLaAdmin && !seLaAdmin && Boolean.TRUE.equals(tk.getDangHoatDong())) {
            taiKhoanRepository.khoaTaiKhoanQuanTriGoc()
                    .orElseThrow(() -> new IllegalStateException("Thiếu tài khoản quản trị gốc để khóa thao tác đồng thời"));
            if (taiKhoanRepository.demAdminDangHoatDong() <= 1) {
                throw new IllegalArgumentException("Không thể gỡ quyền Admin khỏi tài khoản Admin hoạt động cuối cùng");
            }
        }

        tk.setVaiTros(vaiTros);
        tk.danhDauThayDoiTaiKhoan();

        TaiKhoanNoiBoEntity saved = taiKhoanRepository.save(tk);

        ghiNhatKy(
                principal != null ? principal.getId() : null,
                "CAP_NHAT_VAI_TRO",
                "tai_khoan_noi_bo",
                saved.getId().toString(),
                "THANH_CONG"
        );

        return ResponseEntity.ok(PhanHoiApi.thanhCong(chuyenThanhDto(saved), "Cập nhật vai trò thành công"));
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('TAI_KHOAN_QUAN_LY')")
    @PutMapping("/tai-khoan/{id}/dat-lai-mat-khau")
    @Transactional
    public ResponseEntity<PhanHoiApi<Map<String, String>>> datLaiMatKhau(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal,
            @Valid @RequestBody DatLaiMatKhauAdminRequest request
    ) {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản ID: " + id));

        tk.setMatKhauHash(passwordEncoder.encode(request.matKhauMoi()));
        tk.setDoiMatKhauLanDau(true);
        tk.danhDauThayDoiTaiKhoan();
        taiKhoanRepository.save(tk);

        ghiNhatKy(
                principal != null ? principal.getId() : null,
                "DAT_LAI_MAT_KHAU_NOI_BO",
                "tai_khoan_noi_bo",
                tk.getId().toString(),
                "THANH_CONG"
        );

        return ResponseEntity.ok(PhanHoiApi.thanhCong(Map.of("thongBao", "Đặt lại mật khẩu thành công")));
    }

    // =========================================================================
    // 2. MA TRẬN PHÂN QUYỀN & VAI TRÒ
    // =========================================================================

    @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('TAI_KHOAN_QUAN_LY', 'VAI_TRO_QUAN_LY')")
    @GetMapping("/vai-tro")
    public ResponseEntity<PhanHoiApi<List<VaiTroQuanTriDto>>> layDanhSachVaiTro() {
        List<VaiTroEntity> list = vaiTroRepository.findAll();

        List<VaiTroQuanTriDto> ketQua = list.stream()
                .map(this::chuyenThanhDto)
                .sorted(Comparator.comparing(VaiTroQuanTriDto::id))
                .toList();

        return ResponseEntity.ok(PhanHoiApi.thanhCong(ketQua));
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('PHAN_QUYEN_QUAN_LY')")
    @GetMapping("/quyen")
    public ResponseEntity<PhanHoiApi<List<QuyenQuanTriDto>>> layDanhSachQuyen() {
        List<QuyenEntity> list = quyenRepository.findAll();

        List<QuyenQuanTriDto> ketQua = list.stream()
                .map(this::chuyenThanhDto)
                .sorted(Comparator.comparing(QuyenQuanTriDto::phanHe).thenComparing(QuyenQuanTriDto::ma))
                .toList();

        return ResponseEntity.ok(PhanHoiApi.thanhCong(ketQua));
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('PHAN_QUYEN_QUAN_LY')")
    @PutMapping("/vai-tro/{id}/quyen")
    @Transactional
    public ResponseEntity<PhanHoiApi<VaiTroQuanTriDto>> capNhatQuyenChoVaiTro(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal,
            @Valid @RequestBody CapNhatQuyenVaiTroRequest request
    ) {
        VaiTroEntity vt = vaiTroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vai trò ID: " + id));

        if ("ADMIN".equalsIgnoreCase(vt.getMa())) {
            throw new IllegalArgumentException("Không thể chỉnh sửa ma trận quyền của vai trò ADMIN");
        }

        List<Long> qIds = request.quyenIds() != null ? request.quyenIds() : List.of();
        Set<QuyenEntity> quyens = new HashSet<>(quyenRepository.findAllById(qIds));
        if (quyens.size() != new HashSet<>(qIds).size()) {
            throw new IllegalArgumentException("Danh sách quyền chứa mã không hợp lệ");
        }

        vt.setQuyens(quyens);
        VaiTroEntity saved = vaiTroRepository.save(vt);

        ghiNhatKy(
                principal != null ? principal.getId() : null,
                "CAP_NHAT_MA_TRAN_QUYEN",
                "vai_tro",
                saved.getId().toString(),
                "THANH_CONG"
        );

        return ResponseEntity.ok(PhanHoiApi.thanhCong(chuyenThanhDto(saved), "Cập nhật ma trận phân quyền thành công"));
    }

    // =========================================================================
    // HELPER MAPPERS & AUDIT
    // =========================================================================

    private TaiKhoanQuanTriDto chuyenThanhDto(TaiKhoanNoiBoEntity tk) {
        List<TaiKhoanQuanTriDto.VaiTroDto> vtDtos = tk.getVaiTros().stream()
                .map(v -> new TaiKhoanQuanTriDto.VaiTroDto(v.getId(), v.getMa(), v.getTen()))
                .sorted(Comparator.comparing(TaiKhoanQuanTriDto.VaiTroDto::id))
                .toList();

        return new TaiKhoanQuanTriDto(
                tk.getId(),
                tk.getTenDangNhap(),
                tk.getHoTen(),
                tk.getEmail(),
                tk.getSoDienThoai(),
                tk.getDangHoatDong(),
                tk.getDoiMatKhauLanDau(),
                tk.getLanDangNhapCuoi(),
                tk.getCreatedAt(),
                vtDtos
        );
    }

    private VaiTroQuanTriDto chuyenThanhDto(VaiTroEntity vt) {
        List<QuyenQuanTriDto> qDtos = vt.getQuyens().stream()
                .map(this::chuyenThanhDto)
                .sorted(Comparator.comparing(QuyenQuanTriDto::ma))
                .toList();

        return new VaiTroQuanTriDto(
                vt.getId(),
                vt.getMa(),
                vt.getTen(),
                vt.getMoTa(),
                vt.getDangHoatDong(),
                qDtos
        );
    }

    private QuyenQuanTriDto chuyenThanhDto(QuyenEntity q) {
        String phanHe = phanLoaiPhanHe(q.getMa());
        return new QuyenQuanTriDto(
                q.getId(),
                q.getMa(),
                q.getTen(),
                q.getMoTa(),
                phanHe
        );
    }

    private String phanLoaiPhanHe(String maQuyen) {
        if (maQuyen == null) return "Khác";
        if (maQuyen.startsWith("DANH_MUC_") || maQuyen.startsWith("SAN_PHAM_") || maQuyen.startsWith("BIEN_THE_") || maQuyen.startsWith("TON_KHO_")) {
            return "Sản phẩm & Tồn kho";
        }
        if (maQuyen.startsWith("DON_HANG_") || maQuyen.startsWith("BILL_")) {
            return "Đơn hàng & Giao nhận";
        }
        if (maQuyen.startsWith("PHI_VAN_CHUYEN_")) {
            return "Biểu phí Vận chuyển";
        }
        if (maQuyen.startsWith("BAI_VIET_") || maQuyen.startsWith("BANNER_") || maQuyen.startsWith("TRANG_CHU_")) {
            return "Nội dung & Tiếp thị";
        }
        if (maQuyen.startsWith("DANH_GIA_") || maQuyen.startsWith("LIEN_HE_")) {
            return "CSKH & Đánh giá";
        }
        if (maQuyen.startsWith("TAI_KHOAN_") || maQuyen.startsWith("VAI_TRO_") || maQuyen.startsWith("PHAN_QUYEN_") || maQuyen.startsWith("BAO_CAO_") || maQuyen.startsWith("NHAT_KY_")) {
            return "Quản trị Hệ thống";
        }
        return "Nghiệp vụ khác";
    }

    private void ghiNhatKy(Long actorId, String loaiSuKien, String doiTuong, String doiTuongId, String ketQua) {
        NhatKyHoatDongEntity nk = new NhatKyHoatDongEntity();
        nk.setActorTaiKhoanId(actorId);
        nk.setLoaiSuKien(loaiSuKien);
        nk.setDoiTuong(doiTuong);
        nk.setDoiTuongId(doiTuongId);
        nk.setKetQua(ketQua);
        nk.setMetadata("{}");
        nhatKyRepository.save(nk);
    }
}
