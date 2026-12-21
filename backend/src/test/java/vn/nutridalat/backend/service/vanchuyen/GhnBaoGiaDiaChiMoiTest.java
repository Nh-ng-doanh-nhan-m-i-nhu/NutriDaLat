package vn.nutridalat.backend.service.vanchuyen;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import vn.nutridalat.backend.config.VanChuyenDaHangProperties;
import vn.nutridalat.backend.entity.AnhXaDiaGioiVanChuyenEntity;
import vn.nutridalat.backend.entity.PhuongXaEntity;
import vn.nutridalat.backend.entity.TinhThanhEntity;
import vn.nutridalat.backend.repository.AnhXaDiaGioiVanChuyenRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GhnBaoGiaDiaChiMoiTest {
    @Test
    void quoteUsesV3DestinationAndKeepsCreationOff() throws Exception {
        var props = new VanChuyenDaHangProperties();
        props.getGhn().setEnabled(true);
        props.getGhn().setSandbox(false);
        props.getGhn().setToken("test-only");
        props.getGhn().setShopId("123456");
        props.getGhn().setFromDistrictId("1591");
        props.getGhn().setFromWardCode("30501");
        assertEquals("118 Cát Bi", props.getKho().getDiaChi());

        var mockRepo = mock(AnhXaDiaGioiVanChuyenRepository.class);
        when(mockRepo.findByPhuongXaIdAndMaHang(11L, "GHN")).thenReturn(Optional.empty());
        var mapper = new ObjectMapper();
        var feeRequest = new AtomicReference<JsonNode>();
        var wardQuery = new AtomicReference<String>();
        var createCalls = new AtomicInteger();

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/shiip/public-api/v3/master-data/province/all", ex -> reply(ex,
                "{\"code\":200,\"data\":[{\"_id\":123,\"name\":\"Hải Phòng\",\"status\":1,\"type\":\"province\",\"parent_id\":1}]}"));
        server.createContext("/shiip/public-api/v3/master-data/ward/all-by-province-id", ex -> {
            wardQuery.set(ex.getRequestURI().getQuery());
            reply(ex, """
                    {"code":200,"data":[{"_id":345,"name":"Phường Cát Bi","status":2,"parent_id":123,"type":"ward"},
                    {"_id":678,"name":"Phường Cát Bi","status":1,"parent_id":123,"type":"ward"},
                    {"_id":999,"name":"Phường Hải An","status":1,"parent_id":123,"type":"ward"}]}
                    """);
        });
        server.createContext("/shiip/public-api/v2/shipping-order/fee", ex -> {
            feeRequest.set(mapper.readTree(ex.getRequestBody()));
            reply(ex, "{\"code\":200,\"data\":{\"total\":15501}}");
        });
        server.createContext("/shiip/public-api/v2/shipping-order/leadtime", ex -> reply(ex, "{\"code\":400}"));
        server.createContext("/shiip/public-api/v2/shipping-order/create", ex -> {
            createCalls.incrementAndGet();
            reply(ex, "{\"code\":500}");
        });
        server.start();
        try {
            props.getGhn().setApiBaseUrl("http://127.0.0.1:" + server.getAddress().getPort());
            var adapter = new GhnCongVanChuyen(props, mockRepo, mapper);
            var tinh = new TinhThanhEntity();
            tinh.setTen("Thành phố Hải Phòng");
            var xa = new PhuongXaEntity();
            xa.setId(11L);
            xa.setTen("Phường Cát Bi");
            xa.setTinhThanh(tinh);
            var parcel = new ThongSoKienHang(500, 20, 15, 10, BigDecimal.ZERO, List.of());
            var kq = adapter.baoGia(new CongVanChuyen.YeuCauBaoGiaCong(xa, "120 Cát Bi", "COD", parcel, "2"), null);

            assertNull(kq.lyDoKhongKhaDung());
            assertEquals(BigDecimal.valueOf(15501), kq.luaChons().getFirst().phiVanChuyen());
            assertEquals("province_id=123&offset=0&limit=200", wardQuery.get());
            assertTrue(feeRequest.get().path("is_new_to_address").asBoolean());
            assertTrue(feeRequest.get().path("to_ward_id_v2").isIntegralNumber());
            assertEquals(678, feeRequest.get().path("to_ward_id_v2").asInt());
            assertEquals(1591, feeRequest.get().path("from_district_id").asInt());
            assertEquals("30501", feeRequest.get().path("from_ward_code").asText());
            assertFalse(feeRequest.get().has("to_district_id"));
            assertTrue(feeRequest.get().path("to_address_v2").asText().startsWith("120 Cát Bi"));

            assertThrows(IllegalStateException.class, () -> adapter.taoVanDon(null, xa, parcel, null));
            assertEquals(0, createCalls.get());
            verify(mockRepo).findByPhuongXaIdAndMaHang(11L, "GHN");
            verifyNoMoreInteractions(mockRepo);
        } finally {
            server.stop(0);
        }
    }

    @Test
    void missingAddressDoesNotCallCatalogOrFee() throws Exception {
        try (var f = new Fixture()) {
            f.assertUnavailable(f.quote(null, "120 Cát Bi"), "THIEU_DIA_CHI_NHAN_HANG");
            f.assertUnavailable(f.quote(f.ward, "  "), "THIEU_DIA_CHI_NHAN_HANG");
            f.ward.setTinhThanh(null);
            f.assertUnavailable(f.quote(f.ward, "120 Cát Bi"), "KHONG_CO_DIA_GIOI_ANH_XA");
            assertEquals(0, f.provinceCalls.get());
            assertEquals(0, f.wardCalls.get());
        }
    }

    @Test
    void ambiguousNormalizedProvincesDoNotRequestWards() throws Exception {
        try (var f = new Fixture()) {
            f.provinces = offset -> f.page(f.province(123, "Hải Phòng"), f.province(124, "Thành phố Hai Phong"));
            f.assertUnavailable(f.quote(), "KHONG_CO_DIA_GIOI_ANH_XA");
            assertEquals(0, f.wardCalls.get());
        }
    }

    @Test
    void ambiguousNormalizedWardsOnDifferentPagesDoNotQuote() throws Exception {
        try (var f = new Fixture()) {
            f.wards = offset -> offset == 0
                    ? f.fullWardPage(0, true)
                    : f.page(f.ward(9999, "Xã Cat Bi", 123));
            f.assertUnavailable(f.quote(), "KHONG_CO_DIA_GIOI_ANH_XA");
            assertEquals(2, f.wardCalls.get());
        }
    }

    @Test
    void wrongProvinceAndMissingParentFailClosed() throws Exception {
        try (var f = new Fixture()) {
            f.wards = offset -> f.page(f.ward(678, "Phường Cát Bi", 124));
            f.assertUnavailable(f.quote(), "KHONG_CO_DIA_GIOI_ANH_XA");
            f.wards = offset -> "{\"code\":200,\"data\":[{\"_id\":678,\"name\":\"Phường Cát Bi\",\"status\":1,\"type\":\"ward\"}]}";
            f.assertUnavailable(f.quote(), "KHONG_CO_DIA_GIOI_ANH_XA");
        }
    }

    @Test
    void bothCatalogsPaginateAndIdenticalIdsAreDeduplicated() throws Exception {
        try (var f = new Fixture()) {
            f.provinces = offset -> offset == 0
                    ? f.fullProvincePage()
                    : f.page(f.province(999, "Tỉnh 999"), f.province(123, "Hải Phòng"));
            f.wards = offset -> offset == 0
                    ? f.fullWardPage(0, false)
                    : f.page(f.ward(1199, "Phường 1199", 123), f.ward(678, "Phường Cát Bi", 123));
            var result = f.quote();
            assertNull(result.lyDoKhongKhaDung());
            assertEquals(BigDecimal.valueOf(15501), result.luaChons().getFirst().phiVanChuyen());
            assertEquals(678, f.feeBody.get().path("to_ward_id_v2").asInt());
            assertEquals(2, f.provinceCalls.get());
            assertEquals(2, f.wardCalls.get());
            assertEquals(1, f.feeCalls.get());
            verify(f.repo, never()).save(any());
        }
    }

    @Test
    void incompleteRepeatedAndConflictingCatalogPagesNeverQuote() throws Exception {
        try (var f = new Fixture()) {
            f.wards = offset -> offset == 0 ? f.fullWardPage(0, true) : "{\"code\":200,\"data\":null}";
            f.assertUnavailable(f.quote(), "KHONG_CO_DIA_GIOI_ANH_XA");
            f.wards = offset -> f.fullWardPage(0, true);
            f.assertUnavailable(f.quote(), "KHONG_CO_DIA_GIOI_ANH_XA");
            f.wards = offset -> offset == 0 ? f.fullWardPage(0, true)
                    : f.page(f.ward(678, "Phường khác", 123));
            f.assertUnavailable(f.quote(), "KHONG_CO_DIA_GIOI_ANH_XA");
            assertEquals(6, f.wardCalls.get());
        }
    }

    @Test
    void endlessCatalogIsBoundedAndDoesNotUsePartialMatch() throws Exception {
        try (var f = new Fixture()) {
            f.wards = offset -> f.fullWardPage(offset, offset == 0);
            f.assertUnavailable(f.quote(), "KHONG_CO_DIA_GIOI_ANH_XA");
            assertEquals(10, f.wardCalls.get());
        }
    }

    @Test
    void staleV3CacheCannotBypassAmbiguousLookup() throws Exception {
        try (var f = new Fixture()) {
            var cached = new AnhXaDiaGioiVanChuyenEntity();
            cached.setMaTinhDoiTac("123");
            cached.setTenTinhDoiTac("Hải Phòng");
            cached.setMaXaDoiTac("678");
            cached.setTenXaDoiTac("Phường Cát Bi");
            when(f.repo.findByPhuongXaIdAndMaHang(11L, "GHN")).thenReturn(Optional.of(cached));
            f.wards = offset -> f.page(f.ward(678, "Phường Cát Bi", 123), f.ward(679, "Cat Bi", 123));
            f.assertUnavailable(f.quote(), "KHONG_CO_DIA_GIOI_ANH_XA");
        }
    }

    @Test
    void outdatedV3CacheStaysUnchangedWhileQuoteUsesNewWardId() throws Exception {
        try (var f = new Fixture()) {
            var cached = new AnhXaDiaGioiVanChuyenEntity();
            cached.setCheDo2Cap(true);
            cached.setMaTinhDoiTac("123");
            cached.setTenTinhDoiTac("Hải Phòng");
            cached.setMaXaDoiTac("999");
            cached.setTenXaDoiTac("Phường Cát Bi");
            when(f.repo.findByPhuongXaIdAndMaHang(11L, "GHN")).thenReturn(Optional.of(cached));

            assertNull(f.quote().lyDoKhongKhaDung());
            assertEquals(678, f.feeBody.get().path("to_ward_id_v2").asInt());
            assertEquals("999", cached.getMaXaDoiTac());
            verify(f.repo, never()).save(any());
        }
    }

    @Test
    void exactPageBoundaryIsVerifiedBeforeQuote() throws Exception {
        try (var f = new Fixture()) {
            f.wards = offset -> offset == 0 ? f.fullWardPage(0, true) : f.page();
            var result = f.quote();
            assertNull(result.lyDoKhongKhaDung());
            assertEquals(2, f.wardCalls.get());
            assertEquals(678, f.feeBody.get().path("to_ward_id_v2").asInt());
        }
    }

    @Test
    void malformedFeeAndHttpErrorNeverReturnRate() throws Exception {
        try (var f = new Fixture()) {
            f.feeResponse = "{\"code\":200,\"data\":{\"total\":\"15501\"}}";
            assertEquals("LOI_KET_NOI_HANG", f.quote().lyDoKhongKhaDung().maLyDo());
            f.feeResponse = "{\"code\":200,\"data\":{\"total\":15501}}";
            f.feeStatus = 500;
            var result = f.quote();
            assertTrue(result.luaChons().isEmpty());
            assertEquals("LOI_KET_NOI_HANG", result.lyDoKhongKhaDung().maLyDo());
        }
    }

    private static class Fixture implements AutoCloseable {
        final ObjectMapper mapper = new ObjectMapper();
        final AnhXaDiaGioiVanChuyenRepository repo = mock(AnhXaDiaGioiVanChuyenRepository.class);
        final AtomicInteger provinceCalls = new AtomicInteger();
        final AtomicInteger wardCalls = new AtomicInteger();
        final AtomicInteger feeCalls = new AtomicInteger();
        final AtomicReference<JsonNode> feeBody = new AtomicReference<>();
        final PhuongXaEntity ward = new PhuongXaEntity();
        final HttpServer server;
        final GhnCongVanChuyen adapter;
        volatile Function<Integer, String> provinces = offset -> page(province(123, "Hải Phòng"));
        volatile Function<Integer, String> wards = offset -> page(ward(678, "Phường Cát Bi", 123));
        volatile String feeResponse = "{\"code\":200,\"data\":{\"total\":15501}}";
        volatile int feeStatus = 200;

        Fixture() throws IOException {
            var props = new VanChuyenDaHangProperties();
            props.getGhn().setEnabled(true);
            props.getGhn().setSandbox(false);
            props.getGhn().setToken("test-only");
            props.getGhn().setShopId("123456");
            var tinh = new TinhThanhEntity();
            tinh.setTen("Thành phố Hải Phòng");
            ward.setId(11L);
            ward.setTen("Phường Cát Bi");
            ward.setTinhThanh(tinh);
            when(repo.findByPhuongXaIdAndMaHang(11L, "GHN")).thenReturn(Optional.empty());
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/shiip/public-api/v3/master-data/province/all", ex -> {
                provinceCalls.incrementAndGet();
                reply(ex, provinces.apply(offset(ex)));
            });
            server.createContext("/shiip/public-api/v3/master-data/ward/all-by-province-id", ex -> {
                wardCalls.incrementAndGet();
                reply(ex, wards.apply(offset(ex)));
            });
            server.createContext("/shiip/public-api/v2/shipping-order/fee", ex -> {
                feeCalls.incrementAndGet();
                feeBody.set(mapper.readTree(ex.getRequestBody()));
                reply(ex, feeResponse, feeStatus);
            });
            server.createContext("/shiip/public-api/v2/shipping-order/leadtime", ex -> reply(ex, "{\"code\":400}"));
            server.start();
            props.getGhn().setApiBaseUrl("http://127.0.0.1:" + server.getAddress().getPort());
            adapter = new GhnCongVanChuyen(props, repo, mapper);
        }

        CongVanChuyen.KetQuaBaoGiaCong quote() {
            return quote(ward, "120 Cát Bi");
        }

        CongVanChuyen.KetQuaBaoGiaCong quote(PhuongXaEntity xa, String address) {
            var parcel = new ThongSoKienHang(500, 20, 15, 10, BigDecimal.ZERO, List.of());
            return adapter.baoGia(new CongVanChuyen.YeuCauBaoGiaCong(xa, address, "COD", parcel, "2"), null);
        }

        void assertUnavailable(CongVanChuyen.KetQuaBaoGiaCong result, String code) {
            assertTrue(result.luaChons().isEmpty());
            assertEquals(code, result.lyDoKhongKhaDung().maLyDo());
            assertEquals(0, feeCalls.get());
            verify(repo, never()).save(any());
        }

        JsonNode province(int id, String name) {
            return mapper.valueToTree(Map.of("_id", id, "name", name, "type", "province", "parent_id", 1, "status", 1));
        }

        JsonNode ward(int id, String name, int parent) {
            return mapper.valueToTree(Map.of("_id", id, "name", name, "type", "ward", "parent_id", parent, "status", 1));
        }

        String page(JsonNode... rows) {
            var data = mapper.createArrayNode();
            for (JsonNode row : rows) {
                data.add(row);
            }
            return mapper.createObjectNode().put("code", 200).set("data", data).toString();
        }

        String fullProvincePage() {
            JsonNode[] rows = new JsonNode[200];
            for (int i = 0; i < rows.length; i++) {
                rows[i] = province(800 + i, "Tỉnh " + (800 + i));
            }
            return page(rows);
        }

        String fullWardPage(int offset, boolean includeMatch) {
            JsonNode[] rows = new JsonNode[200];
            for (int i = 0; i < rows.length; i++) {
                int id = 1000 + offset + i;
                rows[i] = ward(id, "Phường " + id, 123);
            }
            if (includeMatch) {
                rows[0] = ward(678, "Phường Cát Bi", 123);
            }
            return page(rows);
        }

        private static int offset(HttpExchange ex) {
            for (String parameter : ex.getRequestURI().getQuery().split("&")) {
                if (parameter.startsWith("offset=")) {
                    return Integer.parseInt(parameter.substring("offset=".length()));
                }
            }
            throw new IllegalArgumentException("Missing offset");
        }

        @Override
        public void close() {
            server.stop(0);
        }
    }

    private static void reply(HttpExchange exchange, String text) throws IOException {
        reply(exchange, text, 200);
    }

    private static void reply(HttpExchange exchange, String text, int status) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, body.length);
        try (var stream = exchange.getResponseBody()) {
            stream.write(body);
        }
    }
}
