package vn.nutridalat.backend.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VietQrServiceTest {

    @Test
    void payloadChuaTaiKhoanSoTienNoiDungVaCrc() {
        String payload = VietQrService.taoPayload("0123456789012", "79000", "NDLTEST001");

        assertTrue(payload.startsWith("00020101021238"));
        assertTrue(payload.contains("0010A00000072701270006970407011301234567890120208QRIBFTTA"));
        assertTrue(payload.contains("53037045405790005802VN62140810NDLTEST0016304"));
        assertEquals(VietQrService.crc16(payload.substring(0, payload.length() - 4)),
                payload.substring(payload.length() - 4));
        assertEquals("29B1", VietQrService.crc16("123456789"));
    }
}
