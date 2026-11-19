package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    public record TaoDanhMucRequest(@NotBlank String ten, @NotBlank String slug, String moTa, Integer thuTu) {}
    public record TaoSanPhamRequest(@NotNull Long danhMucId, @NotBlank String ten, @NotBlank String slug, String moTaNgan, String moTa, String trangThai) {}
    public record TaoBienTheRequest(@NotNull Long sanPhamId, @NotBlank String sku, @NotBlank String tenBienThe, String quyCach, @NotNull @Min(0) BigDecimal giaBan, @NotNull @Min(0) Integer soLuongTon) {}
    public record DieuChinhTonKhoRequest(@NotNull Long bienTheId, @NotNull Integer soLuongThayDoi, @NotBlank String loaiBienDong, @NotBlank String lyDo) {}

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
        dm.setTen(request.ten());
        dm.setSlug(request.slug());
        dm.setMoTa(request.moTa());
        dm.setThuTu(request.thuTu() != null ? request.thuTu() : 0);
        DanhMucEntity saved = danhMucRepository.save(dm);

        ghiAudit(principal.getId(), "TAO_DANH_MUC", "danh_muc", saved.getId().toString(), "THANH_CONG");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(saved));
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
        if (!danhMucRepository.existsById(request.danhMucId())) {
            throw new IllegalArgumentException("Danh mục không tồn tại");
        }

        SanPhamEntity sp = new SanPhamEntity();
        sp.setDanhMucId(request.danhMucId());
        sp.setTen(request.ten());
        sp.setSlug(request.slug());
        sp.setMoTaNgan(request.moTaNgan());
        sp.setMoTa(request.moTa());
        sp.setTrangThai(request.trangThai() != null ? request.trangThai() : "CONG_KHAI");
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
        Page<BienTheSanPhamEntity> page = bienTheRepository.findAll(PageRequest.of(trang, kichThuoc));
        return ResponseEntity.ok(PhanHoiApi.thanhCong(page));
    }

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
