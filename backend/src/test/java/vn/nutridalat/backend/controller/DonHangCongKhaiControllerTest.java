package vn.nutridalat.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import vn.nutridalat.backend.dto.donhang.KetQuaDatHangResponse;
import vn.nutridalat.backend.dto.donhang.TaoDonHangRequest;
import vn.nutridalat.backend.repository.PhuongXaRepository;
import vn.nutridalat.backend.repository.TinhThanhRepository;
import vn.nutridalat.backend.service.DonHangService;
import vn.nutridalat.backend.service.VanChuyenService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DonHangCongKhaiControllerTest {
    private final DonHangService donHangService = mock(DonHangService.class);
    private final DonHangCongKhaiController controller = new DonHangCongKhaiController(
            mock(VanChuyenService.class), donHangService, mock(TinhThanhRepository.class), mock(PhuongXaRepository.class));
    private final TaoDonHangRequest yeuCau = new TaoDonHangRequest(
            UUID.randomUUID().toString(), "Khách kiểm thử", "0987654321", 1L, 2L, "Địa chỉ thử nghiệm",
            null, "bao-gia-thu-nghiem", BigDecimal.valueOf(100_000),
            List.of(new TaoDonHangRequest.DongHangDatDto(3L, 1)));

    @Test
    void guiDongThoiTraVeDonCungKhoaDaCommit() {
        taoLoiSql("23505");
        var donDaCommit = new KetQuaDatHangResponse("NDL-TEST", BigDecimal.valueOf(85_000), BigDecimal.valueOf(15_000),
                BigDecimal.valueOf(100_000), "", null, (short) 1, (short) 2);
        when(donHangService.layDonDaDat(yeuCau)).thenReturn(Optional.of(donDaCommit));

        var phanHoi = controller.datHangCod(yeuCau, new MockHttpServletRequest());

        assertEquals(HttpStatus.CREATED, phanHoi.getStatusCode());
        assertEquals(donDaCommit, phanHoi.getBody().duLieu());
    }

    @Test
    void loiUniqueCuaDuLieuKhacDuocNemLai() {
        var loi = taoLoiSql("23505");
        when(donHangService.layDonDaDat(yeuCau)).thenReturn(Optional.empty());

        assertSame(loi, assertThrows(DataIntegrityViolationException.class,
                () -> controller.datHangCod(yeuCau, new MockHttpServletRequest())));
    }

    @Test
    void loiRangBuocKhacKhongDocDonGuiLai() {
        var loi = taoLoiSql("23502");

        assertSame(loi, assertThrows(DataIntegrityViolationException.class,
                () -> controller.datHangCod(yeuCau, new MockHttpServletRequest())));
        verify(donHangService, never()).layDonDaDat(yeuCau);
    }

    private DataIntegrityViolationException taoLoiSql(String sqlState) {
        var loi = new DataIntegrityViolationException("Lỗi kiểm thử", new SQLException("Kiểm thử", sqlState));
        when(donHangService.taoDonHangCod(eq(yeuCau), anyString())).thenThrow(loi);
        return loi;
    }
}
