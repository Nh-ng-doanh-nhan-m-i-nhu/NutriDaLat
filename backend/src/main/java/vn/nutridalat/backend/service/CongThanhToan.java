package vn.nutridalat.backend.service;

import vn.nutridalat.backend.entity.DonHangEntity;

interface CongThanhToan {
    String ma();

    String ten();

    boolean khaDung();

    String taoLienKet(DonHangEntity don);

    KetQua doiSoat(DonHangEntity don);

    record KetQua(TrangThai trangThai, long soTien, String maGiaoDich) {}

    enum TrangThai { DANG_CHO, THAT_BAI, DA_THANH_TOAN }
}
