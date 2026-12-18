package vn.nutridalat.backend.dto.donhang;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record TaoDonHangRequest(
    @NotBlank(message = "Khóa chống trùng (idempotency key) không được để trống")
    String khoaIdempotency,

    @NotBlank(message = "Họ tên người nhận không được để trống")
    String hoTenNguoiNhan,

    @NotBlank(message = "Số điện thoại nhận hàng không được để trống")
    String soDienThoai,

    @NotNull(message = "Tỉnh/thành giao hàng không được để trống")
    Long tinhThanhId,

    @NotNull(message = "Phường/xã giao hàng không được để trống")
    Long phuongXaId,

    @NotBlank(message = "Địa chỉ chi tiết (số nhà, tên đường) không được để trống")
    String diaChiChiTiet,

    String ghiChuGiaoHang,

    @NotBlank(message = "Quote Token cước vận chuyển không được để trống")
    String quoteToken,

    @NotNull(message = "Tổng tiền khách hàng đã xác nhận không được để trống")
    BigDecimal tongCodXacNhan,

    String maKhuyenMai,

    String phuongThucThanhToan,

    @NotEmpty(message = "Giỏ hàng phải có ít nhất một sản phẩm")
    List<DongHangDatDto> danhSachDongHang,

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Email(message = "Email nhận xác nhận không hợp lệ")
    @Size(max = 254, message = "Email nhận xác nhận quá dài")
    String emailNhanXacNhan
) {
    public TaoDonHangRequest {
        emailNhanXacNhan = emailNhanXacNhan == null || emailNhanXacNhan.isBlank() ? null : emailNhanXacNhan.strip();
    }

    public TaoDonHangRequest(
        String khoaIdempotency, String hoTenNguoiNhan, String soDienThoai, Long tinhThanhId,
        Long phuongXaId, String diaChiChiTiet, String ghiChuGiaoHang, String quoteToken,
        BigDecimal tongCodXacNhan, String maKhuyenMai, String phuongThucThanhToan, List<DongHangDatDto> danhSachDongHang
    ) {
        this(khoaIdempotency, hoTenNguoiNhan, soDienThoai, tinhThanhId, phuongXaId,
                diaChiChiTiet, ghiChuGiaoHang, quoteToken, tongCodXacNhan, maKhuyenMai,
                phuongThucThanhToan, danhSachDongHang, null);
    }

    public TaoDonHangRequest(
        String khoaIdempotency,
        String hoTenNguoiNhan,
        String soDienThoai,
        Long tinhThanhId,
        Long phuongXaId,
        String diaChiChiTiet,
        String ghiChuGiaoHang,
        String quoteToken,
        BigDecimal tongCodXacNhan,
        List<DongHangDatDto> danhSachDongHang
    ) {
        this(khoaIdempotency, hoTenNguoiNhan, soDienThoai, tinhThanhId, phuongXaId,
             diaChiChiTiet, ghiChuGiaoHang, quoteToken, tongCodXacNhan, null, "COD", danhSachDongHang);
    }

    public record DongHangDatDto(
        @NotNull(message = "Mã biến thể không được để trống")
        Long bienTheId,

        @NotNull(message = "Số lượng đặt không được để trống")
        @Min(value = 1, message = "Số lượng đặt phải lớn hơn 0")
        Integer soLuong
    ) {}
}
