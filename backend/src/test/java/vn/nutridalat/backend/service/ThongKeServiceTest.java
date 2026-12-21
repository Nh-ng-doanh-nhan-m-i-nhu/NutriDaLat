package vn.nutridalat.backend.service;

import org.junit.jupiter.api.Test;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.repository.ChiTietDonHangRepository;
import vn.nutridalat.backend.repository.DonHangRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ThongKeServiceTest {
    @Test
    void reportsVietnamCalendarDayWithAnExclusiveNextMidnight() {
        var orders = mock(DonHangRepository.class);
        var items = mock(ChiTietDonHangRepository.class);
        var service = new ThongKeService(orders, items);
        var start = OffsetDateTime.parse("2026-12-21T00:00:00+07:00");
        var end = OffsetDateTime.parse("2026-12-22T00:00:00+07:00");
        var morning = new DonHangEntity();
        morning.setId(1L);
        morning.setCreatedAt(OffsetDateTime.parse("2026-12-20T17:05:00Z"));
        morning.setTrangThai("GIAO_THANH_CONG");
        morning.setTongCod(new BigDecimal("75000"));
        when(orders.findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtAsc(start, end)).thenReturn(List.of(morning));
        when(items.findByDonHangIdIn(List.of(1L))).thenReturn(List.of());

        var report = service.layBaoCao("khoang-ngay", "2026-12-21", "2026-12-21");

        verify(orders).findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtAsc(start, end);
        assertEquals(1L, report.tongDonHang());
        assertEquals("21/12/2026", report.bieuDoDoanhThu().get(0).ngay());
    }
}