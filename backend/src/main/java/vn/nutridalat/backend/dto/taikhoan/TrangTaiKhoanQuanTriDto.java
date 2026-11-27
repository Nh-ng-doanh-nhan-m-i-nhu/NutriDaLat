package vn.nutridalat.backend.dto.taikhoan;

import java.util.List;

public record TrangTaiKhoanQuanTriDto(
        List<TaiKhoanQuanTriDto> content,
        int number,
        int size,
        int totalPages,
        long totalElements,
        boolean first,
        boolean last,
        long tongSoTaiKhoan,
        long soTaiKhoanHoatDong,
        long soTaiKhoanBiKhoa,
        long soQuanTriVien
) {}
