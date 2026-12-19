package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quan-tri")
public class QuanTriSanPhamController {

    private final DanhMucRepository danhMucRepository;
    private final SanPhamRepository sanPhamRepository;
    private final BienTheSanPhamRepository bienTheRepository;
    private final BienDongTonKhoRepository tonKhoRepository;
    private final NhatKyHoatDongRepository nhatKyRepository;

    public QuanTriSanPhamController(
            DanhMucRepository danhMucRepository,
            SanPhamRepository sanPhamRepository,
            BienTheSanPhamRepository bienTheRepository,
            BienDongTonKhoRepository tonKhoRepository,
            NhatKyHoatDongRepository nhatKyRepository
    ) {
        this.danhMucRepository = danhMucRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.bienTheRepository = bienTheRepository;
        this.tonKhoRepository = tonKhoRepository;
        this.nhatKyRepository = nhatKyRepository;
    }

    public record TaoDanhMucRequest(@NotBlank @Size(max = 150) String ten,
                                   @NotBlank @Size(max = 180) @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*") String slug,
                                   String moTa, @Min(0) Integer thuTu, Boolean dangHoatDong) {
        public TaoDanhMucRequest(String ten, String slug, String moTa, Integer thuTu) {
            this(ten, slug, moTa, thuTu, null);
        }
    }
    public record TaoSanPhamRequest(@NotNull Long danhMucId, @NotBlank @Size(max = 250) String ten,
                                    @NotBlank @Size(max = 280) @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*") String slug,
                                    @Size(max = 500) String moTaNgan, String moTa,
                                    @Pattern(regexp = "CONG_KHAI|AN_NOI_BO") String trangThai) {}
    public record TaoBienTheRequest(@NotNull Long sanPhamId, @NotBlank String sku, @NotBlank String tenBienThe, String quyCach, @NotNull @Min(0) BigDecimal giaBan, @NotNull @Min(0) Integer soLuongTon) {}
    public record DieuChinhTonKhoRequest(@NotNull Long bienTheId, @NotNull Integer soLuongThayDoi, @NotBlank String loaiBienDong, @NotBlank String lyDo) {}

    @GetMapping("/danh-muc")
    @PreAuthorize("hasAnyAuthority('DANH_MUC_XEM', 'SAN_PHAM_XEM')")
    public PhanHoiApi<List<DanhMucEntity>> xemDanhMuc() {
        return PhanHoiApi.thanhCong(danhMucRepository.findByDeletedAtIsNullOrderByThuTuAscIdAsc());
    }

    @PutMapping("/danh-muc/{id}")
    @PreAuthorize("hasAuthority('DANH_MUC_SUA')")
    @Transactional
    public PhanHoiApi<DanhMucEntity> suaDanhMuc(@PathVariable Long id, @Valid @RequestBody TaoDanhMucRequest request,
                                             @AuthenticationPrincipal TaiKhoanPrincipal principal) {
        DanhMucEntity dm = danhMucRepository.findById(id).filter(muc -> muc.getDeletedAt() == null)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục"));
        if (!dm.getSlug().equals(request.slug()) && danhMucRepository.existsBySlug(request.slug())) {
            throw new IllegalArgumentException("Slug danh mục đã tồn tại");
        }
        capNhatDanhMuc(dm, request);
        ghiAudit(principal.getId(), "SUA_DANH_MUC", "danh_muc", id.toString(), "THANH_CONG");
        return PhanHoiApi.thanhCong(dm);
    }

    private void capNhatDanhMuc(DanhMucEntity dm, TaoDanhMucRequest request) {
        dm.setTen(request.ten().trim());
        dm.setSlug(request.slug());
        dm.setMoTa(request.moTa());
        dm.setThuTu(request.thuTu() != null ? request.thuTu() : 0);
        if (request.dangHoatDong() != null) dm.setDangHoatDong(request.dangHoatDong());
        dm.setUpdatedAt(OffsetDateTime.now());
    }

