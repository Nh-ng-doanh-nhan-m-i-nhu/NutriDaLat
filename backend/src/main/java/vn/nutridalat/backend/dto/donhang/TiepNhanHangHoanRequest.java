package vn.nutridalat.backend.dto.donhang;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record TiepNhanHangHoanRequest(
    @NotEmpty(message = "Danh sách dòng hàng hoàn không được rỗng")
    List<@Valid DongHangHoanRequest> danhSachDongHoan,
    String ghiChuKiemTra
) {}
