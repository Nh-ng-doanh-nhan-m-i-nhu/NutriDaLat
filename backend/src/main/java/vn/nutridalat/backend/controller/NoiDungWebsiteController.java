package vn.nutridalat.backend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.KhongTimThayException;
import vn.nutridalat.backend.common.KiemTraDuLieuAnToan;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1")
public class NoiDungWebsiteController {

    private static final Set<String> TRANG_THAI_BAI_VIET = Set.of("BAN_NHAP", "XUAT_BAN", "AN");

    private final BannerRepository bannerRepository;
    private final BaiVietRepository baiVietRepository;
    private final CauHinhTrangChuRepository trangChuRepository;
    private final NhatKyHoatDongRepository auditRepository;
    private final ObjectMapper objectMapper;

    public NoiDungWebsiteController(
            BannerRepository bannerRepository,
            BaiVietRepository baiVietRepository,
            CauHinhTrangChuRepository trangChuRepository,
            NhatKyHoatDongRepository auditRepository,
            ObjectMapper objectMapper
    ) {
        this.bannerRepository = bannerRepository;
        this.baiVietRepository = baiVietRepository;
        this.trangChuRepository = trangChuRepository;
        this.auditRepository = auditRepository;
        this.objectMapper = objectMapper;
    }

    public record BannerRequest(
            Long id,
            @NotBlank(message = "Vui lòng nhập tên banner") @Size(max = 180) String ten,
            @NotBlank(message = "Vui lòng nhập đường dẫn ảnh") @Size(max = 1500) String imageKey,
            @Size(max = 250) String altText,
            @Size(max = 1500) String linkUrl,
            @NotNull @Min(0) Integer thuTu,
            @NotNull Boolean dangHoatDong,
            OffsetDateTime hienTu,
            OffsetDateTime hienDen
    ) {
        public BannerRequest(Long id, String ten, String imageKey, String altText, String linkUrl,
                             Integer thuTu, Boolean dangHoatDong) {
            this(id, ten, imageKey, altText, linkUrl, thuTu, dangHoatDong, null, null);
        }
    }

    public record BannerDto(
            Long id,
            String ten,
            String imageKey,
            String altText,
            String linkUrl,
            Integer thuTu,
            OffsetDateTime hienTu,
            OffsetDateTime hienDen,
            Boolean dangHoatDong,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        static BannerDto tu(BannerEntity banner) {
            return new BannerDto(
                    banner.getId(),
                    banner.getTen(),
                    banner.getImageKey(),
                    banner.getAltText(),
                    banner.getLinkUrl(),
                    banner.getThuTu(),
                    banner.getHienTu(),
                    banner.getHienDen(),
                    banner.getDangHoatDong(),
                    banner.getCreatedAt(),
                    banner.getUpdatedAt()
            );
        }
    }

    public record BannerCongKhaiDto(
            Long id,
            String ten,
            String imageKey,
            String altText,
            String linkUrl,
            Integer thuTu
    ) {
        static BannerCongKhaiDto tu(BannerEntity banner) {
            return new BannerCongKhaiDto(
                    banner.getId(),
                    banner.getTen(),
                    banner.getImageKey(),
                    banner.getAltText(),
                    banner.getLinkUrl(),
                    banner.getThuTu()
            );
        }
    }

    public record CapNhatTrangThaiBannerRequest(
            @NotNull(message = "Vui lòng chỉ định trạng thái hiển thị banner") Boolean dangHoatDong
    ) {}

    public record BaiVietRequest(
            Long id,
            @NotBlank(message = "Vui lòng nhập tiêu đề bài viết") @Size(max = 250) String tieuDe,
            @NotBlank(message = "Vui lòng nhập đường dẫn slug")
            @Size(max = 280)
            @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*", message = "Slug chỉ gồm chữ thường không dấu, số và dấu gạch ngang")
            String slug,
            @Size(max = 500) String moTaNgan,
            @NotBlank(message = "Vui lòng nhập nội dung bài viết") @Size(max = 30000) String noiDung,
            @Size(max = 1500) String anhDaiDienKey,
            @NotBlank @Pattern(regexp = "BAN_NHAP|XUAT_BAN|AN", message = "Trạng thái bài viết không hợp lệ") String trangThai
    ) {}