    @PostMapping("/danh-muc")
    @PreAuthorize("hasAuthority('DANH_MUC_TAO')")
    @Transactional
    public ResponseEntity<PhanHoiApi<DanhMucEntity>> taoDanhMuc(
            @Valid @RequestBody TaoDanhMucRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        if (danhMucRepository.existsBySlug(request.slug())) {
            throw new IllegalArgumentException("Slug danh mục đã tồn tại");
        }
        DanhMucEntity dm = new DanhMucEntity();
        capNhatDanhMuc(dm, request);
        DanhMucEntity saved = danhMucRepository.save(dm);

        ghiAudit(principal.getId(), "TAO_DANH_MUC", "danh_muc", saved.getId().toString(), "THANH_CONG");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(saved));
    }

    @GetMapping("/san-pham")
    @PreAuthorize("hasAuthority('SAN_PHAM_XEM')")
    public PhanHoiApi<Page<SanPhamEntity>> xemSanPham(@RequestParam(required = false) Long danhMucId,
                                                     @RequestParam(required = false) String tuKhoa,
                                                     @RequestParam(defaultValue = "0") int trang) {
        PageRequest phanTrang = PageRequest.of(Math.max(0, trang), 25, Sort.by(Sort.Direction.DESC, "id"));
        return PhanHoiApi.thanhCong(sanPhamRepository.timKiemQuanTri(danhMucId, null, tuKhoa, phanTrang));
    }

    @PutMapping("/san-pham/{id}")
    @PreAuthorize("hasAuthority('SAN_PHAM_SUA')")
    @Transactional
    public PhanHoiApi<SanPhamEntity> suaSanPham(@PathVariable Long id, @Valid @RequestBody TaoSanPhamRequest request,
                                              @AuthenticationPrincipal TaiKhoanPrincipal principal) {
        SanPhamEntity sp = sanPhamRepository.findById(id).filter(sanPham -> sanPham.getDeletedAt() == null)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));
        if (!sp.getSlug().equals(request.slug()) && sanPhamRepository.existsBySlug(request.slug())) {
            throw new IllegalArgumentException("Slug sản phẩm đã tồn tại");
        }
        capNhatSanPham(sp, request);
        ghiAudit(principal.getId(), "SUA_SAN_PHAM", "san_pham", id.toString(), "THANH_CONG");
        return PhanHoiApi.thanhCong(sp);
    }

    @GetMapping("/san-pham/{id}/bien-the")
    @PreAuthorize("hasAuthority('SAN_PHAM_XEM')")
    public PhanHoiApi<List<BienTheSanPhamEntity>> xemBienThe(@PathVariable Long id) {
        return PhanHoiApi.thanhCong(bienTheRepository.findBySanPhamIdAndDeletedAtIsNullOrderByGiaBanAsc(id));
    }

    private void capNhatSanPham(SanPhamEntity sp, TaoSanPhamRequest request) {
        danhMucRepository.findById(request.danhMucId()).filter(muc -> muc.getDeletedAt() == null)
                .orElseThrow(() -> new IllegalArgumentException("Danh mục không tồn tại"));
        sp.setDanhMucId(request.danhMucId());
        sp.setTen(request.ten().trim());
        sp.setSlug(request.slug());
        sp.setMoTaNgan(request.moTaNgan());
        sp.setMoTa(request.moTa());
        if (request.trangThai() != null) sp.setTrangThai(request.trangThai());
        sp.setUpdatedAt(OffsetDateTime.now());
    }

    @PostMapping("/san-pham")
    @PreAuthorize("hasAuthority('SAN_PHAM_TAO')")
    @Transactional
    public ResponseEntity<PhanHoiApi<SanPhamEntity>> taoSanPham(
            @Valid @RequestBody TaoSanPhamRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        if (sanPhamRepository.existsBySlug(request.slug())) {
            throw new IllegalArgumentException("Slug sản phẩm đã tồn tại");
        }
        SanPhamEntity sp = new SanPhamEntity();
        capNhatSanPham(sp, request);
        SanPhamEntity saved = sanPhamRepository.save(sp);

        ghiAudit(principal.getId(), "TAO_SAN_PHAM", "san_pham", saved.getId().toString(), "THANH_CONG");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(saved));
    }

    @DeleteMapping("/san-pham/{id}")
    @PreAuthorize("hasAuthority('SAN_PHAM_XOA_MEM')")
    @Transactional
    public ResponseEntity<PhanHoiApi<Map<String, String>>> xoaMemSanPham(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        SanPhamEntity sp = sanPhamRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));

        sp.setDeletedAt(OffsetDateTime.now());
        sanPhamRepository.save(sp);

        ghiAudit(principal.getId(), "XOA_MEM_SAN_PHAM", "san_pham", id.toString(), "THANH_CONG");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(Map.of("thongBao", "Đã ngừng kinh doanh sản phẩm thành công")));
    }
    
    @PostMapping("/bien-the")
    @PreAuthorize("hasAuthority('BIEN_THE_QUAN_LY')")
    @Transactional
    public ResponseEntity<PhanHoiApi<BienTheSanPhamEntity>> taoBienThe(
            @Valid @RequestBody TaoBienTheRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        if (bienTheRepository.existsBySku(request.sku())) {
            throw new IllegalArgumentException("SKU đã tồn tại");
        }
        if (!sanPhamRepository.existsById(request.sanPhamId())) {
            throw new IllegalArgumentException("Sản phẩm không tồn tại");
        }

        BienTheSanPhamEntity bt = new BienTheSanPhamEntity();
        bt.setSanPhamId(request.sanPhamId());
        bt.setSku(request.sku());
        bt.setTenBienThe(request.tenBienThe());
        bt.setQuyCach(request.quyCach());
        bt.setGiaBan(request.giaBan());
        bt.setSoLuongTon(request.soLuongTon());
        bt.setDangKinhDoanh(true);
        BienTheSanPhamEntity saved = bienTheRepository.save(bt);

        ghiAudit(principal.getId(), "TAO_BIEN_THE", "bien_the_san_pham", saved.getId().toString(), "THANH_CONG");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(saved));
    }

    @GetMapping("/ton-kho")
    @PreAuthorize("hasAuthority('TON_KHO_XEM')")
    public ResponseEntity<PhanHoiApi<Page<BienTheSanPhamEntity>>> xemTonKho(
            @RequestParam(required = false, defaultValue = "0") int trang,
            @RequestParam(required = false, defaultValue = "20") int kichThuoc
    ) {
        Page<BienTheSanPhamEntity> page = bienTheRepository.findAll(PageRequest.of(Math.max(0, trang), Math.min(100, Math.max(1, kichThuoc)), Sort.by("id")));
        return ResponseEntity.ok(PhanHoiApi.thanhCong(page));
    }

    @GetMapping("/ton-kho/{bienTheId}/lich-su")
    @PreAuthorize("hasAuthority('TON_KHO_XEM')")
    public ResponseEntity<PhanHoiApi<Page<BienDongKhoDto>>> lichSuTonKho(
            @PathVariable Long bienTheId,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "20") int kichThuoc) {
        var pageable = PageRequest.of(Math.max(0, trang), Math.max(1, Math.min(50, kichThuoc)));
        var lichSu = tonKhoRepository.findByBienTheSanPhamIdOrderByCreatedAtDescIdDesc(bienTheId, pageable)
                .map(bd -> new BienDongKhoDto(bd.getId(), bd.getCreatedAt(), bd.getLoaiBienDong(), bd.getLyDo(),
                        bd.getSoLuongThayDoi(), bd.getTonSau(), bd.getActorTaiKhoanId(),
                        bd.getActor() == null ? null : bd.getActor().getHoTen()));
        return ResponseEntity.ok(PhanHoiApi.thanhCong(lichSu));
    }

    public record BienDongKhoDto(Long id, OffsetDateTime thoiDiem, String loaiBienDong, String lyDo,
                                Integer soLuongThayDoi, Integer tonSau, Long actorId, String actorHoTen) {}

    @PostMapping("/ton-kho/dieu-chinh")
    @PreAuthorize("hasAuthority('TON_KHO_DIEU_CHINH')")
    @Transactional
    public ResponseEntity<PhanHoiApi<BienDongTonKhoEntity>> dieuChinhTonKho(
            @Valid @RequestBody DieuChinhTonKhoRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        if (request.soLuongThayDoi() == 0) {
            throw new IllegalArgumentException("Số lượng thay đổi phải khác 0");
        }

        // Khóa bi quan biến thể (DB-T01)
        BienTheSanPhamEntity bt = bienTheRepository.findByIdWithLock(request.bienTheId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy biến thể"));

        int tonTruoc = bt.getSoLuongTon();
        int tonSau = tonTruoc + request.soLuongThayDoi();

        if (tonSau < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho sau điều chỉnh không thể âm (Tồn hiện tại: " + tonTruoc + ")");
        }

        bt.setSoLuongTon(tonSau);
        bt.setUpdatedAt(OffsetDateTime.now());
        bienTheRepository.save(bt);

        // Ghi sổ cái biến động kho
        BienDongTonKhoEntity bd = new BienDongTonKhoEntity();
        bd.setBienTheSanPhamId(bt.getId());
        bd.setLoaiBienDong(request.loaiBienDong());
        bd.setSoLuongThayDoi(request.soLuongThayDoi());
        bd.setTonTruoc(tonTruoc);
        bd.setTonSau(tonSau);
        bd.setKhoaIdempotency(UUID.randomUUID().toString());
        bd.setLyDo(request.lyDo());
        bd.setActorTaiKhoanId(principal.getId());
        BienDongTonKhoEntity saved = tonKhoRepository.save(bd);

        ghiAudit(principal.getId(), "DIEU_CHINH_TON_KHO", "bien_dong_ton_kho", saved.getId().toString(), "THANH_CONG");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(saved));
    }
    @PostMapping("/bien-the")
    @PreAuthorize("hasAuthority('BIEN_THE_QUAN_LY')")
    @Transactional
    public ResponseEntity<PhanHoiApi<BienTheSanPhamEntity>> taoBienThe(
            @Valid @RequestBody TaoBienTheRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        if (bienTheRepository.existsBySku(request.sku())) {
            throw new IllegalArgumentException("SKU đã tồn tại");
        }
        if (!sanPhamRepository.existsById(request.sanPhamId())) {
            throw new IllegalArgumentException("Sản phẩm không tồn tại");
        }

        BienTheSanPhamEntity bt = new BienTheSanPhamEntity();
        bt.setSanPhamId(request.sanPhamId());
        bt.setSku(request.sku());
        bt.setTenBienThe(request.tenBienThe());
        bt.setQuyCach(request.quyCach());
        bt.setGiaBan(request.giaBan());
        bt.setSoLuongTon(request.soLuongTon());
        bt.setDangKinhDoanh(true);
        BienTheSanPhamEntity saved = bienTheRepository.save(bt);

        ghiAudit(principal.getId(), "TAO_BIEN_THE", "bien_the_san_pham", saved.getId().toString(), "THANH_CONG");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(saved));
    }

    @GetMapping("/ton-kho")
    @PreAuthorize("hasAuthority('TON_KHO_XEM')")
    public ResponseEntity<PhanHoiApi<Page<BienTheSanPhamEntity>>> xemTonKho(
            @RequestParam(required = false, defaultValue = "0") int trang,
            @RequestParam(required = false, defaultValue = "20") int kichThuoc
    ) {
        Page<BienTheSanPhamEntity> page = bienTheRepository.findAll(PageRequest.of(Math.max(0, trang), Math.min(100, Math.max(1, kichThuoc)), Sort.by("id")));
        return ResponseEntity.ok(PhanHoiApi.thanhCong(page));
    }

    @GetMapping("/ton-kho/{bienTheId}/lich-su")
    @PreAuthorize("hasAuthority('TON_KHO_XEM')")
    public ResponseEntity<PhanHoiApi<Page<BienDongKhoDto>>> lichSuTonKho(
            @PathVariable Long bienTheId,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "20") int kichThuoc) {
        var pageable = PageRequest.of(Math.max(0, trang), Math.max(1, Math.min(50, kichThuoc)));
        var lichSu = tonKhoRepository.findByBienTheSanPhamIdOrderByCreatedAtDescIdDesc(bienTheId, pageable)
                .map(bd -> new BienDongKhoDto(bd.getId(), bd.getCreatedAt(), bd.getLoaiBienDong(), bd.getLyDo(),
                        bd.getSoLuongThayDoi(), bd.getTonSau(), bd.getActorTaiKhoanId(),
                        bd.getActor() == null ? null : bd.getActor().getHoTen()));
        return ResponseEntity.ok(PhanHoiApi.thanhCong(lichSu));
    }

    public record BienDongKhoDto(Long id, OffsetDateTime thoiDiem, String loaiBienDong, String lyDo,
                                Integer soLuongThayDoi, Integer tonSau, Long actorId, String actorHoTen) {}

    @PostMapping("/ton-kho/dieu-chinh")
    @PreAuthorize("hasAuthority('TON_KHO_DIEU_CHINH')")
    @Transactional
    public ResponseEntity<PhanHoiApi<BienDongTonKhoEntity>> dieuChinhTonKho(
            @Valid @RequestBody DieuChinhTonKhoRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        if (request.soLuongThayDoi() == 0) {
            throw new IllegalArgumentException("Số lượng thay đổi phải khác 0");
        }

        // Khóa bi quan biến thể (DB-T01)
        BienTheSanPhamEntity bt = bienTheRepository.findByIdWithLock(request.bienTheId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy biến thể"));

        int tonTruoc = bt.getSoLuongTon();
        int tonSau = tonTruoc + request.soLuongThayDoi();

        if (tonSau < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho sau điều chỉnh không thể âm (Tồn hiện tại: " + tonTruoc + ")");
        }

        bt.setSoLuongTon(tonSau);
        bt.setUpdatedAt(OffsetDateTime.now());
        bienTheRepository.save(bt);

        // Ghi sổ cái biến động kho
        BienDongTonKhoEntity bd = new BienDongTonKhoEntity();
        bd.setBienTheSanPhamId(bt.getId());
        bd.setLoaiBienDong(request.loaiBienDong());
        bd.setSoLuongThayDoi(request.soLuongThayDoi());
        bd.setTonTruoc(tonTruoc);
        bd.setTonSau(tonSau);
        bd.setKhoaIdempotency(UUID.randomUUID().toString());
        bd.setLyDo(request.lyDo());
        bd.setActorTaiKhoanId(principal.getId());
        BienDongTonKhoEntity saved = tonKhoRepository.save(bd);

        ghiAudit(principal.getId(), "DIEU_CHINH_TON_KHO", "bien_dong_ton_kho", saved.getId().toString(), "THANH_CONG");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(saved));
    }

    private void ghiAudit(Long actorId, String loaiSuKien, String doiTuong, String doiTuongId, String ketQua) {
        try {
            NhatKyHoatDongEntity nk = new NhatKyHoatDongEntity();
            nk.setActorTaiKhoanId(actorId);
            nk.setLoaiSuKien(loaiSuKien);
            nk.setDoiTuong(doiTuong);
            nk.setDoiTuongId(doiTuongId);
            nk.setKetQua(ketQua);
            nk.setMetadata("{}");
            nhatKyRepository.save(nk);
        } catch (Exception ignored) {}
    }
}
