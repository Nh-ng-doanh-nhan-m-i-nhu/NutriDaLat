package vn.nutridalat.backend.dto.khachhang;

import java.util.List;

public record TrangKhachHangQuanTriResponse(
        List<TaiKhoanKhachQuanTriResponse> noiDung,
        int trang,
        int kichThuoc,
        int tongSoTrang,
        long tongSoKhach,
        boolean laTrangDau,
        boolean laTrangCuoi,
        long tongHoatDong,
        long tongBiKhoa) {}
