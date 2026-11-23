package vn.nutridalat.backend.common;

public class XungDotIdempotencyException extends RuntimeException {
    public XungDotIdempotencyException() {
        super("Khóa chống tạo đơn trùng đã được dùng. Vui lòng kiểm tra đơn cũ trước khi đặt lại.");
    }
}
