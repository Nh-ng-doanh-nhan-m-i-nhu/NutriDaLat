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
    private static final Pattern ORDER = Pattern.compile("(?<![A-Z0-9])NDL-?([0-9]{6})-?([0-9]{5})(?![A-Z0-9])");
    private static final Pattern REF = Pattern.compile("[A-Z0-9][A-Z0-9._/-]{0,63}");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER).build();
    private final ObjectMapper json;
    private final DonHangService orders;
    private final String token;
    private final UUID bankAccount;
    private long resumeAfterNanos;

    public SePayLocalPoller(ObjectMapper json, DonHangService orders,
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
        this.json = json;
        this.orders = orders;
    }

    @Scheduled(initialDelay = 5000, fixedDelayString = "${nutridalat.vietqr.sepay-poll-delay-ms:30000}")
    public void poll() {
        if (resumeAfterNanos != 0 && System.nanoTime() - resumeAfterNanos < 0) return;
        LocalDateTime until = LocalDateTime.now(VIETNAM);
        int page = 1;
        try {
            while (page <= 20) {
                if (page > 1) Thread.sleep(600); // Keep below the provider's IP limit.
                var request = HttpRequest.newBuilder(uri(bankAccount, until, page))
                        .timeout(Duration.ofSeconds(10)).header("Authorization", "Bearer " + token)
                        .header("Accept", "application/json").GET().build();
                var response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
                try (var body = response.body()) {
                    if (response.statusCode() != 200) {
                        long backoff = response.statusCode() == 401 || response.statusCode() == 403 ? 300 : 60;
                        try {
                            backoff = Math.max(backoff, Long.parseLong(response.headers().firstValue("Retry-After").orElse("0")));
                        } catch (NumberFormatException ignored) {}
                        resumeAfterNanos = System.nanoTime() + Duration.ofSeconds(Math.min(backoff, 3600)).toNanos();
                        LOG.warn("SePay transaction polling paused (HTTP {}).", response.statusCode());
                        return;
                    }
                    byte[] content = body.readNBytes(512 * 1024 + 1);
                    if (content.length > 512 * 1024) throw new IOException("SePay response too large");
                    var root = json.readTree(content);
                    var pagination = root.path("meta").path("pagination");
                    if (!"success".equals(root.path("status").asText()) || !root.path("data").isArray()
                            || !pagination.path("has_more").isBoolean()
                            || pagination.path("current_page").asInt() != page) {
                        LOG.warn("SePay transaction polling returned an unexpected response.");
                        return;
                    }
                    for (var transaction : root.path("data")) apply(transaction);
                    if (!pagination.path("has_more").asBoolean()) return;
                }
                page++;
            }
            LOG.warn("SePay polling page limit reached; reconcile remaining transfers manually.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException e) {
            LOG.warn("SePay transaction polling did not finish ({}).", e.getClass().getSimpleName());
        }
    }

    static URI uri(UUID bank, LocalDateTime until, int page) {
        return UriComponentsBuilder.fromUriString("https://userapi.sepay.vn/v2/transactions")
                .queryParam("bank_account_id", bank).queryParam("transfer_type", "in").queryParam("transaction_content", "NDL")
                .queryParam("transaction_date_from", SEPAY_DATE.format(until.minusDays(3)))
                .queryParam("transaction_date_to", SEPAY_DATE.format(until))
                .queryParam("transaction_date_sort", "desc").queryParam("per_page", 100)
                .queryParam("page", page)
                .queryParam("fields", "transaction_date,account_number,transfer_type,amount_in,transaction_content,reference_number,bank_brand_name,bank_account_id")
                .build().encode().toUri();
    }

    void apply(JsonNode row) {
        if (!bankAccount.toString().equalsIgnoreCase(row.path("bank_account_id").asText())
                || !"in".equals(row.path("transfer_type").asText())
                || !row.path("amount_in").isIntegralNumber()
                || row.path("amount_in").decimalValue().signum() <= 0) return;
        String account = row.path("account_number").asText();
        String gateway = row.path("bank_brand_name").asText();
        String content = row.path("transaction_content").asText();
        String reference = row.path("reference_number").asText().strip().toUpperCase(Locale.ROOT);
        if (!account.matches("[0-9]{6,19}") || gateway.length() > 32 || content.length() > 2048
                || !REF.matcher(reference).matches() || reference.startsWith("THU-")) return;
        var match = ORDER.matcher(content.toUpperCase(Locale.ROOT));
        if (!match.find()) return;
        String order = "NDL-" + match.group(1) + "-" + match.group(2);
        if (match.find()) return;
        OffsetDateTime date;
        try {
            date = LocalDateTime.parse(row.path("transaction_date").asText(), SEPAY_DATE)
                    .atZone(VIETNAM).toOffsetDateTime();
        } catch (DateTimeParseException e) {
            return;
        }
        orders.tuDongDoiSoatVietQr(order, gateway, account, row.path("amount_in").decimalValue(), reference, date);
    }
}
