package vn.nutridalat.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.dto.khuyenmai.KiemTraKhuyenMaiResponse;
import vn.nutridalat.backend.dto.khuyenmai.KhuyenMaiDto;
import vn.nutridalat.backend.dto.khuyenmai.LuuKhuyenMaiRequest;
import vn.nutridalat.backend.entity.KhuyenMaiEntity;
import vn.nutridalat.backend.repository.KhuyenMaiRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class KhuyenMaiService {

    private final KhuyenMaiRepository repository;

    public KhuyenMaiService(KhuyenMaiRepository repository) {
        this.repository = repository;
    }

    /**
     * Kiểm tra và tính số tiền giảm giá cho đơn hàng (Áp dụng logic từ Fitfood)
     */
    public KiemTraKhuyenMaiResponse kiemTraVaTinhGiamGia(String ma, BigDecimal tongTienHang) {
        if (ma == null || ma.isBlank()) {
            return KiemTraKhuyenMaiResponse.thatBai("Vui lòng nhập mã khuyến mãi!");
        }
        if (tongTienHang == null || tongTienHang.compareTo(BigDecimal.ZERO) <= 0) {
            return KiemTraKhuyenMaiResponse.thatBai("Đơn hàng chưa có sản phẩm để áp dụng mã!");
        }

        String normalizedCode = ma.trim().toUpperCase(Locale.ROOT);
        KhuyenMaiEntity km = repository.findByMaKhuyenMaiIgnoreCase(normalizedCode)
                .orElse(null);

        if (km == null) {
            return KiemTraKhuyenMaiResponse.thatBai("Mã khuyến mãi [" + normalizedCode + "] không tồn tại!");
        }

        if (!Boolean.TRUE.equals(km.getKichHoat())) {
            return KiemTraKhuyenMaiResponse.thatBai("Mã khuyến mãi hiện đang tạm ngưng sử dụng!");
        }

        OffsetDateTime now = OffsetDateTime.now();
        if (now.isBefore(km.getNgayBatDau())) {
            return KiemTraKhuyenMaiResponse.thatBai("Chương trình khuyến mãi chưa bắt đầu!");
        }
        if (now.isAfter(km.getNgayKetThuc())) {
            return KiemTraKhuyenMaiResponse.thatBai("Mã khuyến mãi đã hết hạn sử dụng!");
        }

        BigDecimal donToiThieu = km.getDonToiThieu() != null ? km.getDonToiThieu() : BigDecimal.ZERO;
        if (tongTienHang.compareTo(donToiThieu) < 0) {
            return KiemTraKhuyenMaiResponse.thatBai(
                    "Đơn hàng phải đạt tối thiểu " + formatTien(donToiThieu) + " để sử dụng mã này!"
            );
        }

        BigDecimal discount = BigDecimal.ZERO;
        if (km.getPhanTramGiam() != null && km.getPhanTramGiam().compareTo(BigDecimal.ZERO) > 0) {
            discount = tongTienHang.multiply(km.getPhanTramGiam())
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        } else if (km.getSoTienGiam() != null && km.getSoTienGiam().compareTo(BigDecimal.ZERO) > 0) {
            discount = km.getSoTienGiam();
        }

        if (km.getGiamToiDa() != null && km.getGiamToiDa().compareTo(BigDecimal.ZERO) > 0) {
            discount = discount.min(km.getGiamToiDa());
        }

        // Không giảm vượt quá tiền hàng
        discount = discount.max(BigDecimal.ZERO).min(tongTienHang);
        BigDecimal tongSauGiam = tongTienHang.subtract(discount);

        return new KiemTraKhuyenMaiResponse(
                true,
                "Áp dụng mã khuyến mãi thành công! Bạn được giảm " + formatTien(discount),
                km.getMaKhuyenMai(),
                km.getTenKhuyenMai(),
                km.getPhanTramGiam(),
                km.getSoTienGiam(),
                km.getDonToiThieu(),
                km.getGiamToiDa(),
                discount,
                tongSauGiam
        );
    }

    public List<KhuyenMaiDto> layDanhSach(Boolean chiHoatDong) {
        List<KhuyenMaiEntity> list = Boolean.TRUE.equals(chiHoatDong)
                ? repository.findByKichHoatTrueOrderByCreatedAtDesc()
                : repository.findAllByOrderByCreatedAtDesc();
        return list.stream().map(this::chuyenDto).toList();
    }

    @Transactional
    public KhuyenMaiDto luuKhuyenMai(LuuKhuyenMaiRequest req) {
        String code = req.maKhuyenMai().trim().toUpperCase(Locale.ROOT);
        KhuyenMaiEntity entity;

        if (req.id() != null) {
            entity = repository.findById(req.id())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mã khuyến mãi ID " + req.id()));
        } else {
            if (repository.findByMaKhuyenMaiIgnoreCase(code).isPresent()) {
                throw new IllegalArgumentException("Mã khuyến mãi [" + code + "] đã tồn tại trong hệ thống!");
            }
            entity = new KhuyenMaiEntity();
        }

        entity.setMaKhuyenMai(code);
        entity.setTenKhuyenMai(req.tenKhuyenMai().trim());
        entity.setMoTa(req.moTa());
        entity.setPhanTramGiam(req.phanTramGiam());
        entity.setSoTienGiam(req.soTienGiam());
        entity.setDonToiThieu(req.donToiThieu() != null ? req.donToiThieu() : BigDecimal.ZERO);
        entity.setGiamToiDa(req.giamToiDa());
        entity.setNgayBatDau(req.ngayBatDau());
        entity.setNgayKetThuc(req.ngayKetThuc());
        entity.setKichHoat(req.kichHoat() != null ? req.kichHoat() : true);

        return chuyenDto(repository.save(entity));
    }

    @Transactional
    public boolean chuyenTrangThai(Long id) {
        KhuyenMaiEntity km = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khuyến mãi"));
        km.setKichHoat(!Boolean.TRUE.equals(km.getKichHoat()));
        repository.save(km);
        return km.getKichHoat();
    }

    @Transactional
    public void xoaKhuyenMai(Long id) {
        repository.deleteById(id);
    }

    private KhuyenMaiDto chuyenDto(KhuyenMaiEntity e) {
        return new KhuyenMaiDto(
                e.getId(),
                e.getMaKhuyenMai(),
                e.getTenKhuyenMai(),
                e.getMoTa(),
                e.getPhanTramGiam(),
                e.getSoTienGiam(),
                e.getDonToiThieu(),
                e.getGiamToiDa(),
                e.getNgayBatDau(),
                e.getNgayKetThuc(),
                e.getKichHoat(),
                e.isHieuLuc(),
                e.getCreatedAt()
        );
    }

    private String formatTien(BigDecimal val) {
        if (val == null) return "0 ₫";
        return String.format(Locale.GERMANY, "%,d ₫", val.longValue());
    }
}
