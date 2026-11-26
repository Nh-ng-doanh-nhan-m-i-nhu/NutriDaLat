package vn.nutridalat.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.service.HoTroChatService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ChatController {

    private final HoTroChatService chatService;

    public ChatController(HoTroChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * Khách hàng gửi tin nhắn tư vấn
     */
    @PostMapping("/cong-khai/chat/gui-tin-nhan")
    public ResponseEntity<PhanHoiApi<List<HoTroChatService.TinNhanDto>>> guiTinNhan(
            @RequestBody HoTroChatService.GuiTinNhanRequest req
    ) {
        List<HoTroChatService.TinNhanDto> lichSu = chatService.khachGuiTinNhan(req);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(lichSu));
    }

    /**
     * Khách hàng lấy toàn bộ lịch sử đoạn chat của phiên
     */
    @GetMapping("/cong-khai/chat/lich-su")
    public ResponseEntity<PhanHoiApi<List<HoTroChatService.TinNhanDto>>> layLichSu(
            @RequestParam("phienChatId") String phienChatId
    ) {
        List<HoTroChatService.TinNhanDto> lichSu = chatService.layLichSu(phienChatId);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(lichSu));
    }

    /**
     * Nhân viên/Admin xem danh sách các phiên chat
     */
    @GetMapping("/quan-tri/chat/phien-chat")
    @PreAuthorize("hasAnyRole('ADMIN', 'NHAN_VIEN_BAN_HANG')")
    public ResponseEntity<PhanHoiApi<List<String>>> danhSachPhienChat() {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(chatService.layDanhSachPhienChat()));
    }

    public record NhanVienPhanHoiRequest(String phienChatId, String tenNhanVien, String noiDung) {}

    /**
     * Nhân viên/Admin gửi câu trả lời tư vấn cho khách
     */
    @PostMapping("/quan-tri/chat/tra-loi")
    @PreAuthorize("hasAnyRole('ADMIN', 'NHAN_VIEN_BAN_HANG')")
    public ResponseEntity<PhanHoiApi<HoTroChatService.TinNhanDto>> nhanVienTraLoi(
            @RequestBody NhanVienPhanHoiRequest req
    ) {
        var res = chatService.nhanVienTraLoi(req.phienChatId(), req.tenNhanVien(), req.noiDung());
        return ResponseEntity.ok(PhanHoiApi.thanhCong(res));
    }
}
