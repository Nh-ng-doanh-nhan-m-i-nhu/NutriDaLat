package vn.nutridalat.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.sanpham.*;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class SanPhamService {

    private static final String CHUOI_CO_DAU = "áàảãạắằẳẵặấầẩẫậèéẻẽẹếềểễệìíỉĩịòóỏõọồốổỗộờớởỡợùúủũụừứửữựỳýỷỹỵđ";
    private static final String CHUOI_KHONG_DAU = "aaaaaaaaaaaaaaaeeeeeeeeeeiiiiiooooooooooooooouuuuuuuuuuyyyyyd";

    // Dấu băm nhận diện các URL đã phát hành trước khi chuẩn hóa danh mục.
    private static final Map<String, String> SLUG_CU_SHA256 = Map.of(
            "602475ff70da9fcfb19c629ae9c0dd28ae7edf9b1a1342599bf40cbf12b99354", "hong-tra-hoa-hong",
            "939a53e628ccbbeb7890eae42c9ae8603c717d2a15069d9b09d3c19d07bfa2de", "hat-bi-rang-cui",
            "03fb7df366c1479dcf0e8888dd970d5c896de8b6a59259f9e1767d111449bc47", "ca-phe-espresso-crema",
            "55968a7f5b5c848414820a27c3d6b12af254b6408ca177265c799bf300a54f4a", "ca-phe-muoi-hoa-tan",
            "8131f7c7b24245187d41fe2aa7bdc4c66f20b6e1f1831928d84c0a714140deba", "bot-matcha-nguyen-chat-da-lat"
    );

    private final DanhMucRepository danhMucRepository;
    private final SanPhamRepository sanPhamRepository;
    private final BienTheSanPhamRepository bienTheRepository;
    private final AnhSanPhamRepository anhRepository;
    private final BannerRepository bannerRepository;
    private final CauHinhTrangChuRepository cauHinhTrangChuRepository;
    private final TinhThanhRepository tinhThanhRepository;
    private final PhuongXaRepository phuongXaRepository;
    private final ObjectMapper objectMapper;

    public SanPhamService(
            DanhMucRepository danhMucRepository,
            SanPhamRepository sanPhamRepository,
            BienTheSanPhamRepository bienTheRepository,
            AnhSanPhamRepository anhRepository,
            BannerRepository bannerRepository,
            CauHinhTrangChuRepository cauHinhTrangChuRepository,
            TinhThanhRepository tinhThanhRepository,
            PhuongXaRepository phuongXaRepository,
            ObjectMapper objectMapper
    ) {
        this.danhMucRepository = danhMucRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.bienTheRepository = bienTheRepository;
        this.anhRepository = anhRepository;
        this.bannerRepository = bannerRepository;
        this.cauHinhTrangChuRepository = cauHinhTrangChuRepository;
        this.tinhThanhRepository = tinhThanhRepository;
        this.phuongXaRepository = phuongXaRepository;
        this.objectMapper = objectMapper;
    }

    public List<DanhMucResponse> layDanhSachDanhMucCongKhai() {
        return danhMucRepository.findByDangHoatDongTrueAndDeletedAtIsNullOrderByThuTuAsc().stream()
                .map(dm -> new DanhMucResponse(dm.getId(), dm.getTen(), dm.getSlug(), dm.getMoTa(), dm.getThuTu()))
                .toList();
    }

    public Page<SanPhamTomTatResponse> timKiemSanPhamCongKhai(
            Long danhMucId,
            String tuKhoa,
            String sapXep,
            int trang,
            int kichThuoc
    ) {
        Sort sort = switch (sapXep != null ? sapXep : "") {
            case "cu_nhat" -> Sort.by(Sort.Direction.ASC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };

        sort = sort.and(Sort.by(Sort.Direction.DESC, "id"));
        Pageable pageable = PageRequest.of(Math.max(0, trang), Math.max(1, kichThuoc), sort);
        Page<SanPhamEntity> page = sanPhamRepository.timKiemCongKhai(
                danhMucId,
                chuanHoaTuKhoa(tuKhoa),
                CHUOI_CO_DAU,
                CHUOI_KHONG_DAU,
                pageable
        );

        return page.map(this::chuyenSangTomTat);
    }

    private String chuanHoaTuKhoa(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) return null;
        String daTachDau = Normalizer.normalize(tuKhoa.trim().toLowerCase(java.util.Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return daTachDau.replace('đ', 'd');
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Không thể nhận diện đường dẫn sản phẩm cũ", ex);
        }
    }

    public SanPhamChiTietResponse layChiTietSanPhamCongKhai(String slug) {
        String slugChinhThuc = SLUG_CU_SHA256.getOrDefault(sha256(slug), slug);
        SanPhamEntity sp = sanPhamRepository.findBySlugAndTrangThaiAndDeletedAtIsNull(slugChinhThuc, "CONG_KHAI")
                .filter(sanPham -> danhMucRepository.findById(sanPham.getDanhMucId())
                        .filter(muc -> Boolean.TRUE.equals(muc.getDangHoatDong()) && muc.getDeletedAt() == null).isPresent())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm hoặc sản phẩm đã ngừng kinh doanh"));

        List<BienTheSanPhamEntity> bienThes = bienTheRepository.findBySanPhamIdAndDeletedAtIsNullOrderByGiaBanAsc(sp.getId());
        List<AnhSanPhamEntity> anhs = anhRepository.findBySanPhamIdOrderByThuTuAsc(sp.getId());

        List<BienTheCongKhaiResponse> dtosBienThe = bienThes.stream()
                .map(b -> new BienTheCongKhaiResponse(
                        b.getId(),
                        b.getSku(),
                        b.getTenBienThe(),
                        b.getQuyCach(),
                        b.getGiaBan(),
                        b.isConHang() // BR-011: tồn > 10 là true, tồn <= 10 là false
                ))
                .toList();

        List<AnhSanPhamResponse> dtosAnh = anhs.stream()
                .map(a -> new AnhSanPhamResponse(a.getId(), a.getObjectKey(), a.getAltText(), a.getThuTu(), a.getLaAnhDaiDien()))
                .toList();

        boolean spConHang = dtosBienThe.stream().anyMatch(BienTheCongKhaiResponse::conHang);
        String tenDanhMuc = sp.getDanhMuc() != null ? sp.getDanhMuc().getTen() : "";
        String slugDanhMuc = sp.getDanhMuc() != null ? sp.getDanhMuc().getSlug() : "";

        return new SanPhamChiTietResponse(
                sp.getId(),
                sp.getDanhMucId(),
                tenDanhMuc,
                slugDanhMuc,
                sp.getTen(),
                sp.getSlug(),
                sp.getMoTaNgan(),
                sp.getMoTa(),
                spConHang,
                dtosBienThe,
                dtosAnh
        );
    }

    public TrangChuResponse layDuLieuTrangChu() {
        OffsetDateTime hienTai = OffsetDateTime.now();
        List<TrangChuResponse.BannerDto> banners = bannerRepository.findByDangHoatDongTrueOrderByThuTuAsc().stream()
                .filter(b -> (b.getHienTu() == null || !b.getHienTu().isAfter(hienTai))
                        && (b.getHienDen() == null || b.getHienDen().isAfter(hienTai)))
                .map(b -> new TrangChuResponse.BannerDto(b.getId(), b.getTen(), b.getImageKey(), b.getAltText(), b.getLinkUrl(), b.getThuTu()))
                .toList();

        List<DanhMucResponse> danhMucs = layDanhSachDanhMucCongKhai();

        Page<SanPhamEntity> sanPhamPage = sanPhamRepository.timKiemCongKhai(null, null, CHUOI_CO_DAU, CHUOI_KHONG_DAU,
                PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"))));
        List<SanPhamTomTatResponse> sanPhamNoiBat = sanPhamPage.getContent().stream()
                .map(this::chuyenSangTomTat)
                .toList();

        Object cauHinhJson = cauHinhTrangChuRepository.findByMaCauHinh("TRANG_CHU_CHINH")
                .map(c -> {
                    try {
                        return objectMapper.readValue(c.getDuLieu(), Object.class);
                    } catch (Exception e) {
                        return Collections.emptyMap();
                    }
                })
                .orElse(Collections.emptyMap());

        return new TrangChuResponse(banners, danhMucs, sanPhamNoiBat, cauHinhJson);
    }

    public List<Map<String, Object>> layDanhSachTinhThanhCongKhai() {
        return tinhThanhRepository.findByDangHieuLucTrueOrderByTenAsc().stream()
                .map(t -> Map.<String, Object>of("id", t.getId(), "ma", t.getMa(), "ten", t.getTen()))
                .toList();
    }

    public List<Map<String, Object>> layDanhSachPhuongXaCongKhai(Long tinhThanhId) {
        return phuongXaRepository.findByTinhThanhIdAndDangHieuLucTrueOrderByTenAsc(tinhThanhId).stream()
                .map(px -> Map.<String, Object>of(
                        "id", px.getId(),
                        "tinhThanhId", px.getTinhThanhId(),
                        "ma", px.getMa(),
                        "ten", px.getTen(),
                        "khuVucVanChuyenId", px.getKhuVucVanChuyenId()
                ))
                .toList();
    }

    private SanPhamTomTatResponse chuyenSangTomTat(SanPhamEntity sp) {
        List<BienTheSanPhamEntity> bienThes = bienTheRepository.findBySanPhamIdAndDeletedAtIsNullOrderByGiaBanAsc(sp.getId());
        List<AnhSanPhamEntity> anhs = anhRepository.findBySanPhamIdOrderByThuTuAsc(sp.getId());

        BigDecimal giaThapNhat = bienThes.isEmpty() ? BigDecimal.ZERO : bienThes.get(0).getGiaBan();
        boolean conHang = bienThes.stream().anyMatch(BienTheSanPhamEntity::isConHang);

        String anhDaiDien = anhs.stream()
                .filter(a -> Boolean.TRUE.equals(a.getLaAnhDaiDien()))
                .map(AnhSanPhamEntity::getObjectKey)
                .findFirst()
                .orElse(!anhs.isEmpty() ? anhs.get(0).getObjectKey() : "/images/placeholder.jpg");

        String tenDanhMuc = sp.getDanhMuc() != null ? sp.getDanhMuc().getTen() : "";
        String slugDanhMuc = sp.getDanhMuc() != null ? sp.getDanhMuc().getSlug() : "";

        return new SanPhamTomTatResponse(
                sp.getId(),
                sp.getTen(),
                sp.getSlug(),
                sp.getMoTaNgan(),
                tenDanhMuc,
                slugDanhMuc,
                giaThapNhat,
                anhDaiDien,
                conHang
        );
    }
}
