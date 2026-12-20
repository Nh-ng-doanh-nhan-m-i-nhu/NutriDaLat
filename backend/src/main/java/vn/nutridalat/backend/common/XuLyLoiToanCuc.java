package vn.nutridalat.backend.common;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class XuLyLoiToanCuc {

    private static final Logger log = LoggerFactory.getLogger(XuLyLoiToanCuc.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<PhanHoiApi<Map<String, String>>> xuLyLoiValidation(
            MethodArgumentNotValidException ex) {
        Map<String, String> loiTruong = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            loiTruong.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(PhanHoiApi.thatBai("DU_LIEU_KHONG_HOP_LE", "Dữ liệu đầu vào chưa hợp lệ.", loiTruong));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyLoiXacThuc(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(PhanHoiApi.thatBai("XAC_THUC_THAT_BAI", ex.getMessage(), null));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyKhongCoQuyen() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(PhanHoiApi.thatBai("KHONG_CO_QUYEN", "Bạn không có quyền thực hiện thao tác này.", null));
    }

    @ExceptionHandler(XungDotIdempotencyException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyYeuCauTrungLap(XungDotIdempotencyException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(PhanHoiApi.thatBai("YEU_CAU_TRUNG_LAP", ex.getMessage()));
    }

    @ExceptionHandler(XungDotGiaCuocException.class)
    public ResponseEntity<PhanHoiApi<Map<String, Object>>> xuLyXungDotGiaCuoc(XungDotGiaCuocException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(PhanHoiApi.thatBai("XUNG_DOT_GIA_CUOC", ex.getMessage(), Map.of(
                        "tongCodCu", ex.getTongCodCu(),
                        "tongCodMoi", ex.getTongCodMoi()
                )));
    }

    @ExceptionHandler(QuoteTokenHetHanException.class)
    public ResponseEntity<PhanHoiApi<Map<String, Object>>> xuLyQuoteTokenHetHan(QuoteTokenHetHanException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(PhanHoiApi.thatBai("QUOTE_TOKEN_HET_HAN", ex.getMessage(), Map.of(
                        "yeuCauBaoGiaLai", true
                )));
    }

    @ExceptionHandler(KhongTimThayException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyKhongTimThay(KhongTimThayException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(PhanHoiApi.thatBai("KHONG_TIM_THAY", ex.getMessage(), null));
    }

    @ExceptionHandler(GioiHanTanSuatException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyGioiHanTanSuat(GioiHanTanSuatException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(PhanHoiApi.thatBai("GIOI_HAN_TAN_SUAT", ex.getMessage(), null));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyJsonKhongHopLe() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(PhanHoiApi.thatBai("DU_LIEU_KHONG_HOP_LE", "Dữ liệu yêu cầu không đúng định dạng JSON.", null));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLySaiKieuThamSo() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(PhanHoiApi.thatBai("THAM_SO_KHONG_HOP_LE", "Tham số đầu vào không hợp lệ.", null));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyThamSoKhongHopLe(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(PhanHoiApi.thatBai("THAM_SO_KHONG_HOP_LE", ex.getMessage(), null));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyTrangThaiKhongHopLe(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(PhanHoiApi.thatBai("TRANG_THAI_KHONG_HOP_LE", ex.getMessage(), null));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyLoiHttp(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(PhanHoiApi.thatBai("YEU_CAU_KHONG_THANH_CONG", ex.getReason()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyTepQuaLon() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(PhanHoiApi.thatBai("TEP_QUA_LON", "Dung lượng ảnh vượt quá giới hạn cho phép (tối đa 2MB).", null));
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyThieuPhanMultipart(MissingServletRequestPartException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(PhanHoiApi.thatBai("THIEU_TEP_TAI_LEN", "Thiếu tệp ảnh tải lên (" + ex.getRequestPartName() + ").", null));
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyLoiMultipart(MultipartException ex) {
        log.warn("Loi multipart khi tai tep: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(PhanHoiApi.thatBai("LOI_TAI_TEP", "Không thể đọc tệp ảnh tải lên. Vui lòng kiểm tra định dạng và dung lượng tối đa 2MB.", null));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyXungDotDuLieu(DataIntegrityViolationException ex) {
        if (ex.getCause() instanceof ConstraintViolationException loi
                && ("uq_tai_khoan_email".equals(loi.getConstraintName())
                    || "uq_tai_khoan_email_lower".equals(loi.getConstraintName()))) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(PhanHoiApi.thatBai("EMAIL_DA_DUOC_SU_DUNG", "Email đã được sử dụng."));
        }
        return xuLyLoiHeThong(ex);
    }

    @ExceptionHandler({
            org.springframework.web.context.request.async.AsyncRequestTimeoutException.class,
            org.springframework.web.context.request.async.AsyncRequestNotUsableException.class
    })
    public void xuLyKetNoiBatDongBo(Exception ex, jakarta.servlet.http.HttpServletResponse response) {
        // Kết nối đã đóng hoặc đã gửi header SSE. Không ghi thêm JSON vào luồng.
        if (!response.isCommitted() && ex instanceof org.springframework.web.context.request.async.AsyncRequestTimeoutException) {
            response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
        }
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<PhanHoiApi<Void>> xuLyLoiHeThong(Exception ex) {
        log.error("Loi he thong khong mong doi", ex);
        // SEC-019 / NFR-009: Khong bao gio tra stack trace hay chi tiet noi bo cho client
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(PhanHoiApi.thatBai("LOI_HE_THONG", "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.", null));
    }
}