    public record CapNhatTrangThaiBaiVietRequest(
            @NotBlank(message = "Vui lòng chọn trạng thái bài viết")
            @Pattern(regexp = "BAN_NHAP|XUAT_BAN|AN", message = "Trạng thái bài viết phải là BAN_NHAP, XUAT_BAN hoặc AN")
            String trangThai
    ) {}

    public record BaiVietDto(
            Long id,
            String tieuDe,
            String slug,
            String moTaNgan,
            String noiDung,
            String anhDaiDienKey,
            String trangThai,
            OffsetDateTime publishedAt
    ) {
        static BaiVietDto tu(BaiVietEntity bai) {
            return new BaiVietDto(
                    bai.getId(),
                    bai.getTieuDe(),
                    bai.getSlug(),
                    bai.getMoTaNgan(),
                    bai.getNoiDung(),
                    bai.getAnhDaiDienKey(),
                    bai.getTrangThai(),
                    bai.getPublishedAt()
            );
        }
    }

    public record TrangChuRequest(
            @NotBlank(message = "Vui lòng nhập tiêu đề") @Size(max = 70) String tieuDe,
            @NotBlank(message = "Vui lòng nhập tiêu đề phụ") @Size(max = 80) String tieuDePhu,
            @NotBlank(message = "Vui lòng nhập mô tả") @Size(max = 350) String moTa
    ) {}

    public record CauHinhTrangChuDto(
            String maCauHinh,
            Integer version,
            Object duLieu,
            OffsetDateTime updatedAt
    ) {}

    // =========================================================================
    // 1. BANNER (FR-038)
    // =========================================================================

    @GetMapping("/cong-khai/noi-dung/banner")
    public PhanHoiApi<List<BannerCongKhaiDto>> bannerCongKhai() {
        OffsetDateTime hienTai = OffsetDateTime.now();
        List<BannerCongKhaiDto> ketQua = bannerRepository.findByDangHoatDongTrueOrderByThuTuAsc().stream()
                .filter(b -> (b.getHienTu() == null || !b.getHienTu().isAfter(hienTai))
                        && (b.getHienDen() == null || b.getHienDen().isAfter(hienTai)))
                .map(BannerCongKhaiDto::tu)
                .toList();
        return PhanHoiApi.thanhCong(ketQua);
    }

    @GetMapping("/quan-tri/noi-dung/banner")
    @PreAuthorize("hasAuthority('BANNER_QUAN_LY')")
    public PhanHoiApi<List<BannerDto>> danhSachBanner() {
        return PhanHoiApi.thanhCong(
                bannerRepository.findAllByOrderByThuTuAsc().stream()
                        .map(BannerDto::tu)
                        .toList()
        );
    }

    @PostMapping("/quan-tri/noi-dung/banner")
    @PreAuthorize("hasAuthority('BANNER_QUAN_LY')")
    @Transactional
    public PhanHoiApi<BannerDto> luuBanner(
            @Valid @RequestBody BannerRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung
    ) {
        return PhanHoiApi.thanhCong(luuHoacCapNhatBanner(request.id(), request, nguoiDung));
    }

    @PutMapping("/quan-tri/noi-dung/banner/{id}")
    @PreAuthorize("hasAuthority('BANNER_QUAN_LY')")
    @Transactional
    public PhanHoiApi<BannerDto> capNhatBanner(
            @PathVariable Long id,
            @Valid @RequestBody BannerRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung
    ) {
        return PhanHoiApi.thanhCong(luuHoacCapNhatBanner(id, request, nguoiDung));
    }

    @PatchMapping("/quan-tri/noi-dung/banner/{id}/trang-thai")
    @PreAuthorize("hasAuthority('BANNER_QUAN_LY')")
    @Transactional
    public PhanHoiApi<BannerDto> capNhatTrangThaiBanner(
            @PathVariable Long id,
            @Valid @RequestBody CapNhatTrangThaiBannerRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung
    ) {
        BannerEntity banner = bannerRepository.findById(id)
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy banner."));
        banner.setDangHoatDong(request.dangHoatDong());
        banner.setUpdatedBy(nguoiDung.getId());
        banner.setUpdatedAt(OffsetDateTime.now());
        bannerRepository.save(banner);
        ghiNhatKy(
                nguoiDung,
                Boolean.TRUE.equals(request.dangHoatDong()) ? "HIEN_BANNER" : "AN_BANNER",
                "banner",
                banner.getId()
        );
        return PhanHoiApi.thanhCong(BannerDto.tu(banner), "Đã cập nhật trạng thái banner.");
    }

