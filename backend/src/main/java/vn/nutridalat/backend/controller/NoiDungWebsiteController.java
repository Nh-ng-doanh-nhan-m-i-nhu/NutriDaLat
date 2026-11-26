package vn.nutridalat.backend.controller;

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
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class NoiDungWebsiteController {
    private final BannerRepository bannerRepository;
    private final BaiVietRepository baiVietRepository;
    private final CauHinhTrangChuRepository trangChuRepository;
    private final NhatKyHoatDongRepository auditRepository;
    private final ObjectMapper objectMapper;

    public NoiDungWebsiteController(BannerRepository bannerRepository, BaiVietRepository baiVietRepository,
                                    CauHinhTrangChuRepository trangChuRepository, NhatKyHoatDongRepository auditRepository,
                                    ObjectMapper objectMapper) {
        this.bannerRepository = bannerRepository;
        this.baiVietRepository = baiVietRepository;
        this.trangChuRepository = trangChuRepository;
        this.auditRepository = auditRepository;
        this.objectMapper = objectMapper;
    }

    public record BannerRequest(Long id, @NotBlank @Size(max = 180) String ten,
                                @NotBlank @Size(max = 1500) String imageKey, @Size(max = 250) String altText,
                                @Size(max = 1500) String linkUrl, @NotNull @Min(0) Integer thuTu,
                                @NotNull Boolean dangHoatDong) {}

    public record BaiVietRequest(Long id, @NotBlank @Size(max = 250) String tieuDe,
                                @NotBlank @Size(max = 280) @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*") String slug,
                                @Size(max = 500) String moTaNgan, @NotBlank @Size(max = 30000) String noiDung,
                                @Size(max = 1500) String anhDaiDienKey,
                                @NotBlank @Pattern(regexp = "BAN_NHAP|XUAT_BAN|AN") String trangThai) {}

    public record BaiVietDto(Long id, String tieuDe, String slug, String moTaNgan, String noiDung,
                            String anhDaiDienKey, String trangThai, OffsetDateTime publishedAt) {
        static BaiVietDto tu(BaiVietEntity bai) {
            return new BaiVietDto(bai.getId(), bai.getTieuDe(), bai.getSlug(), bai.getMoTaNgan(), bai.getNoiDung(),
                    bai.getAnhDaiDienKey(), bai.getTrangThai(), bai.getPublishedAt());
        }
    }

    public record TrangChuRequest(@NotBlank @Size(max = 70) String tieuDe, @NotBlank @Size(max = 80) String tieuDePhu,
                                  @NotBlank @Size(max = 350) String moTa) {}

    @GetMapping("/quan-tri/noi-dung/banner")
    @PreAuthorize("hasAuthority('BANNER_QUAN_LY')")
    public PhanHoiApi<List<BannerEntity>> danhSachBanner() {
        return PhanHoiApi.thanhCong(bannerRepository.findAllByOrderByThuTuAsc());
    }

    @PostMapping("/quan-tri/noi-dung/banner")
    @PreAuthorize("hasAuthority('BANNER_QUAN_LY')")
    @Transactional
    public PhanHoiApi<BannerEntity> luuBanner(@Valid @RequestBody BannerRequest request,
                                             @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung) {
        BannerEntity banner = request.id() == null ? new BannerEntity() : bannerRepository.findById(request.id())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy banner"));
        banner.setTen(request.ten().trim());
        banner.setImageKey(duongDanHopLe(request.imageKey()));
        banner.setAltText(request.altText());
        banner.setLinkUrl(duongDanHopLe(request.linkUrl()));
        banner.setThuTu(request.thuTu());
        banner.setDangHoatDong(request.dangHoatDong());
        banner.setUpdatedBy(nguoiDung.getId());
        banner.setUpdatedAt(OffsetDateTime.now());
        bannerRepository.save(banner);
        ghiNhatKy(nguoiDung, "banner", banner.getId());
        return PhanHoiApi.thanhCong(banner);
    }

    @GetMapping("/quan-tri/noi-dung/bai-viet")
    @PreAuthorize("hasAuthority('BAI_VIET_QUAN_LY')")
    public PhanHoiApi<Page<BaiVietDto>> danhSachBaiViet(@RequestParam(defaultValue = "0") int trang) {
        return PhanHoiApi.thanhCong(baiVietRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(0, trang), 25))
                .map(BaiVietDto::tu));
    }

    @PostMapping("/quan-tri/noi-dung/bai-viet")
    @PreAuthorize("hasAuthority('BAI_VIET_QUAN_LY')")
    @Transactional
    public PhanHoiApi<BaiVietDto> luuBaiViet(@Valid @RequestBody BaiVietRequest request,
                                           @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung) {
        BaiVietEntity bai = request.id() == null ? new BaiVietEntity() : baiVietRepository.findById(request.id())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bài viết"));
        if (baiVietRepository.findBySlug(request.slug()).filter(khac -> !khac.getId().equals(request.id())).isPresent()) {
            throw new IllegalArgumentException("Đường dẫn bài viết đã tồn tại");
        }
        if (request.id() == null) bai.setTacGiaId(nguoiDung.getId());
        bai.setTieuDe(request.tieuDe().trim());
        bai.setSlug(request.slug());
        bai.setMoTaNgan(request.moTaNgan());
        bai.setNoiDung(request.noiDung());
        bai.setAnhDaiDienKey(duongDanHopLe(request.anhDaiDienKey()));
        OffsetDateTime hienTai = OffsetDateTime.now();
        if ("XUAT_BAN".equals(request.trangThai()) && !"XUAT_BAN".equals(bai.getTrangThai())) bai.setPublishedAt(hienTai);
        bai.setTrangThai(request.trangThai());
        bai.setUpdatedAt(hienTai);
        baiVietRepository.save(bai);
        ghiNhatKy(nguoiDung, "bai_viet", bai.getId());
        return PhanHoiApi.thanhCong(BaiVietDto.tu(bai));
    }

    @GetMapping("/cong-khai/noi-dung/bai-viet")
    public PhanHoiApi<Page<BaiVietDto>> baiVietCongKhai(@RequestParam(defaultValue = "0") int trang) {
        return PhanHoiApi.thanhCong(baiVietRepository.findByTrangThaiOrderByPublishedAtDesc("XUAT_BAN",
                PageRequest.of(Math.max(0, trang), 25)).map(BaiVietDto::tu));
    }

    @PutMapping("/quan-tri/noi-dung/trang-chu")
    @PreAuthorize("hasAuthority('TRANG_CHU_QUAN_LY')")
    @Transactional
    public PhanHoiApi<TrangChuRequest> luuTrangChu(@Valid @RequestBody TrangChuRequest request,
                                                  @AuthenticationPrincipal TaiKhoanPrincipal nguoiDung) throws com.fasterxml.jackson.core.JsonProcessingException {
        String maCauHinh = "TRANG_CHU_CHINH";
        CauHinhTrangChuEntity cauHinh = trangChuRepository.findByMaCauHinh(maCauHinh).orElseGet(CauHinhTrangChuEntity::new);
        ObjectNode duLieu = objectMapper.createObjectNode();
        if (cauHinh.getDuLieu() != null && objectMapper.readTree(cauHinh.getDuLieu()) instanceof ObjectNode cu) {
            duLieu = cu;
        }
        duLieu.set("bannerChinh", objectMapper.valueToTree(request));
        cauHinh.setMaCauHinh(maCauHinh);
        cauHinh.setDuLieu(objectMapper.writeValueAsString(duLieu));
        if (cauHinh.getId() != null) cauHinh.setVersion(cauHinh.getVersion() + 1);
        cauHinh.setUpdatedBy(nguoiDung.getId());
        cauHinh.setUpdatedAt(OffsetDateTime.now());
        trangChuRepository.save(cauHinh);
        ghiNhatKy(nguoiDung, "cau_hinh_trang_chu", cauHinh.getId());
        return PhanHoiApi.thanhCong(request);
    }

    private String duongDanHopLe(String duongDan) {
        if (duongDan == null || duongDan.isBlank()) return null;
        String giaTri = duongDan.trim();
        URI uri = URI.create(giaTri);
        if (giaTri.startsWith("/") && !giaTri.startsWith("//") && uri.getRawAuthority() == null) return giaTri;
        if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null) return giaTri;
        throw new IllegalArgumentException("Dùng đường dẫn nội bộ bắt đầu bằng / hoặc địa chỉ HTTPS hợp lệ");
    }

    private void ghiNhatKy(TaiKhoanPrincipal nguoiDung, String doiTuong, Long id) {
        NhatKyHoatDongEntity audit = new NhatKyHoatDongEntity();
        audit.setActorTaiKhoanId(nguoiDung.getId());
        audit.setLoaiSuKien("CAP_NHAT_NOI_DUNG");
        audit.setDoiTuong(doiTuong);
        audit.setDoiTuongId(id.toString());
        audit.setKetQua("THANH_CONG");
        auditRepository.save(audit);
    }
}
