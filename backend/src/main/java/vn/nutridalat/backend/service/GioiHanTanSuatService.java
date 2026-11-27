package vn.nutridalat.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vn.nutridalat.backend.common.GioiHanTanSuatException;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Giới hạn tần suất yêu cầu theo cửa sổ trượt (SEC-012, FR-018).
 */
@Service
public class GioiHanTanSuatService {

    private final ConcurrentHashMap<String, Deque<Instant>> boDemTheoKhoa = new ConcurrentHashMap<>();
    private final int maxRequestsLienHe;
    private final long windowSecondsLienHe;

    public GioiHanTanSuatService(
            @Value("${nutridalat.rate-limit.lien-he.max-requests:5}") int maxRequestsLienHe,
            @Value("${nutridalat.rate-limit.lien-he.window-seconds:60}") long windowSecondsLienHe
    ) {
        this.maxRequestsLienHe = Math.max(1, maxRequestsLienHe);
        this.windowSecondsLienHe = Math.max(1, windowSecondsLienHe);
    }

    public void kiemTraGuiLienHe(String clientKey) {
        kiemTraVaGhiNhan("lien-he:" + clientKey, maxRequestsLienHe, windowSecondsLienHe,
                "Bạn đã gửi quá nhiều yêu cầu liên hệ trong thời gian ngắn. Vui lòng thử lại sau.");
    }

    public void kiemTraVaGhiNhan(String khoa, int gioiHan, long cuaSoGiay, String thongDiepLoi) {
        Instant hienTai = Instant.now();
        Instant mocHetHan = hienTai.minusSeconds(cuaSoGiay);
        Deque<Instant> hangDoi = boDemTheoKhoa.computeIfAbsent(khoa, k -> new ArrayDeque<>());

        synchronized (hangDoi) {
            while (!hangDoi.isEmpty() && hangDoi.peekFirst().isBefore(mocHetHan)) {
                hangDoi.pollFirst();
            }
            if (hangDoi.size() >= gioiHan) {
                throw new GioiHanTanSuatException(thongDiepLoi);
            }
            hangDoi.addLast(hienTai);
        }
    }

    public void xoaBoDem() {
        boDemTheoKhoa.clear();
    }
}
