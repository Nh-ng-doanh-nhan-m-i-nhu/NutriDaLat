package vn.nutridalat.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.common.QuoteTokenHetHanException;
import vn.nutridalat.backend.dto.donhang.BaoGiaVanChuyenRequest;
import vn.nutridalat.backend.dto.donhang.BaoGiaVanChuyenResponse;
import vn.nutridalat.backend.dto.donhang.HangKhongKhaDungDto;
import vn.nutridalat.backend.dto.donhang.LuaChonDichVuVanChuyenDto;
import vn.nutridalat.backend.entity.CauHinhHangVanChuyenEntity;
import vn.nutridalat.backend.entity.PhuongXaEntity;
import vn.nutridalat.backend.repository.CauHinhHangVanChuyenRepository;
import vn.nutridalat.backend.repository.PhuongXaRepository;
import vn.nutridalat.backend.service.vanchuyen.CongVanChuyen;
import vn.nutridalat.backend.service.vanchuyen.NoiBoCongVanChuyen;
import vn.nutridalat.backend.service.vanchuyen.QuyDoiKienHangService;
import vn.nutridalat.backend.service.vanchuyen.ThongSoKienHang;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class VanChuyenService {

    private final PhuongXaRepository phuongXaRepository;
    private final CauHinhHangVanChuyenRepository hangVanChuyenRepository;
    private final QuyDoiKienHangService quyDoiKienHangService;
    private final NoiBoCongVanChuyen noiBoCongVanChuyen;
    private final Map<String, CongVanChuyen> mapCongVanChuyen;
    private final ObjectMapper objectMapper;
    private final String quoteSecret;
    private final long quoteTtlMinutes;

    public record KetQuaTinhPhi(
            BigDecimal phiVanChuyen,
            String phuongThucTinhPhi,
            String loaiQuyTacPhi,
            BigDecimal khoangCachKm,
            String nguonKhoangCach,
            Long bangPhiVanChuyenId,
            Short soNgayMin,
            Short soNgayMax,
            String quoteToken,
            String maHangVanChuyen,
            String tenHangVanChuyen,
            String maDichVuVanChuyen,
            String tenDichVuVanChuyen,
            Integer khoiLuongGram,
            OffsetDateTime thoiGianGiaoDuKien
    ) {
        public KetQuaTinhPhi(
                BigDecimal phiVanChuyen, String phuongThucTinhPhi, String loaiQuyTacPhi,
                BigDecimal khoangCachKm, String nguonKhoangCach, Long bangPhiVanChuyenId,
                Short soNgayMin, Short soNgayMax, String quoteToken
        ) {
            this(phiVanChuyen, phuongThucTinhPhi, loaiQuyTacPhi, khoangCachKm, nguonKhoangCach,
                    bangPhiVanChuyenId, soNgayMin, soNgayMax, quoteToken,
                    NoiBoCongVanChuyen.MA_HANG, "Giao hàng nội bộ NutriDaLat",
                    "TIEU_CHUAN", "Giao hàng tiêu chuẩn NutriDaLat", 300, null);
        }
    }

    public record PayloadBaoGia(
            Long tinhThanhId,
            Long phuongXaId,
            BigDecimal phiVanChuyen,
            String phuongThucTinhPhi,
            String loaiQuyTacPhi,
            BigDecimal khoangCachKm,
            String nguonKhoangCach,
            Long bangPhiVanChuyenId,
            Short soNgayMin,
            Short soNgayMax,
            long exp,
            String maHangVanChuyen,
            String tenHangVanChuyen,
            String maDichVuVanChuyen,
            String tenDichVuVanChuyen,
            Integer khoiLuongGram,
            OffsetDateTime thoiGianGiaoDuKien,
            String phuongThucThanhToan,
            Boolean cuaHangChiDinh
    ) {}

    private final boolean choPhepHangThuTrongKiemThu;
    private final boolean chiThuCong;

    public VanChuyenService(
            PhuongXaRepository phuongXaRepository,
            CauHinhHangVanChuyenRepository hangVanChuyenRepository,
            QuyDoiKienHangService quyDoiKienHangService,
            NoiBoCongVanChuyen noiBoCongVanChuyen,
            List<CongVanChuyen> danhSachCong,
            ObjectMapper objectMapper,
            org.springframework.core.env.Environment environment,
            @Value("${nutridalat.quote.secret:NutriDaLatQuoteSigningSecretKeyAtLeast256Bits2026!}") String quoteSecret,
            @Value("${nutridalat.quote.ttl-minutes:15}") long quoteTtlMinutes
    ) {
        this.phuongXaRepository = phuongXaRepository;
        this.hangVanChuyenRepository = hangVanChuyenRepository;
        this.quyDoiKienHangService = quyDoiKienHangService;
        this.noiBoCongVanChuyen = noiBoCongVanChuyen;
        this.objectMapper = objectMapper;
        this.choPhepHangThuTrongKiemThu = environment.acceptsProfiles(org.springframework.core.env.Profiles.of("test & !prod & !production"));
        this.chiThuCong = environment.acceptsProfiles(org.springframework.core.env.Profiles.of("local & !prod & !production"))
                && environment.getProperty("nutridalat.van-chuyen.chi-thu-cong", Boolean.class, false);
        this.quoteSecret = quoteSecret;
        this.quoteTtlMinutes = quoteTtlMinutes;

        Map<String, CongVanChuyen> map = new LinkedHashMap<>();
        for (CongVanChuyen cong : danhSachCong) {
            map.put(cong.maHang().toUpperCase(Locale.ROOT), cong);
        }
        this.mapCongVanChuyen = Collections.unmodifiableMap(map);
    }

    public Optional<CongVanChuyen> timCongVanChuyen(String maHang) {
        if (maHang == null || maHang.isBlank() || (chiThuCong && !"NOI_BO".equalsIgnoreCase(maHang.trim()))) {
            return Optional.empty();
        }
        return Optional.ofNullable(mapCongVanChuyen.get(maHang.trim().toUpperCase(Locale.ROOT)));
    }

    /**
     * Báo giá vận chuyển đa hãng cho Checkout
     */
    public BaoGiaVanChuyenResponse tinhPhiVanChuyen(BaoGiaVanChuyenRequest request, boolean thanhVien) {
        PhuongXaEntity px = phuongXaRepository.findByIdAndTinhThanhId(request.phuongXaId(), request.tinhThanhId())
                .orElseThrow(() -> new IllegalArgumentException("Địa giới hành chính (phường/xã, tỉnh/thành) không hợp lệ"));

        ThongSoKienHang kienHang = quyDoiKienHangService.quyDoiTuYeuCauDatHang(request.danhSachDongHang());
        String pttt = request.phuongThucThanhToan() != null && !request.phuongThucThanhToan().isBlank()
                ? request.phuongThucThanhToan().trim().toUpperCase(Locale.ROOT)
                : "COD";

        List<CauHinhHangVanChuyenEntity> danhSachCauHinh = layDanhSachCauHinhHieuLuc();
        List<LuaChonDichVuVanChuyenDto> danhSachLuaChon = new ArrayList<>();
        List<HangKhongKhaDungDto> hangKhongKhaDung = new ArrayList<>();


        String maHangMacDinh = null;
        for (CauHinhHangVanChuyenEntity ch : danhSachCauHinh) {
            if (Boolean.TRUE.equals(ch.getMacDinh())) {
                maHangMacDinh = ch.getMaHang();
            }
            CongVanChuyen cong = timCongVanChuyen(ch.getMaHang()).orElse(null);
            if (cong == null || cong.cheDoSandbox() && !choPhepHangThuTrongKiemThu) {
                continue;
            }
            if (!Boolean.TRUE.equals(ch.getDangBat())) {
                hangKhongKhaDung.add(new HangKhongKhaDungDto(
                        ch.getMaHang(), ch.getTenHang(),
                        "DA_TAT_TRONG_QUAN_TRI",
                        "Hãng " + ch.getTenHang() + " đang tắt trong cấu hình quản trị."
                ));
                continue;
            }
            if ("COD".equals(pttt) && !Boolean.TRUE.equals(ch.getHoTroCod())) {
                hangKhongKhaDung.add(new HangKhongKhaDungDto(
                        ch.getMaHang(), ch.getTenHang(),
                        "KHONG_HO_TRO_COD",
                        "Hãng " + ch.getTenHang() + " hiện không bật thu hộ COD."
                ));
                continue;
            }

            String maDichVuUuTien = thanhVien && ch.getMaHang().equalsIgnoreCase(request.maHangVanChuyen())
                    ? request.maDichVuVanChuyen()
                    : ch.getMaDichVuMacDinh();

            CongVanChuyen.KetQuaBaoGiaCong kqCong = cong.baoGia(
                    new CongVanChuyen.YeuCauBaoGiaCong(px, request.diaChiChiTiet(), pttt, kienHang, maDichVuUuTien),
                    ch
            );
            if (kqCong.lyDoKhongKhaDung() != null) {
                hangKhongKhaDung.add(new HangKhongKhaDungDto(
                        ch.getMaHang(), ch.getTenHang(),
                        kqCong.lyDoKhongKhaDung().maLyDo(),
                        kqCong.lyDoKhongKhaDung().lyDo()
                ));
                continue;
            }

            for (CongVanChuyen.LuaChonCong lc : kqCong.luaChons()) {
                String token = taoQuoteToken(px, lc, kienHang.tongKhoiLuongGram(), pttt, false);
                LuaChonDichVuVanChuyenDto dto = new LuaChonDichVuVanChuyenDto(
                        lc.maHangVanChuyen(),
                        lc.tenHangVanChuyen(),
                        lc.maDichVuVanChuyen(),
                        lc.tenDichVuVanChuyen(),
                        lc.phiVanChuyen(),
                        lc.phuongThucTinhPhi(),
                        lc.khoangCachKm(),
                        lc.nguonKhoangCach(),
                        lc.soNgayMin(),
                        lc.soNgayMax(),
                        lc.thoiGianGiaoDuKien(),
                        token,
                        lc.moTaDichVu()
                );
                danhSachLuaChon.add(dto);

            }
        }

        if (danhSachLuaChon.isEmpty()) {
            throw new IllegalStateException("Chưa có phương án giao hàng cho địa chỉ này. Vui lòng liên hệ cửa hàng.");
        }
        if (thanhVien && !choPhepHangThuTrongKiemThu && danhSachLuaChon.stream()
                .anyMatch(gia -> !NoiBoCongVanChuyen.MA_HANG.equals(gia.maHangVanChuyen()))) {
            danhSachLuaChon.removeIf(gia -> NoiBoCongVanChuyen.MA_HANG.equals(gia.maHangVanChuyen()));
        }

        LuaChonDichVuVanChuyenDto luaChonChinh = chonPhuongAnChinh(
                danhSachLuaChon, thanhVien ? request.maHangVanChuyen() : null,
                thanhVien ? request.maDichVuVanChuyen() : null, maHangMacDinh);
        String quoteToken = luaChonChinh.quoteToken();
        if (!thanhVien) {
            var quote = giaiMaVaKiemTraQuoteToken(quoteToken);
            quoteToken = kyQuoteToken(new PayloadBaoGia(quote.tinhThanhId(), quote.phuongXaId(),
                    quote.phiVanChuyen(), quote.phuongThucTinhPhi(), quote.loaiQuyTacPhi(), quote.khoangCachKm(),
                    quote.nguonKhoangCach(), quote.bangPhiVanChuyenId(), quote.soNgayMin(), quote.soNgayMax(),
                    quote.exp(), quote.maHangVanChuyen(), quote.tenHangVanChuyen(), quote.maDichVuVanChuyen(),
                    quote.tenDichVuVanChuyen(), quote.khoiLuongGram(), quote.thoiGianGiaoDuKien(),
                    quote.phuongThucThanhToan(), true));
        }

        return new BaoGiaVanChuyenResponse(
                luaChonChinh.phiVanChuyen(),
                luaChonChinh.phuongThucTinhPhi(),
                luaChonChinh.khoangCachKm(),
                luaChonChinh.nguonKhoangCach(),
                luaChonChinh.soNgayMin(),
                luaChonChinh.soNgayMax(),
                quoteToken,
                luaChonChinh.moTaDichVu(),
                luaChonChinh.maHangVanChuyen(),
                luaChonChinh.tenHangVanChuyen(),
                luaChonChinh.maDichVuVanChuyen(),
                luaChonChinh.tenDichVuVanChuyen(),
                kienHang.tongKhoiLuongGram(),
                luaChonChinh.thoiGianGiaoDuKien(),
                thanhVien ? danhSachLuaChon : List.of(),
                thanhVien ? hangKhongKhaDung : List.of()
        );
    }

    /**
     * Tính phí nội bộ tương thích ngược cho các caller cũ
     */
    public KetQuaTinhPhi tinhPhiVanChuyen(Long tinhThanhId, Long phuongXaId, String diaChiChiTiet) {
        return tinhPhiChoHang(tinhThanhId, phuongXaId, diaChiChiTiet,
                NoiBoCongVanChuyen.MA_HANG, null, "COD", quyDoiKienHangService.kienHangMacDinh());
    }

    /**
     * Tính phí chính xác cho một hãng & gói dịch vụ cụ thể (dùng khi tạo đơn hoặc đổi hãng)
     */
    public KetQuaTinhPhi tinhPhiChoHang(
            Long tinhThanhId,
            Long phuongXaId,
            String diaChiChiTiet,
            String maHangVanChuyen,
            String maDichVuVanChuyen,
            String phuongThucThanhToan,
            ThongSoKienHang kienHang
    ) {
        PhuongXaEntity px = phuongXaRepository.findByIdAndTinhThanhId(phuongXaId, tinhThanhId)
                .orElseThrow(() -> new IllegalArgumentException("Địa giới hành chính (phường/xã, tỉnh/thành) không hợp lệ"));

        String maHang = maHangVanChuyen != null && !maHangVanChuyen.isBlank()
                ? maHangVanChuyen.trim().toUpperCase(Locale.ROOT)
                : NoiBoCongVanChuyen.MA_HANG;

        CauHinhHangVanChuyenEntity cauHinh = layHoacKhoiTaoCauHinhHang(maHang);
        CongVanChuyen cong = timCongVanChuyen(maHang)
                .orElseThrow(() -> new IllegalStateException("Hãng vận chuyển này chưa được hỗ trợ."));
        if (!Boolean.TRUE.equals(cauHinh.getDangBat()) || !cong.daCauHinhKhoaEnv()
                || cong.cheDoSandbox() && !choPhepHangThuTrongKiemThu
                || ("COD".equals(phuongThucThanhToan) && !Boolean.TRUE.equals(cauHinh.getHoTroCod()))) {
            throw new IllegalStateException("Hãng vận chuyển này hiện không khả dụng cho đơn hàng.");
        }

        CongVanChuyen.KetQuaBaoGiaCong kq = cong.baoGia(
                new CongVanChuyen.YeuCauBaoGiaCong(px, diaChiChiTiet, phuongThucThanhToan, kienHang, maDichVuVanChuyen),
                cauHinh
        );
        if (kq.lyDoKhongKhaDung() != null || kq.luaChons().isEmpty()) {
            String lyDo = kq.lyDoKhongKhaDung() != null
                    ? kq.lyDoKhongKhaDung().lyDo()
                    : "Hãng vận chuyển không khả dụng cho tuyến đã chọn.";
            throw new IllegalStateException(lyDo);
        }

        CongVanChuyen.LuaChonCong lc = kq.luaChons().getFirst();
        if (maDichVuVanChuyen != null && !maDichVuVanChuyen.isBlank()) {
            lc = kq.luaChons().stream()
                    .filter(item -> maDichVuVanChuyen.equalsIgnoreCase(item.maDichVuVanChuyen()))
                    .findFirst()
                    .orElse(lc);
        }

        String token = taoQuoteToken(px, lc, kienHang.tongKhoiLuongGram(),
                phuongThucThanhToan != null && !phuongThucThanhToan.isBlank()
                        ? phuongThucThanhToan.trim().toUpperCase(Locale.ROOT)
                        : "COD", NoiBoCongVanChuyen.MA_HANG.equals(maHang));
        return new KetQuaTinhPhi(
                lc.phiVanChuyen(),
                lc.phuongThucTinhPhi(),
                lc.loaiQuyTacPhi(),
                lc.khoangCachKm(),
                lc.nguonKhoangCach(),
                lc.bangPhiVanChuyenId(),
                lc.soNgayMin(),
                lc.soNgayMax(),
                token,
                lc.maHangVanChuyen(),
                lc.tenHangVanChuyen(),
                lc.maDichVuVanChuyen(),
                lc.tenDichVuVanChuyen(),
                kienHang.tongKhoiLuongGram(),
                lc.thoiGianGiaoDuKien()
        );
    }

    public BigDecimal tinhCuocPhanBacKm(
            BigDecimal distanceKm, BigDecimal dBase, BigDecimal deltaD,
            BigDecimal pBase, BigDecimal pStep, BigDecimal pCap
    ) {
        return noiBoCongVanChuyen.tinhCuocPhanBacKm(distanceKm, dBase, deltaD, pBase, pStep, pCap);
    }

    public PayloadBaoGia giaiMaVaKiemTraQuoteToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Định dạng Quote Token không hợp lệ");
            }

            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String signature = parts[1];

            String expectedSig = tinhHmacSha256(payloadJson, quoteSecret);
            if (!expectedSig.equals(signature)) {
                throw new IllegalArgumentException("Chữ ký Quote Token không hợp lệ hoặc đã bị chỉnh sửa");
            }

            PayloadBaoGia payload = objectMapper.readValue(payloadJson, PayloadBaoGia.class);

            if (Instant.now().toEpochMilli() >= payload.exp()) {
                throw new QuoteTokenHetHanException(
                        "Báo giá cước vận chuyển đã hết hạn (quá " + quoteTtlMinutes + " phút). Vui lòng báo giá lại trước khi đặt đơn."
                );
            }

            return payload;
        } catch (QuoteTokenHetHanException | IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Không thể xác thực Quote Token: " + e.getMessage());
        }
    }

    public CauHinhHangVanChuyenEntity layHoacKhoiTaoCauHinhHang(String maHang) {
        String chuan = maHang != null && !maHang.isBlank()
                ? maHang.trim().toUpperCase(Locale.ROOT)
                : NoiBoCongVanChuyen.MA_HANG;
        return hangVanChuyenRepository.findByMaHang(chuan)
                .orElseGet(() -> {
                    if (NoiBoCongVanChuyen.MA_HANG.equals(chuan)) {
                        return taoVaLuuNoiBoMacDinh();
                    }
                    throw new IllegalArgumentException("Không tìm thấy cấu hình hãng vận chuyển: " + chuan);
                });
    }

    private CauHinhHangVanChuyenEntity taoVaLuuNoiBoMacDinh() {
        CauHinhHangVanChuyenEntity noiBo = new CauHinhHangVanChuyenEntity();
        noiBo.setMaHang(NoiBoCongVanChuyen.MA_HANG);
        noiBo.setTenHang(noiBoCongVanChuyen.tenHang());
        noiBo.setDangBat(true);
        noiBo.setMacDinh(true);
        noiBo.setCheDoSandbox(false);
        noiBo.setHoTroCod(true);
        noiBo.setMaDichVuMacDinh("TIEU_CHUAN");
        noiBo.setTenDichVuMacDinh("Giao hàng tiêu chuẩn NutriDaLat");
        noiBo.setThuTu(1);
        noiBo.setGhiChuCauHinh("Sử dụng công thức bước km Geoapify và biểu phí vùng dự phòng.");
        return hangVanChuyenRepository.save(noiBo);
    }

    private List<CauHinhHangVanChuyenEntity> layDanhSachCauHinhHieuLuc() {
        List<CauHinhHangVanChuyenEntity> ds = hangVanChuyenRepository.findAllByOrderByThuTuAscIdAsc();
        if (!ds.isEmpty()) {
            return ds;
        }
        return List.of(taoVaLuuNoiBoMacDinh());
    }

    private LuaChonDichVuVanChuyenDto chonPhuongAnChinh(
            List<LuaChonDichVuVanChuyenDto> ds,
            String maHangUuTien,
            String maDichVuUuTien,
            String maHangMacDinh
    ) {
        if (maHangUuTien != null && !maHangUuTien.isBlank()) {
            Optional<LuaChonDichVuVanChuyenDto> theoHang = ds.stream()
                    .filter(d -> d.maHangVanChuyen().equalsIgnoreCase(maHangUuTien.trim())
                            && (maDichVuUuTien == null || maDichVuUuTien.isBlank()
                            || d.maDichVuVanChuyen().equalsIgnoreCase(maDichVuUuTien.trim())))
                    .findFirst();
            if (theoHang.isPresent()) {
                return theoHang.get();
            }
        }
        if (maHangMacDinh != null && !maHangMacDinh.isBlank()) {
            Optional<LuaChonDichVuVanChuyenDto> theoMacDinh = ds.stream()
                    .filter(d -> d.maHangVanChuyen().equalsIgnoreCase(maHangMacDinh))
                    .findFirst();
            if (theoMacDinh.isPresent()) {
                return theoMacDinh.get();
            }
        }
        return ds.getFirst();
    }

    private String taoQuoteToken(
            PhuongXaEntity px,
            CongVanChuyen.LuaChonCong lc,
            int khoiLuongGram,
            String phuongThucThanhToan,
            boolean cuaHangChiDinh
    ) {
        long exp = Instant.now().plus(Duration.ofMinutes(quoteTtlMinutes)).toEpochMilli();
        PayloadBaoGia payload = new PayloadBaoGia(
                px.getTinhThanhId(),
                px.getId(),
                lc.phiVanChuyen(),
                lc.phuongThucTinhPhi(),
                lc.loaiQuyTacPhi(),
                lc.khoangCachKm(),
                lc.nguonKhoangCach(),
                lc.bangPhiVanChuyenId(),
                lc.soNgayMin(),
                lc.soNgayMax(),
                exp,
                lc.maHangVanChuyen(),
                lc.tenHangVanChuyen(),
                lc.maDichVuVanChuyen(),
                lc.tenDichVuVanChuyen(),
                khoiLuongGram,
                lc.thoiGianGiaoDuKien(),
                phuongThucThanhToan,
                cuaHangChiDinh
        );
        return kyQuoteToken(payload);
    }

    private String kyQuoteToken(PayloadBaoGia payload) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payload);
            String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
            String signature = tinhHmacSha256(payloadJson, quoteSecret);
            return encodedPayload + "." + signature;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi ký Quote Token: " + e.getMessage(), e);
        }
    }

    private String tinhHmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi tính HMAC: " + e.getMessage(), e);
        }
    }
}
