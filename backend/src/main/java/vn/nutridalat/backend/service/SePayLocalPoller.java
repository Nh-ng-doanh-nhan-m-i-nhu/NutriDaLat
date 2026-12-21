package vn.nutridalat.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "nutridalat.vietqr.sepay-poll-enabled", havingValue = "true")
public class SePayLocalPoller {
    private static final Logger LOG = LoggerFactory.getLogger(SePayLocalPoller.class);
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter SEPAY_DATE = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);
    private static final Pattern REF = Pattern.compile("[A-Z0-9][A-Z0-9._/-]{0,63}");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER).build();
    private final ObjectMapper json;
    private final DonHangService orders;
    private final VietQrService vietQr;
    private final String token;
    private final UUID bankAccount;
    private final String accountNo;
    private final String accountName;
    private long resumeAfterNanos;

    public SePayLocalPoller(ObjectMapper json, DonHangService orders, VietQrService vietQr,
            @Value("${nutridalat.vietqr.sepay-poll-token:}") String token,
            @Value("${nutridalat.vietqr.sepay-poll-bank-account-id:}") String bankAccount,
            @Value("${spring.datasource.url:}") String database,
            @Value("${nutridalat.vietqr.live-enabled:false}") boolean live,
            @Value("${nutridalat.vietqr.demo-enabled:false}") boolean demo,
            @Value("${nutridalat.vietqr.sepay-webhook-enabled:false}") boolean webhook,
            @Value("${nutridalat.vietqr.bank-code:}") String bankCode,
            @Value("${nutridalat.vietqr.account-no:}") String accountNo,
            @Value("${nutridalat.vietqr.account-name:}") String accountName) {
        if (!database.startsWith("jdbc:postgresql:") || !live || demo || webhook
                || !"MB".equalsIgnoreCase(bankCode) || !accountNo.matches("[0-9]{6,19}")
                || accountName.isBlank() || !token.matches("[A-Za-z0-9]{64}")) {
            throw new IllegalStateException("SePay polling requires persistent PostgreSQL, live MB and a valid API token; demo/webhook must be off.");
        }
        try {
            this.bankAccount = UUID.fromString(bankAccount);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("SePay polling requires the linked MB account UUID.");
        }
        this.token = token;
        this.accountNo = accountNo;
        this.accountName = accountName;
        this.json = json;
        this.orders = orders;
        this.vietQr = vietQr;
    }

    @Scheduled(initialDelay = 5000, fixedDelayString = "${nutridalat.vietqr.sepay-poll-delay-ms:30000}")
    public void poll() {
        if (resumeAfterNanos != 0 && System.nanoTime() - resumeAfterNanos < 0) return;
        LocalDateTime until = LocalDateTime.now(VIETNAM);
        int page = 1;
        boolean hoanTat = false;
        try {
            var account = docJson(URI.create("https://userapi.sepay.vn/v2/bank-accounts/" + bankAccount));
            if (!dungTaiKhoan(account)) {
                LOG.warn("SePay linked MB account could not be verified.");
                return;
            }
            Thread.sleep(600);
            while (page <= 20) {
                if (page > 1) Thread.sleep(600); // Keep below the provider's IP limit.
                var root = docJson(uri(bankAccount, until, page));
                if (root == null) return;
                var pagination = root.path("meta").path("pagination");
                if (!"success".equals(root.path("status").asText()) || !root.path("data").isArray()
                        || !pagination.path("has_more").isBoolean()
                        || pagination.path("current_page").asInt() != page) {
                    LOG.warn("SePay transaction polling returned an unexpected response.");
                    return;
                }
                for (var transaction : root.path("data")) apply(transaction);
                if (!pagination.path("has_more").asBoolean()) {
                    hoanTat = true;
                    return;
                }
                page++;
            }
            LOG.warn("SePay polling page limit reached; additional transactions require investigation.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException e) {
            LOG.warn("SePay transaction polling did not finish ({}).", e.getClass().getSimpleName());
        } finally {
            vietQr.capNhatKetNoiSePay(hoanTat);
        }
    }

    private JsonNode docJson(URI uri) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json").GET().build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        try (var body = response.body()) {
            if (response.statusCode() != 200) {
                long backoff = response.statusCode() == 401 || response.statusCode() == 403 ? 300 : 60;
                try {
                    backoff = Math.max(backoff, Long.parseLong(response.headers().firstValue("Retry-After").orElse("0")));
                } catch (NumberFormatException ignored) {}
                resumeAfterNanos = System.nanoTime() + Duration.ofSeconds(Math.min(backoff, 3600)).toNanos();
                LOG.warn("SePay polling paused (HTTP {}).", response.statusCode());
                return null;
            }
            byte[] content = body.readNBytes(512 * 1024 + 1);
            if (content.length > 512 * 1024) throw new IOException("SePay response too large");
            return json.readTree(content);
        }
    }

    boolean dungTaiKhoan(JsonNode response) {
        if (response == null || !"success".equals(response.path("status").asText())) return false;
        var data = response.path("data");
        return data.isObject() && bankAccount.toString().equalsIgnoreCase(data.path("id").asText())
                && accountNo.equals(data.path("account_number").asText())
                && NganHangVietQr.tuMa(data.path("bank_code").asText()) == NganHangVietQr.MB
                && data.path("active").asInt() == 1
                && chuanHoaTen(accountName).equals(chuanHoaTen(data.path("account_holder_name").asText()));
    }

    private String chuanHoaTen(String ten) {
        return java.text.Normalizer.normalize(ten, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd').replace('Đ', 'D')
                .strip().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }

    static URI uri(UUID bank, LocalDateTime until, int page) {
        return UriComponentsBuilder.fromUriString("https://userapi.sepay.vn/v2/transactions")
                .queryParam("bank_account_id", bank).queryParam("transfer_type", "in").queryParam("transaction_content", "NDL")
                .queryParam("transaction_date_from", SEPAY_DATE.format(until.minusDays(3)))
                .queryParam("transaction_date_to", SEPAY_DATE.format(until))
                .queryParam("transaction_date_sort", "desc").queryParam("per_page", 100)
                .queryParam("page", page)
                .queryParam("fields", "id,transaction_date,account_number,transfer_type,amount_in,transaction_content,reference_number,bank_brand_name,bank_account_id")
                .queryParam("timestamp_format", "iso8601")
                .build().encode().toUri();
    }

    void apply(JsonNode row) {
        if (!bankAccount.toString().equalsIgnoreCase(row.path("bank_account_id").asText())
                || !"in".equals(row.path("transfer_type").asText())
                || !row.path("amount_in").isIntegralNumber()
                || row.path("amount_in").decimalValue().signum() <= 0
                || !row.path("id").isTextual() || !row.path("reference_number").isTextual()) return;
        String account = row.path("account_number").asText();
        String gateway = row.path("bank_brand_name").asText();
        String content = row.path("transaction_content").asText();
        String reference = row.path("reference_number").asText().strip().toUpperCase(Locale.ROOT);
        if (!account.matches("[0-9]{6,19}") || gateway.length() > 32 || content.length() > 2048
                || !REF.matcher(reference).matches() || reference.startsWith("THU-")) return;
        var cacMa = MaThanhToanVietQr.tachMa(content);
        if (cacMa.size() != 1) return;
        OffsetDateTime date;
        UUID giaoDichId;
        try {
            String id = row.path("id").asText();
            giaoDichId = UUID.fromString(id);
            if (!giaoDichId.toString().equalsIgnoreCase(id)) return;
            String thoiGian = row.path("transaction_date").asText();
            if (!thoiGian.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}(?:\\.[0-9]{1,9})?\\+07:00")) return;
            date = OffsetDateTime.parse(thoiGian, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            if (!date.getOffset().equals(VIETNAM.getRules().getOffset(date.toInstant()))) return;
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return;
        }
        orders.tuDongDoiSoatVietQr(cacMa.get(0), gateway, account,
                row.path("amount_in").decimalValue(), reference, date, giaoDichId);
    }
}
