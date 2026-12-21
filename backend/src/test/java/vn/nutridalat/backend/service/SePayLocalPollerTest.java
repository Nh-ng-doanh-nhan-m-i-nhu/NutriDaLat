package vn.nutridalat.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class SePayLocalPollerTest {
    private static final String BANK = "9720dc2a-419f-4399-8747-e0c7e9e36bc3";
    private static final String ACCOUNT = "0000000001";
    private static final UUID GIAO_DICH = UUID.fromString("9b4ca4a4-8b6c-4b01-8ad9-ec46c640a2a1");
    private final ObjectMapper json = new ObjectMapper();
    private final DonHangService orders = mock(DonHangService.class);

    private SePayLocalPoller poller(String db) {
        return new SePayLocalPoller(json, orders, mock(VietQrService.class), "a".repeat(64), BANK, db,
                true, false, false, "MB", ACCOUNT, "TEST FIXTURE");
    }

    @Test void passesIncomingBankDataToExistingReconciliation() {
        poller("jdbc:postgresql://localhost/test").apply(row());
        verify(orders).tuDongDoiSoatVietQr("NDL-261219-00001", "MBBank", ACCOUNT,
                BigDecimal.valueOf(60000), "BANK123", OffsetDateTime.parse("2026-12-19T16:30:00+07:00"), GIAO_DICH);
    }

    @Test void rejectsForeignOutgoingAmbiguousAndMalformedTransactions() {
        var p = poller("jdbc:postgresql://localhost/test");
        p.apply(row().put("bank_account_id", "different"));
        p.apply(row().put("transfer_type", "out"));
        p.apply(row().put("amount_in", "60000"));
        p.apply(row().put("transaction_content", "NDL26121900001 NDL26121900002"));
        p.apply(row().put("transaction_date", "2026-02-31 00:00:00"));
        p.apply(row().put("reference_number", "THU-123"));
        p.apply(row().put("id", "not-a-uuid"));
        p.apply(row().put("transaction_date", "2026-12-19T09:30:00Z"));
        p.apply(row().put("transaction_content", "XNDLP" + "A".repeat(21)));
        p.apply(row().put("transaction_content", "NDLP" + "A".repeat(21) + " NDL26121900001"));
        verifyNoInteractions(orders);
    }

    @Test void restrictsApiToIncomingLinkedAccountAndRecentWindow() {
        var uri = SePayLocalPoller.uri(UUID.fromString(BANK), LocalDateTime.parse("2026-12-19T16:30:00"), 2);
        assertThat(uri.getHost()).isEqualTo("userapi.sepay.vn");
        assertThat(uri.getQuery()).contains("bank_account_id=" + BANK, "transfer_type=in",
                "transaction_date_from=2026-12-16 16:30:00", "page=2", "timestamp_format=iso8601", "fields=id,");
    }

    @Test void sendsExactNewPaymentReferenceAndStableProviderIdentity() {
        String ma = "NDLP" + "A".repeat(21);
        poller("jdbc:postgresql://localhost/test").apply(row().put("transaction_content", "Thanh toan " + ma.toLowerCase(java.util.Locale.ROOT) + " FT123"));
        verify(orders).tuDongDoiSoatVietQr(ma, "MBBank", ACCOUNT,
                BigDecimal.valueOf(60000), "BANK123", OffsetDateTime.parse("2026-12-19T16:30:00+07:00"), GIAO_DICH);
    }

    @Test void verifiesLinkedActiveBankBeforeOfferingRealQr() {
        var p = poller("jdbc:postgresql://localhost/test");
        var data = json.createObjectNode().put("id", BANK).put("account_number", ACCOUNT)
                .put("bank_code", "MB").put("active", 1).put("account_holder_name", "TEST FIXTURE");
        var response = json.createObjectNode().put("status", "success").set("data", data);
        assertThat(p.dungTaiKhoan(response)).isTrue();
        data.put("bank_code", "ACB");
        assertThat(p.dungTaiKhoan(response)).isFalse();
        data.put("bank_code", "MB").put("active", 0);
        assertThat(p.dungTaiKhoan(response)).isFalse();
        data.put("active", 1).put("account_number", "0000000002");
        assertThat(p.dungTaiKhoan(response)).isFalse();
    }

    @Test void refusesVolatileDatabase() {
        assertThatThrownBy(() -> poller("jdbc:h2:mem:test")).isInstanceOf(IllegalStateException.class);
    }

    private com.fasterxml.jackson.databind.node.ObjectNode row() {
        return json.createObjectNode().put("id", GIAO_DICH.toString()).put("bank_account_id", BANK).put("transfer_type", "in")
                .put("amount_in", 60000).put("account_number", ACCOUNT).put("bank_brand_name", "MBBank")
                .put("transaction_content", "Thanh toan NDL26121900001").put("reference_number", "bank123")
                .put("transaction_date", "2026-12-19T16:30:00+07:00");
    }
}
