package vn.nutridalat.backend.dto.sanpham;

import java.math.BigDecimal;

public record BienTheCongKhaiResponse(
    Long id,
    String sku,
    String tenBienThe,
    String quyCach,
    BigDecimal giaBan,
    boolean conHang // SEC-012: tuyệt đối không để lộ số lượng tồn kho chính xác ra client
) {}
