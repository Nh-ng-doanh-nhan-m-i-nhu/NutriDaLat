package vn.nutridalat.backend.service.vanchuyen;

import vn.nutridalat.backend.entity.CauHinhHangVanChuyenEntity;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.entity.PhuongXaEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface CongVanChuyen {

    String maHang();

    String tenHang();

    boolean daCauHinhKhoaEnv();

    default boolean cheDoSandbox() {
        return false;
    }

    KetQuaBaoGiaCong baoGia(YeuCauBaoGiaCong req, CauHinhHangVanChuyenEntity cauHinh);

    KetQuaTaoVanDon taoVanDon(
            DonHangEntity donHang,
            PhuongXaEntity phuongXa,
            ThongSoKienHang kienHang,
            CauHinhHangVanChuyenEntity cauHinh
    );

    void huyVanDon(DonHangEntity donHang, String lyDo, CauHinhHangVanChuyenEntity cauHinh);

    KetQuaTraCuuVanDon traCuuVanDon(DonHangEntity donHang, CauHinhHangVanChuyenEntity cauHinh);

    record YeuCauBaoGiaCong(
            PhuongXaEntity phuongXa,
            String diaChiChiTiet,
            String phuongThucThanhToan,
            ThongSoKienHang kienHang,
            String maDichVuUuTien
    ) {}

    record LuaChonCong(
            String maHangVanChuyen,
            String tenHangVanChuyen,
            String maDichVuVanChuyen,
            String tenDichVuVanChuyen,
            BigDecimal phiVanChuyen,
            String phuongThucTinhPhi,
            String loaiQuyTacPhi,
            BigDecimal khoangCachKm,
            String nguonKhoangCach,
            Long bangPhiVanChuyenId,
            Short soNgayMin,
            Short soNgayMax,
            OffsetDateTime thoiGianGiaoDuKien,
            String moTaDichVu
    ) {}

    record LyDoKhongKhaDung(String maLyDo, String lyDo) {}

    record KetQuaBaoGiaCong(List<LuaChonCong> luaChons, LyDoKhongKhaDung lyDoKhongKhaDung) {
        public static KetQuaBaoGiaCong thanhCong(List<LuaChonCong> luaChons) {
            return new KetQuaBaoGiaCong(luaChons, null);
        }

        public static KetQuaBaoGiaCong khongKhaDung(String maLyDo, String lyDo) {
            return new KetQuaBaoGiaCong(List.of(), new LyDoKhongKhaDung(maLyDo, lyDo));
        }
    }

    record KetQuaTaoVanDon(
            String maVanDonDoiTac,
            String trangThaiDoiTac,
            String trangThaiChuan,
            BigDecimal phiThucTe,
            OffsetDateTime thoiGianGiaoDuKien,
            String duongDanInNhan,
            String duLieuThoJson
    ) {}

    record KetQuaTraCuuVanDon(
            String maVanDonDoiTac,
            String trangThaiDoiTac,
            String trangThaiChuan,
            OffsetDateTime thoiGianGiaoDuKien,
            String duLieuThoJson
    ) {}
}
