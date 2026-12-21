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
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
        when(mockRepo.save(any(AnhXaDiaGioiVanChuyenEntity.class))).thenAnswer(it -> it.getArgument(0));
        var mapper = new ObjectMapper();
        var feeRequest = new AtomicReference<JsonNode>();
        var wardQuery = new AtomicReference<String>();
        var createCalls = new AtomicInteger();

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/shiip/public-api/v3/master-data/province/all", ex -> reply(ex,
                "{\"code\":200,\"data\":[{\"_id\":123,\"name\":\"Hải Phòng\",\"status\":1}]}"));
        server.createContext("/shiip/public-api/v3/master-data/ward/all-by-province-id", ex -> {
            wardQuery.set(ex.getRequestURI().getQuery());
            reply(ex, """
                    {"code":200,"data":[{"_id":345,"name":"Phường Cát Bi","status":2,"parent_id":123},
                    {"_id":678,"name":"Phường Cát Bi","status":1,"parent_id":123},
                    {"_id":999,"name":"Phường Hải An","status":1,"parent_id":123}]}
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
        } finally {
            server.stop(0);
        }
    }

    private static void reply(HttpExchange exchange, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, body.length);
        try (var stream = exchange.getResponseBody()) {
            stream.write(body);
        }
    }
}