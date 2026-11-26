package vn.nutridalat.backend.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;

@Service
public class VnPayService {

    private static final DateTimeFormatter VNP_DATE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Value("${vnpay.tmn-code:NUTRIDALAT}")
    private String tmnCode;

    @Value("${vnpay.hash-secret:NUTRIDALATHASHSECRET2026TESTKEY}")
    private String hashSecret;

    @Value("${vnpay.pay-url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}")
    private String payUrl;

    @Value("${vnpay.return-url:http://localhost:8080/api/v1/cong-khai/thanh-toan/vnpay/return}")
    private String returnUrl;

    @Value("${vnpay.frontend-redirect-url:http://localhost:5173/ket-qua-dat-hang}")
    private String frontendRedirectUrl;

    public boolean isConfigured() {
        return tmnCode != null && !tmnCode.isBlank()
                && hashSecret != null && !hashSecret.isBlank();
    }

    public String createPaymentUrl(String txnRef, BigDecimal amount, String orderInfo, HttpServletRequest request) {
        if (!isConfigured()) {
            throw new IllegalStateException("Cấu hình VNPay Sandbox chưa hoàn tất.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền thanh toán phải lớn hơn 0.");
        }

        TreeMap<String, String> params = new TreeMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", tmnCode);

        // VNPAY quy định số tiền nhân 100 (bỏ dấu thập phân)
        long vnpAmount = amount.multiply(BigDecimal.valueOf(100)).longValue();
        params.put("vnp_Amount", String.valueOf(vnpAmount));
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", txnRef);
        params.put("vnp_OrderInfo", orderInfo != null ? orderInfo : "Thanh toan don hang NutriDaLat " + txnRef);
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", returnUrl);
        params.put("vnp_IpAddr", getClientIp(request));
        params.put("vnp_CreateDate", LocalDateTime.now().format(VNP_DATE));
        params.put("vnp_ExpireDate", LocalDateTime.now().plusMinutes(15).format(VNP_DATE));

        String query = buildQuery(params);
        String secureHash = hmacSHA512(hashSecret, query);
        return payUrl + "?" + query + "&vnp_SecureHash=" + secureHash;
    }

    public boolean isValidSignature(Map<String, String[]> requestParams) {
        String receivedHash = first(requestParams, "vnp_SecureHash");
        if (receivedHash == null || receivedHash.isBlank() || !isConfigured()) {
            return false;
        }

        TreeMap<String, String> params = new TreeMap<>();
        requestParams.forEach((key, values) -> {
            if (key.startsWith("vnp_") && !key.equals("vnp_SecureHash") && !key.equals("vnp_SecureHashType")
                    && values != null && values.length > 0 && values[0] != null) {
                params.put(key, values[0]);
            }
        });

        String expected = hmacSHA512(hashSecret, buildQuery(params));
        return constantTimeEquals(expected, receivedHash);
    }

    public String getFrontendRedirectUrl() {
        return frontendRedirectUrl;
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) return "127.0.0.1";
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }

    private static String first(Map<String, String[]> values, String key) {
        String[] value = values.get(key);
        return value == null || value.length == 0 ? null : value[0];
    }

    private static String buildQuery(TreeMap<String, String> params) {
        StringBuilder result = new StringBuilder();
        params.forEach((key, value) -> {
            if (value == null || value.isEmpty()) return;
            if (result.length() > 0) result.append('&');
            result.append(URLEncoder.encode(key, StandardCharsets.US_ASCII));
            result.append('=');
            result.append(URLEncoder.encode(value, StandardCharsets.UTF_8));
        });
        return result.toString();
    }

    private static String hmacSHA512(String key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) hex.append(String.format("%02x", b & 0xff));
            return hex.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Lỗi tạo chữ ký VNPay SHA512", ex);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        return java.security.MessageDigest.isEqual(
                a.toLowerCase().getBytes(StandardCharsets.US_ASCII),
                b.toLowerCase().getBytes(StandardCharsets.US_ASCII)
        );
    }
}
