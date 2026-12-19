package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import vn.nutridalat.backend.service.DonHangService;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/v1/cong-khai/thanh-toan/sepay")
public class SePayVietQrWebhookController {
    private static final Pattern MA_DON = Pattern.compile("(?<![A-Z0-9])NDL-?([0-9]{6})-?([0-9]{5})(?![A-Z0-9])");
    private static final Pattern MA_GIAO_DICH = Pattern.compile("[A-Z0-9][A-Z0-9._/-]{0,63}");
    private static final DateTimeFormatter THOI_GIAN_SEPAY = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);
    private static final ZoneId GIO_VIET_NAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private final DonHangService donHangService;
    private final boolean bat;
    private final byte[] xacThuc;

    public SePayVietQrWebhookController(
            DonHangService donHangService,
            @Value("${nutridalat.vietqr.sepay-webhook-enabled:false}") boolean bat,
            @Value("${nutridalat.vietqr.sepay-webhook-api-key:}") String khoa) {
        this.donHangService = donHangService;
        this.bat = bat && khoa.length() >= 32;
        this.xacThuc = ("Apikey " + khoa).getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping(value = "/thong-bao", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> nhanThongBao(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody SuKien suKien) {
        if (!bat) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if (authorization == null || !MessageDigest.isEqual(xacThuc, authorization.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (!"in".equals(suKien.transferType())) return ketQua("BO_QUA_TIEN_RA");
        if (!suKien.accountNumber().matches("[0-9]{6,19}")) return ketQua("SAI_TAI_KHOAN");

        var ma = MA_DON.matcher(suKien.content().toUpperCase(Locale.ROOT));
        if (!ma.find()) return ketQua("KHONG_CO_MA_DON");
        String maDon = "NDL-" + ma.group(1) + "-" + ma.group(2);
        if (ma.find()) return ketQua("MA_DON_KHONG_RO");

        String maGiaoDich = suKien.referenceCode().strip().toUpperCase(Locale.ROOT);
        if (!MA_GIAO_DICH.matcher(maGiaoDich).matches() || maGiaoDich.startsWith("THU-")) {
            return ketQua("MA_GIAO_DICH_KHONG_HOP_LE");
        }
        OffsetDateTime lucGiaoDich;
        try {
            lucGiaoDich = LocalDateTime.parse(suKien.transactionDate(), THOI_GIAN_SEPAY)
                    .atZone(GIO_VIET_NAM).toOffsetDateTime();
        } catch (DateTimeParseException e) {
            return ketQua("THOI_GIAN_KHONG_HOP_LE");
        }
        return ketQua(donHangService.tuDongDoiSoatVietQr(maDon, suKien.gateway(), suKien.accountNumber(),
                suKien.transferAmount(), maGiaoDich, lucGiaoDich).name());
    }

    private static Map<String, Object> ketQua(String ketQua) {
        return Map.of("success", true, "ketQua", ketQua);
    }

    public record SuKien(
            @NotBlank @Size(max = 32) String gateway,
            @NotBlank @Size(max = 19) String accountNumber,
            @NotBlank @Size(max = 32) String transferType,
            @NotBlank @Size(max = 512) String content,
            @NotBlank @Size(max = 64) String referenceCode,
            @NotBlank @Size(max = 32) String transactionDate,
            @NotNull @Positive BigDecimal transferAmount) {}
}
