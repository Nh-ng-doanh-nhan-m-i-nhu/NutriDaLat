package vn.nutridalat.backend.dto.donhang;

import jakarta.validation.constraints.NotBlank;

public record XuLyDonHangRequest(
    @NotBlank(message = "Lý do thao tác không được để trống (BR-018)")
    String lyDo
) {}
