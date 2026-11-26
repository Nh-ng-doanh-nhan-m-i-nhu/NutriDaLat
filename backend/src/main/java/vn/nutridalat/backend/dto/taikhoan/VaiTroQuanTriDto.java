package vn.nutridalat.backend.dto.taikhoan;

import java.util.List;

public record VaiTroQuanTriDto(
        Long id,
        String ma,
        String ten,
        String moTa,
        Boolean dangHoatDong,
        List<QuyenQuanTriDto> quyens
) {}
