package vn.nutridalat.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.entity.LichSuDonHangEntity;
import vn.nutridalat.backend.repository.DonHangRepository;
import vn.nutridalat.backend.repository.LichSuDonHangRepository;
import vn.nutridalat.backend.service.VnPayService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cong-khai/thanh-toan/vnpay")
public class ThanhToanVnPayController {

    private final VnPayService vnPayService;
    private final DonHangRepository donHangRepository;
    private final LichSuDonHangRepository lichSuDonHangRepository;

    public ThanhToanVnPayController(
            VnPayService vnPayService,
            DonHangRepository donHangRepository,
            LichSuDonHangRepository lichSuDonHangRepository
    ) {
        this.vnPayService = vnPayService;
        this.donHangRepository = donHangRepository;
        this.lichSuDonHangRepository = lichSuDonHangRepository;
    }

    public record TaoUrlThanhToanRequest(String maDonHang) {}
    public record TaoUrlThanhToanResponse(String paymentUrl, String maDonHang, BigDecimal soTien) {}

    /**
     * API: Tạo URL chuyển sang cổng thanh toán VNPay Sandbox
     */
    @PostMapping("/tao-url")
    public ResponseEntity<PhanHoiApi<TaoUrlThanhToanResponse>> taoUrl(
            @RequestBody TaoUrlThanhToanRequest req,
            HttpServletRequest request
    ) {
        if (req == null || req.maDonHang() == null || req.maDonHang().isBlank()) {
            return ResponseEntity.badRequest().body(PhanHoiApi.thatBai("BAD_REQUEST", "Mã đơn hàng không được để trống"));
        }

        DonHangEntity donHang = donHangRepository.findByMaDonHang(req.maDonHang().trim())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng [" + req.maDonHang() + "]"));

        if ("DA_THANH_TOAN".equals(donHang.getTrangThaiThanhToan())) {
            throw new IllegalStateException("Đơn hàng này đã được thanh toán thành công trước đó!");
        }

        String txnRef = donHang.getMaDonHang() + "_" + System.currentTimeMillis();
        String orderInfo = "Thanh toan don hang NutriDaLat #" + donHang.getMaDonHang();
        String paymentUrl = vnPayService.createPaymentUrl(txnRef, donHang.getTongCod(), orderInfo, request);

        return ResponseEntity.ok(PhanHoiApi.thanhCong(
                new TaoUrlThanhToanResponse(paymentUrl, donHang.getMaDonHang(), donHang.getTongCod()),
                "Khởi tạo liên kết thanh toán VNPay thành công"
        ));
    }

    /**
     * VNPay Return URL: Người dùng thanh toán xong được VNPay redirect về đây.
     * Kiểm tra chữ ký, cập nhật trạng thái đơn hàng, và redirect về Frontend.
     */
    @GetMapping("/return")
    @Transactional
    public void xuLyKetQuaReturn(
            @RequestParam Map<String, String> params,
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        String frontendUrl = vnPayService.getFrontendRedirectUrl();

        // 1. Kiểm tra chữ ký
        if (!vnPayService.isValidSignature(request.getParameterMap())) {
            response.sendRedirect(frontendUrl + "?vnpay=invalid_signature");
            return;
        }

        String txnRef = params.getOrDefault("vnp_TxnRef", "");
        String maDonHang = txnRef.contains("_") ? txnRef.substring(0, txnRef.indexOf('_')) : txnRef;
        String responseCode = params.get("vnp_ResponseCode");
        String transactionStatus = params.get("vnp_TransactionStatus");
        String amountStr = params.get("vnp_Amount");
        String transactionNo = params.get("vnp_TransactionNo");

        DonHangEntity donHang = donHangRepository.findByMaDonHang(maDonHang).orElse(null);
        if (donHang == null) {
            response.sendRedirect(frontendUrl + "?vnpay=order_not_found");
            return;
        }

        boolean thanhCong = "00".equals(responseCode) && "00".equals(transactionStatus);

        donHang.setMaGiaoDichVnpay(transactionNo != null ? transactionNo : txnRef);
        if (thanhCong) {
            donHang.setTrangThaiThanhToan("DA_THANH_TOAN");
            donHang.setThoiDiemThanhToan(OffsetDateTime.now());
            // Tự động chuyển trạng thái đơn hàng sang Đang chuẩn bị vì đã thanh toán online thành công
            if ("CHO_XAC_NHAN".equals(donHang.getTrangThai())) {
                donHang.setTrangThai("DANG_CHUAN_BI");
                donHang.setConfirmedAt(OffsetDateTime.now());
            }

            LichSuDonHangEntity ls = new LichSuDonHangEntity();
            ls.setDonHangId(donHang.getId());
            ls.setTrangThaiCu("CHO_XAC_NHAN");
            ls.setTrangThaiMoi(donHang.getTrangThai());
            ls.setHanhDong("THANH_TOAN_VNPAY_THANH_CONG");
            ls.setNguonThaoTac("VNPAY_GATEWAY");
            ls.setLyDo("Thanh toán trực tuyến VNPay thành công mã GD #" + transactionNo);
            lichSuDonHangRepository.save(ls);

            donHangRepository.save(donHang);
            response.sendRedirect(frontendUrl + "?maDonHang=" + maDonHang + "&vnpay=success&soTien=" + donHang.getTongCod());
        } else {
            donHang.setTrangThaiThanhToan("THAT_BAI");
            donHangRepository.save(donHang);
            response.sendRedirect(frontendUrl + "?maDonHang=" + maDonHang + "&vnpay=failed&code=" + responseCode);
        }
    }

    /**
     * VNPay IPN (Server-to-Server webhook)
     */
    @GetMapping(value = "/ipn", produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public Map<String, String> xuLyIpn(HttpServletRequest request) {
        if (!vnPayService.isValidSignature(request.getParameterMap())) {
            return Map.of("RspCode", "97", "Message", "Invalid signature");
        }

        String txnRef = request.getParameter("vnp_TxnRef");
        String maDonHang = (txnRef != null && txnRef.contains("_")) ? txnRef.substring(0, txnRef.indexOf('_')) : txnRef;
        String responseCode = request.getParameter("vnp_ResponseCode");
        String transactionStatus = request.getParameter("vnp_TransactionStatus");

        DonHangEntity donHang = donHangRepository.findByMaDonHang(maDonHang).orElse(null);
        if (donHang == null) {
            return Map.of("RspCode", "01", "Message", "Order not found");
        }

        boolean thanhCong = "00".equals(responseCode) && "00".equals(transactionStatus);
        if (thanhCong) {
            donHang.setTrangThaiThanhToan("DA_THANH_TOAN");
            donHang.setThoiDiemThanhToan(OffsetDateTime.now());
            if ("CHO_XAC_NHAN".equals(donHang.getTrangThai())) {
                donHang.setTrangThai("DANG_CHUAN_BI");
                donHang.setConfirmedAt(OffsetDateTime.now());
            }
            donHangRepository.save(donHang);
        }

        return Map.of("RspCode", "00", "Message", "Confirm Success");
    }
}
