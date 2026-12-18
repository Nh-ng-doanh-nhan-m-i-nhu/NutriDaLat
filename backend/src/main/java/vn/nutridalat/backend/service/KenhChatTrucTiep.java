package vn.nutridalat.backend.service;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class KenhChatTrucTiep {
    private final CopyOnWriteArrayList<KetNoi> cacKetNoi = new CopyOnWriteArrayList<>();

    public synchronized SseEmitter mo(String phienChatId, BooleanSupplier conQuyen) {
        if (cacKetNoi.size() >= 100) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Kênh hỗ trợ đang bận.");
        }
        var emitter = new SseEmitter(55_000L);
        var ketNoi = new KetNoi(phienChatId, conQuyen, emitter);
        emitter.onCompletion(() -> cacKetNoi.remove(ketNoi));
        emitter.onError(err -> cacKetNoi.remove(ketNoi));
        emitter.onTimeout(() -> dong(ketNoi));
        cacKetNoi.add(ketNoi);
        gui(ketNoi, "san-sang");
        return emitter;
    }

    public void coTinMoi(String phienChatId) {
        for (KetNoi ketNoi : cacKetNoi) {
            // Nhân viên quan sát hộp thư đến; khách chỉ nhận tín hiệu của đúng phiên cookie.
            if (ketNoi.phienChatId() == null || Objects.equals(ketNoi.phienChatId(), phienChatId)) {
                gui(ketNoi, "co-tin-moi");
            }
        }
    }

    private void gui(KetNoi ketNoi, String ten) {
        try {
            if (!ketNoi.conQuyen().getAsBoolean()) {
                dong(ketNoi);
                return;
            }
            ketNoi.emitter().send(SseEmitter.event().name(ten).data("1"));
        } catch (IOException | RuntimeException err) {
            dong(ketNoi);
        }
    }

    private void dong(KetNoi ketNoi) {
        cacKetNoi.remove(ketNoi);
        ketNoi.emitter().complete();
    }

    private record KetNoi(String phienChatId, BooleanSupplier conQuyen, SseEmitter emitter) {}
}