    private BannerDto luuHoacCapNhatBanner(Long bannerId, BannerRequest request, TaiKhoanPrincipal nguoiDung) {
        if (request.hienTu() != null && request.hienDen() != null && !request.hienDen().isAfter(request.hienTu())) {
            throw new IllegalArgumentException("Thời gian kết thúc hiển thị banner phải sau thời gian bắt đầu.");
        }

        String ten = KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.ten(), "Tên banner");
        String altText = KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.altText(), "Mô tả ảnh banner");
        String imageKey = KiemTraDuLieuAnToan.kiemTraDuongDanAnToan(request.imageKey());
        if (imageKey == null) {
            throw new IllegalArgumentException("Vui lòng nhập đường dẫn ảnh banner hợp lệ.");
        }
        String linkUrl = KiemTraDuLieuAnToan.kiemTraDuongDanAnToan(request.linkUrl());

        BannerEntity banner = bannerId == null
                ? new BannerEntity()
                : bannerRepository.findById(bannerId)
                        .orElseThrow(() -> new KhongTimThayException("Không tìm thấy banner."));

        banner.setTen(ten);
        banner.setImageKey(imageKey);
        banner.setAltText(altText);
        banner.setLinkUrl(linkUrl);
        banner.setThuTu(request.thuTu());
        banner.setHienTu(request.hienTu());
        banner.setHienDen(request.hienDen());
        banner.setDangHoatDong(request.dangHoatDong());
        banner.setUpdatedBy(nguoiDung.getId());
        banner.setUpdatedAt(OffsetDateTime.now());
        bannerRepository.save(banner);

        ghiNhatKy(
                nguoiDung,
                bannerId == null ? "TAO_BANNER" : "CAP_NHAT_BANNER",
                "banner",
                banner.getId()
        );
        return BannerDto.tu(banner);
    }

    // =========================================================================
    // 2. BÀI VIẾT (FR-037)
    // =========================================================================

    @GetMapping("/cong-khai/noi-dung/bai-viet")
    public PhanHoiApi<Page<BaiVietDto>> baiVietCongKhai(
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "25") int kichThuoc
    ) {
        int trangHopLe = Math.max(0, trang);
        int kichThuocHopLe = Math.min(50, Math.max(1, kichThuoc));
        return PhanHoiApi.thanhCong(
                baiVietRepository.timBaiVietCongKhai(OffsetDateTime.now(), PageRequest.of(trangHopLe, kichThuocHopLe))
                        .map(BaiVietDto::tu)
        );
    }

    @GetMapping("/cong-khai/noi-dung/bai-viet/{slug}")
    public PhanHoiApi<BaiVietDto> chiTietBaiVietCongKhai(@PathVariable String slug) {
        BaiVietEntity bai = baiVietRepository.timChiTietCongKhaiTheoSlug(slug, OffsetDateTime.now())
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy bài viết."));
        return PhanHoiApi.thanhCong(BaiVietDto.tu(bai));
    }

    @GetMapping("/quan-tri/noi-dung/bai-viet")
    @PreAuthorize("hasAuthority('BAI_VIET_QUAN_LY')")
    public PhanHoiApi<Page<BaiVietDto>> danhSachBaiViet(
            @RequestParam(required = false) String trangThai,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "25") int kichThuoc
    ) {
        int trangHopLe = Math.max(0, trang);
        int kichThuocHopLe = Math.min(50, Math.max(1, kichThuoc));
        PageRequest pageable = PageRequest.of(trangHopLe, kichThuocHopLe);

        if (trangThai != null && !trangThai.isBlank()) {
            String trangThaiChuan = trangThai.trim();
            if (!TRANG_THAI_BAI_VIET.contains(trangThaiChuan)) {
                throw new IllegalArgumentException("Trạng thái bài viết không hợp lệ.");
            }
            return PhanHoiApi.thanhCong(
                    baiVietRepository.findByTrangThaiOrderByCreatedAtDesc(trangThaiChuan, pageable)
                            .map(BaiVietDto::tu)
            );
        }

        return PhanHoiApi.thanhCong(
                baiVietRepository.findAllByOrderByCreatedAtDesc(pageable).map(BaiVietDto::tu)
        );
    }

    @PostMapping("/quan-tri/noi-dung/bai-viet")
    @PreAuthorize("hasAuthority('BAI_VIET_QUAN_LY')")
    @Transactional
    public PhanHoiApi<BaiVietDto> luuBaiViet(
            @Valid @RequestBody BaiVietRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung
    ) {
        return PhanHoiApi.thanhCong(luuHoacCapNhatBaiViet(request.id(), request, nguoiDung));
    }

    @PutMapping("/quan-tri/noi-dung/bai-viet/{id}")
    @PreAuthorize("hasAuthority('BAI_VIET_QUAN_LY')")
    @Transactional
    public PhanHoiApi<BaiVietDto> capNhatBaiViet(
            @PathVariable Long id,
            @Valid @RequestBody BaiVietRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung
    ) {
        return PhanHoiApi.thanhCong(luuHoacCapNhatBaiViet(id, request, nguoiDung));
    }

    @PatchMapping("/quan-tri/noi-dung/bai-viet/{id}/trang-thai")
    @PreAuthorize("hasAuthority('BAI_VIET_QUAN_LY')")
    @Transactional
    public PhanHoiApi<BaiVietDto> capNhatTrangThaiBaiViet(
            @PathVariable Long id,
            @Valid @RequestBody CapNhatTrangThaiBaiVietRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung
    ) {
        BaiVietEntity bai = baiVietRepository.findById(id)
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy bài viết."));

        OffsetDateTime hienTai = OffsetDateTime.now();
        String trangThaiCu = bai.getTrangThai();
        String trangThaiMoi = request.trangThai().trim();
        if ("XUAT_BAN".equals(trangThaiMoi) && !"XUAT_BAN".equals(trangThaiCu)) {
            bai.setPublishedAt(hienTai.truncatedTo(java.time.temporal.ChronoUnit.MICROS));
        }
        bai.setTrangThai(trangThaiMoi);
        bai.setUpdatedAt(hienTai);
        baiVietRepository.save(bai);

        String suKien = switch (trangThaiMoi) {
            case "XUAT_BAN" -> "XUAT_BAN_BAI_VIET";
            case "AN" -> "AN_BAI_VIET";
            default -> "CHUYEN_NHAP_BAI_VIET";
        };
        ghiNhatKy(nguoiDung, suKien, "bai_viet", bai.getId());
        return PhanHoiApi.thanhCong(BaiVietDto.tu(bai), "Đã cập nhật trạng thái bài viết.");
    }

    private BaiVietDto luuHoacCapNhatBaiViet(Long baiId, BaiVietRequest request, TaiKhoanPrincipal nguoiDung) {
        String tieuDe = KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.tieuDe(), "Tiêu đề bài viết");
        String moTaNgan = KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.moTaNgan(), "Tóm tắt bài viết");
        String noiDung = KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.noiDung(), "Nội dung bài viết");
        String anhDaiDienKey = KiemTraDuLieuAnToan.kiemTraDuongDanAnToan(request.anhDaiDienKey());
        String slug = request.slug().trim();

        BaiVietEntity bai = baiId == null
                ? new BaiVietEntity()
                : baiVietRepository.findById(baiId)
                        .orElseThrow(() -> new KhongTimThayException("Không tìm thấy bài viết."));

        if (baiVietRepository.findBySlug(slug).filter(khac -> !khac.getId().equals(baiId)).isPresent()) {
            throw new IllegalArgumentException("Đường dẫn bài viết đã tồn tại.");
        }

        if (baiId == null) {
            bai.setTacGiaId(nguoiDung.getId());
        }
        bai.setTieuDe(tieuDe);
        bai.setSlug(slug);
        bai.setMoTaNgan(moTaNgan);
        bai.setNoiDung(noiDung);
        bai.setAnhDaiDienKey(anhDaiDienKey);

        OffsetDateTime hienTai = OffsetDateTime.now();
        if ("XUAT_BAN".equals(request.trangThai()) && !"XUAT_BAN".equals(bai.getTrangThai())) {
            bai.setPublishedAt(hienTai.truncatedTo(java.time.temporal.ChronoUnit.MICROS));
        }
        bai.setTrangThai(request.trangThai());
        bai.setUpdatedAt(hienTai);
        baiVietRepository.save(bai);

        ghiNhatKy(
                nguoiDung,
                baiId == null ? "TAO_BAI_VIET" : "CAP_NHAT_BAI_VIET",
                "bai_viet",
                bai.getId()
        );
        return BaiVietDto.tu(bai);
    }

    // =========================================================================
    // 3. NỘI DUNG TRANG CHỦ (FR-039 - CHỈ ADMIN)
    // =========================================================================

    @GetMapping("/quan-tri/noi-dung/trang-chu")
    @PreAuthorize("hasAuthority('TRANG_CHU_QUAN_LY')")
    public PhanHoiApi<CauHinhTrangChuDto> xemCauHinhTrangChu() {
        String maCauHinh = "TRANG_CHU_CHINH";
        return PhanHoiApi.thanhCong(
                trangChuRepository.findByMaCauHinh(maCauHinh)
                        .map(c -> {
                            Object parsed;
                            try {
                                parsed = objectMapper.readValue(c.getDuLieu(), Object.class);
                            } catch (Exception e) {
                                parsed = Collections.emptyMap();
                            }
                            return new CauHinhTrangChuDto(c.getMaCauHinh(), c.getVersion(), parsed, c.getUpdatedAt());
                        })
                        .orElseGet(() -> new CauHinhTrangChuDto(maCauHinh, 1, Collections.emptyMap(), null))
        );
    }

    @PutMapping("/quan-tri/noi-dung/trang-chu")
    @PreAuthorize("hasAuthority('TRANG_CHU_QUAN_LY')")
    @Transactional
    public PhanHoiApi<TrangChuRequest> luuTrangChu(
            @Valid @RequestBody TrangChuRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung
    ) throws JsonProcessingException {
        TrangChuRequest duLieuAnToan = new TrangChuRequest(
                KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.tieuDe(), "Tiêu đề trang chủ"),
                KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.tieuDePhu(), "Tiêu đề phụ trang chủ"),
                KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.moTa(), "Mô tả trang chủ")
        );

        String maCauHinh = "TRANG_CHU_CHINH";
        CauHinhTrangChuEntity cauHinh = trangChuRepository.findByMaCauHinh(maCauHinh)
                .orElseGet(CauHinhTrangChuEntity::new);
        ObjectNode duLieu = objectMapper.createObjectNode();
        if (cauHinh.getDuLieu() != null && objectMapper.readTree(cauHinh.getDuLieu()) instanceof ObjectNode cu) {
            duLieu = cu;
        }
        duLieu.set("bannerChinh", objectMapper.valueToTree(duLieuAnToan));
        cauHinh.setMaCauHinh(maCauHinh);
        cauHinh.setDuLieu(objectMapper.writeValueAsString(duLieu));
        if (cauHinh.getId() != null) {
            cauHinh.setVersion(cauHinh.getVersion() + 1);
        }
        cauHinh.setUpdatedBy(nguoiDung.getId());
        cauHinh.setUpdatedAt(OffsetDateTime.now());
        trangChuRepository.save(cauHinh);

        ghiNhatKy(nguoiDung, "CAP_NHAT_TRANG_CHU", "cau_hinh_trang_chu", cauHinh.getId());
        return PhanHoiApi.thanhCong(duLieuAnToan);
    }

    private void ghiNhatKy(TaiKhoanPrincipal nguoiDung, String loaiSuKien, String doiTuong, Long id) {
        NhatKyHoatDongEntity audit = new NhatKyHoatDongEntity();
        audit.setActorTaiKhoanId(nguoiDung.getId());
        audit.setLoaiSuKien(loaiSuKien);
        audit.setDoiTuong(doiTuong);
        audit.setDoiTuongId(id != null ? id.toString() : null);
        audit.setKetQua("THANH_CONG");
        audit.setMetadata("{}");
        auditRepository.save(audit);
    }
}
