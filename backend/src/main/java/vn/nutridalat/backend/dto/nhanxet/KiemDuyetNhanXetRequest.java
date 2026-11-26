package vn.nutridalat.backend.dto.nhanxet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record KiemDuyetNhanXetRequest(
        @NotBlank
        @Pattern(regexp = "DA_DUYET|TU_CHOI",
                message = "Trạng thái chỉ được là DA_DUYET hoặc TU_CHOI")
        String trangThai,

        @Size(max = 2000, message = "Lý do không được vượt quá 2000 ký tự")
        String lyDoTuChoi
) {
}