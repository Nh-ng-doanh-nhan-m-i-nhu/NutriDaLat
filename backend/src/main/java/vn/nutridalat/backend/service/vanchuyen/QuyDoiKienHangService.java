package vn.nutridalat.backend.service.vanchuyen;

import org.springframework.stereotype.Service;
import vn.nutridalat.backend.dto.donhang.TaoDonHangRequest;
import vn.nutridalat.backend.entity.BienTheSanPhamEntity;
import vn.nutridalat.backend.entity.ChiTietDonHangEntity;
import vn.nutridalat.backend.repository.BienTheSanPhamRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class QuyDoiKienHangService {

    private static final int KHOI_LUONG_MAC_DINH_GRAM = 250;
    private static final int KHOI_LUONG_BAO_BI_GRAM = 100;
    private static final int KHOI_LUONG_TOI_THIEU_GRAM = 200;
    private static final int DAI_MAC_DINH_CM = 15;
    private static final int RONG_MAC_DINH_CM = 12;
    private static final int CAO_MAC_DINH_CM = 8;

    private final BienTheSanPhamRepository bienTheRepository;

    public QuyDoiKienHangService(BienTheSanPhamRepository bienTheRepository) {
        this.bienTheRepository = bienTheRepository;
    }

    public ThongSoKienHang quyDoiTuYeuCauDatHang(List<TaoDonHangRequest.DongHangDatDto> danhSachDongHang) {
        if (danhSachDongHang == null || danhSachDongHang.isEmpty()) {
            return kienHangMacDinh();
        }
        int tongKhoiLuongHang = 0;
        int maxDai = DAI_MAC_DINH_CM;
        int maxRong = RONG_MAC_DINH_CM;
        int tongCao = 0;
        BigDecimal tongGiaTri = BigDecimal.ZERO;
        List<ThongSoKienHang.SanPhamKienHang> chiTiet = new ArrayList<>();

        for (TaoDonHangRequest.DongHangDatDto item : danhSachDongHang) {
            BienTheSanPhamEntity bt = bienTheRepository.findById(item.bienTheId()).orElse(null);
            int soLuong = item.soLuong() != null && item.soLuong() > 0 ? item.soLuong() : 1;
            int gram = bt != null && bt.getKhoiLuongGram() != null && bt.getKhoiLuongGram() > 0
                    ? bt.getKhoiLuongGram() : KHOI_LUONG_MAC_DINH_GRAM;
            int dai = bt != null && bt.getChieuDaiCm() != null && bt.getChieuDaiCm() > 0
                    ? bt.getChieuDaiCm() : DAI_MAC_DINH_CM;
            int rong = bt != null && bt.getChieuRongCm() != null && bt.getChieuRongCm() > 0
                    ? bt.getChieuRongCm() : RONG_MAC_DINH_CM;
            int cao = bt != null && bt.getChieuCaoCm() != null && bt.getChieuCaoCm() > 0
                    ? bt.getChieuCaoCm() : CAO_MAC_DINH_CM;
            BigDecimal gia = bt != null && bt.getGiaBan() != null ? bt.getGiaBan() : BigDecimal.ZERO;

            tongKhoiLuongHang += gram * soLuong;
            maxDai = Math.max(maxDai, dai);
            maxRong = Math.max(maxRong, rong);
            tongCao += cao * Math.min(soLuong, 5);
            tongGiaTri = tongGiaTri.add(gia.multiply(BigDecimal.valueOf(soLuong)));

            String tenSp = bt != null && bt.getSanPham() != null
                    ? bt.getSanPham().getTen() + " (" + bt.getTenBienThe() + ")"
                    : (bt != null ? bt.getTenBienThe() : "Đặc sản NutriDaLat");
            String sku = bt != null ? bt.getSku() : "NDL-ITEM";
            chiTiet.add(new ThongSoKienHang.SanPhamKienHang(tenSp, sku, soLuong, gram, gia));
        }

        int tongGram = Math.max(KHOI_LUONG_TOI_THIEU_GRAM, tongKhoiLuongHang + KHOI_LUONG_BAO_BI_GRAM);
        int chieuCaoHop = Math.max(10, Math.min(60, tongCao + 2));
        return new ThongSoKienHang(tongGram, maxDai, maxRong, chieuCaoHop, tongGiaTri, chiTiet);
    }

    public ThongSoKienHang quyDoiTuChiTietDon(List<ChiTietDonHangEntity> chiTiets, BigDecimal tienHang) {
        if (chiTiets == null || chiTiets.isEmpty()) {
            return new ThongSoKienHang(300, DAI_MAC_DINH_CM, RONG_MAC_DINH_CM, 10,
                    tienHang != null ? tienHang : BigDecimal.ZERO, List.of());
        }
        int tongKhoiLuongHang = 0;
        int maxDai = DAI_MAC_DINH_CM;
        int maxRong = RONG_MAC_DINH_CM;
        int tongCao = 0;
        List<ThongSoKienHang.SanPhamKienHang> chiTiet = new ArrayList<>();

        for (ChiTietDonHangEntity ct : chiTiets) {
            BienTheSanPhamEntity bt = bienTheRepository.findById(ct.getBienTheSanPhamId()).orElse(null);
            int soLuong = ct.getSoLuong() != null && ct.getSoLuong() > 0 ? ct.getSoLuong() : 1;
            int gram = bt != null && bt.getKhoiLuongGram() != null && bt.getKhoiLuongGram() > 0
                    ? bt.getKhoiLuongGram() : KHOI_LUONG_MAC_DINH_GRAM;
            int dai = bt != null && bt.getChieuDaiCm() != null && bt.getChieuDaiCm() > 0
                    ? bt.getChieuDaiCm() : DAI_MAC_DINH_CM;
            int rong = bt != null && bt.getChieuRongCm() != null && bt.getChieuRongCm() > 0
                    ? bt.getChieuRongCm() : RONG_MAC_DINH_CM;
            int cao = bt != null && bt.getChieuCaoCm() != null && bt.getChieuCaoCm() > 0
                    ? bt.getChieuCaoCm() : CAO_MAC_DINH_CM;

            tongKhoiLuongHang += gram * soLuong;
            maxDai = Math.max(maxDai, dai);
            maxRong = Math.max(maxRong, rong);
            tongCao += cao * Math.min(soLuong, 5);
            chiTiet.add(new ThongSoKienHang.SanPhamKienHang(
                    ct.getTenSanPhamSnapshot() + " - " + ct.getTenBienTheSnapshot(),
                    ct.getSkuSnapshot(),
                    soLuong,
                    gram,
                    ct.getDonGia()
            ));
        }

        int tongGram = Math.max(KHOI_LUONG_TOI_THIEU_GRAM, tongKhoiLuongHang + KHOI_LUONG_BAO_BI_GRAM);
        int chieuCaoHop = Math.max(10, Math.min(60, tongCao + 2));
        return new ThongSoKienHang(tongGram, maxDai, maxRong, chieuCaoHop,
                tienHang != null ? tienHang : BigDecimal.ZERO, chiTiet);
    }

    public ThongSoKienHang kienHangMacDinh() {
        return new ThongSoKienHang(300, DAI_MAC_DINH_CM, RONG_MAC_DINH_CM, 10, BigDecimal.ZERO, List.of());
    }
}
