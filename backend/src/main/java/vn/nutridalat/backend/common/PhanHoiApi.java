package vn.nutridalat.backend.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PhanHoiApi<T>(
        boolean thanhCong,
        String maLoi,
        String thongDiep,
        T duLieu,
        OffsetDateTime thoiGian) {

    public static <T> PhanHoiApi<T> thanhCong(T duLieu) {
        return new PhanHoiApi<>(true, null, "Thành công", duLieu, OffsetDateTime.now(ZoneOffset.UTC));
    }

    public static <T> PhanHoiApi<T> thanhCong(T duLieu, String thongDiep) {
        return new PhanHoiApi<>(true, null, thongDiep, duLieu, OffsetDateTime.now(ZoneOffset.UTC));
    }

    public static <T> PhanHoiApi<T> thatBai(String maLoi, String thongDiep, T chiTiet) {
        return new PhanHoiApi<>(false, maLoi, thongDiep, chiTiet, OffsetDateTime.now(ZoneOffset.UTC));
    }

    public static <T> PhanHoiApi<T> thatBai(String maLoi, String thongDiep) {
        return new PhanHoiApi<>(false, maLoi, thongDiep, null, OffsetDateTime.now(ZoneOffset.UTC));
    }
}
