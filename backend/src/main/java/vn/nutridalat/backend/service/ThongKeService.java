package vn.nutridalat.backend.service;

import org.springframework.stereotype.Service;
import vn.nutridalat.backend.dto.thongke.BaoCaoThongKeResponse;
import vn.nutridalat.backend.entity.ChiTietDonHangEntity;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.repository.ChiTietDonHangRepository;
import vn.nutridalat.backend.repository.DonHangRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ThongKeService {

    private static final ZoneId MUI_GIO_VIET_NAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DonHangRepository donHangRepository;
    private final ChiTietDonHangRepository chiTietDonHangRepository;

    public ThongKeService(DonHangRepository donHangRepository, ChiTietDonHangRepository chiTietDonHangRepository) {
        this.donHangRepository = donHangRepository;
        this.chiTietDonHangRepository = chiTietDonHangRepository;
    }

    public BaoCaoThongKeResponse layBaoCao(String ky, String tuNgayStr, String denNgayStr) {
        LocalDate now = LocalDate.now(MUI_GIO_VIET_NAM);
        OffsetDateTime batDau;
        OffsetDateTime ketThuc;
        String kyChuan = (ky != null && !ky.isBlank()) ? ky.toLowerCase(Locale.ROOT) : "thang-nay";

        switch (kyChuan) {
            case "hom-nay" -> {
                batDau = now.atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
                ketThuc = now.plusDays(1).atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
            }
            case "tuan-nay" -> {
                batDau = now.minusDays(6).atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
                ketThuc = now.plusDays(1).atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
            }
            case "nam-nay" -> {
                batDau = LocalDate.of(now.getYear(), 1, 1).atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
                ketThuc = LocalDate.of(now.getYear() + 1, 1, 1).atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
            }
            case "khoang-ngay" -> {
                LocalDate start = (tuNgayStr != null && !tuNgayStr.isBlank()) ? LocalDate.parse(tuNgayStr) : now.minusDays(30);
                LocalDate end = (denNgayStr != null && !denNgayStr.isBlank()) ? LocalDate.parse(denNgayStr) : now;
                batDau = start.atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
                ketThuc = end.plusDays(1).atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
            }
            default -> { // "thang-nay"
                batDau = now.withDayOfMonth(1).atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
                ketThuc = now.withDayOfMonth(1).plusMonths(1).atStartOfDay(MUI_GIO_VIET_NAM).toOffsetDateTime();
            }
        }

        List<DonHangEntity> orders = donHangRepository.findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtAsc(batDau, ketThuc);

        long tongDonHang = orders.size();
        BigDecimal tongDoanhThu = BigDecimal.ZERO;
        long donChoXacNhan = 0;
        long donDangXuLy = 0;
        long donHoanThanh = 0;
        long donDaHuy = 0;

        Set<String> distinctSdt = new HashSet<>();
        Map<String, BigDecimal> revenueMap = new LinkedHashMap<>();
        Map<String, Long> countMap = new LinkedHashMap<>();

        for (DonHangEntity o : orders) {
            String status = o.getTrangThai();
            distinctSdt.add(o.getSoDienThoai());

            boolean isHuy = "DA_HUY".equalsIgnoreCase(status) || "DA_HOAN_HANG".equalsIgnoreCase(status);
            if (!isHuy) {
                tongDoanhThu = tongDoanhThu.add(o.getTongCod() != null ? o.getTongCod() : BigDecimal.ZERO);
            }

            if ("CHO_XAC_NHAN".equalsIgnoreCase(status)) {
                donChoXacNhan++;
            } else if ("DANG_CHUAN_BI".equalsIgnoreCase(status) || "DANG_GIAO".equalsIgnoreCase(status)) {
                donDangXuLy++;
            } else if ("GIAO_THANH_CONG".equalsIgnoreCase(status)) {
                donHoanThanh++;
            } else if (isHuy) {
                donDaHuy++;
            }

            String dateKey = o.getCreatedAt().atZoneSameInstant(MUI_GIO_VIET_NAM).format(DATE_FMT);
            if (!isHuy) {
                revenueMap.put(dateKey, revenueMap.getOrDefault(dateKey, BigDecimal.ZERO).add(o.getTongCod()));
            }
            countMap.put(dateKey, countMap.getOrDefault(dateKey, 0L) + 1);
        }

        // Tính toán biểu đồ cột doanh thu theo ngày
        BigDecimal maxRevenue = revenueMap.values().stream()
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        List<BaoCaoThongKeResponse.DoanhThuNgayDto> bieuDo = new ArrayList<>();
        revenueMap.forEach((date, rev) -> {
            int phanTram = 5;
            if (maxRevenue.compareTo(BigDecimal.ZERO) > 0 && rev.compareTo(BigDecimal.ZERO) > 0) {
                phanTram = rev.multiply(BigDecimal.valueOf(100))
                        .divide(maxRevenue, 0, RoundingMode.HALF_UP)
                        .intValue();
                phanTram = Math.max(5, Math.min(100, phanTram));
            }
            bieuDo.add(new BaoCaoThongKeResponse.DoanhThuNgayDto(date, rev, countMap.getOrDefault(date, 0L), phanTram));
        });

        // Tính tổng sản phẩm đã bán và top sản phẩm bán chạy
        List<Long> orderIds = orders.stream()
                .filter(o -> !"DA_HUY".equalsIgnoreCase(o.getTrangThai()) && !"DA_HOAN_HANG".equalsIgnoreCase(o.getTrangThai()))
                .map(DonHangEntity::getId)
                .toList();

        long tongSanPhamDaBan = 0;
        Map<String, TongHopSanPham> topMap = new HashMap<>();

        if (!orderIds.isEmpty()) {
            List<ChiTietDonHangEntity> chiTiets = chiTietDonHangRepository.findByDonHangIdIn(orderIds);
            for (ChiTietDonHangEntity ct : chiTiets) {
                tongSanPhamDaBan += ct.getSoLuong();
                String key = ct.getTenSanPhamSnapshot() + " - " + ct.getTenBienTheSnapshot();
                topMap.compute(key, (k, v) -> {
                    if (v == null) {
                        return new TongHopSanPham(ct.getBienTheSanPhamId(), ct.getTenSanPhamSnapshot(),
                                ct.getQuyCachSnapshot(), ct.getSoLuong(), ct.getThanhTien());
                    }
                    v.soLuong += ct.getSoLuong();
                    v.doanhThu = v.doanhThu.add(ct.getThanhTien());
                    return v;
                });
            }
        }

        List<BaoCaoThongKeResponse.SanPhamBanChayDto> topSanPham = topMap.values().stream()
                .sorted(Comparator.comparingLong((TongHopSanPham sp) -> sp.soLuong).reversed())
                .limit(5)
                .map(sp -> new BaoCaoThongKeResponse.SanPhamBanChayDto(
                        sp.id, sp.ten, sp.quyCach, sp.soLuong, sp.doanhThu
                ))
                .toList();

        // 10 đơn hàng mới nhất
        List<BaoCaoThongKeResponse.DonHangGanDayDto> ganDay = orders.stream()
                .sorted(Comparator.comparing(DonHangEntity::getCreatedAt).reversed())
                .limit(10)
                .map(o -> new BaoCaoThongKeResponse.DonHangGanDayDto(
                        o.getId(),
                        o.getMaDonHang(),
                        o.getHoTenNguoiNhan(),
                        cheSoDienThoai(o.getSoDienThoai()),
                        o.getTongCod(),
                        o.getTrangThai(),
                        o.getTrangThaiThanhToan(),
                        o.getCreatedAt()
                ))
                .toList();

        return new BaoCaoThongKeResponse(
                kyChuan,
                batDau.format(DATE_FMT),
                ketThuc.toLocalDate().minusDays(1).format(DATE_FMT),
                tongDonHang,
                tongDoanhThu,
                tongSanPhamDaBan,
                distinctSdt.size(),
                donChoXacNhan,
                donDangXuLy,
                donHoanThanh,
                donDaHuy,
                maxRevenue,
                bieuDo,
                topSanPham,
                ganDay
        );
    }

    private static class TongHopSanPham {
        Long id;
        String ten;
        String quyCach;
        long soLuong;
        BigDecimal doanhThu;

        TongHopSanPham(Long id, String ten, String quyCach, long soLuong, BigDecimal doanhThu) {
            this.id = id;
            this.ten = ten;
            this.quyCach = quyCach;
            this.soLuong = soLuong;
            this.doanhThu = doanhThu;
        }
    }

    private String cheSoDienThoai(String sdt) {
        if (sdt == null || sdt.length() < 7) return sdt;
        return sdt.substring(0, 3) + "***" + sdt.substring(sdt.length() - 4);
    }
}
