package vn.nutridalat.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;
import vn.nutridalat.backend.service.HoTroChatService;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ChatController {

    private static final String KHOA_CHAT = "nutridalat_chat";
    private static final String QUYEN_HO_TRO = "hasAnyRole('ADMIN', 'NHAN_VIEN_BAN_HANG')";

    private final HoTroChatService chatService;

    private final vn.nutridalat.backend.service.KenhChatTrucTiep kenh;
    private final vn.nutridalat.backend.security.DichVuChiTietNguoiDung nguoiDung;

    public ChatController(HoTroChatService chatService, vn.nutridalat.backend.service.KenhChatTrucTiep kenh,
                          vn.nutridalat.backend.security.DichVuChiTietNguoiDung nguoiDung) {
        this.chatService = chatService;
        this.kenh = kenh;
        this.nguoiDung = nguoiDung;
    }

    @PostMapping("/cong-khai/chat/gui-tin-nhan")
    public ResponseEntity<PhanHoiApi<List<HoTroChatService.TinNhanDto>>> guiTinNhan(
            @Valid @RequestBody HoTroChatService.GuiTinNhanRequest req,
            @CookieValue(name = KHOA_CHAT, required = false) String khoaPhien,
            HttpServletRequest servletRequest
    ) {
        String phienChatId = chatService.maPhienTuKhoa(khoaPhien);
        var response = ResponseEntity.ok().cacheControl(CacheControl.noStore());
        if (phienChatId == null) {
            String khoaMoi = chatService.taoKhoaPhien();
            phienChatId = chatService.maPhienTuKhoa(khoaMoi);
            var cookie = ResponseCookie.from(KHOA_CHAT, khoaMoi)
                    .httpOnly(true).secure(servletRequest.isSecure()).sameSite("Strict")
                    .path("/api/v1/cong-khai/chat").maxAge(Duration.ofDays(30)).build();
            response.header(HttpHeaders.SET_COOKIE, cookie.toString());
        }
        var tinNhan = chatService.khachGuiTinNhan(phienChatId, req);
        kenh.coTinMoi(phienChatId);
        return response.body(PhanHoiApi.thanhCong(tinNhan));
    }

    @GetMapping(value = "/cong-khai/chat/truc-tiep", produces = "text/event-stream")
    public ResponseEntity<SseEmitter> theoDoiCuaKhach(@CookieValue(name = KHOA_CHAT, required = false) String khoa) {
        String phien = chatService.maPhienTuKhoa(khoa);
        if (phien == null) return ResponseEntity.noContent().build();
        return moKenh(kenh.mo(phien, () -> true));
    }

    @GetMapping(value = "/quan-tri/chat/truc-tiep", produces = "text/event-stream")
    @PreAuthorize(QUYEN_HO_TRO)
    public ResponseEntity<SseEmitter> theoDoiNhanVien(@AuthenticationPrincipal TaiKhoanPrincipal principal) {
        if (!coQuyenHoTro(principal)) throw new AccessDeniedException("Thiếu phiên nhân viên.");
        return moKenh(kenh.mo(null, () -> {
            var hienTai = nguoiDung.loadUserByUsername(principal.getUsername());
            return hienTai instanceof TaiKhoanPrincipal tk && tk.isEnabled() && !tk.isDoiMatKhauLanDau()
                    && tk.getUpdatedAt().toInstant().toEpochMilli() == principal.getUpdatedAt().toInstant().toEpochMilli()
                    && coQuyenHoTro(tk);
        }));
    }

    @GetMapping("/quan-tri/chat/moc-tin-khach")
    @PreAuthorize(QUYEN_HO_TRO)
    public ResponseEntity<?> mocTinKhach() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(PhanHoiApi.thanhCong(chatService.layMocTinKhach()));
    }

    private ResponseEntity<SseEmitter> moKenh(SseEmitter emitter) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header("X-Accel-Buffering", "no").body(emitter);
    }

    @GetMapping("/cong-khai/chat/lich-su")
    public ResponseEntity<PhanHoiApi<List<HoTroChatService.TinNhanDto>>> layLichSu(
            @RequestParam(name = "phienChatId", required = false) String phienYeuCau,
            @CookieValue(name = KHOA_CHAT, required = false) String khoaPhien,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        String phienChatId = chatService.maPhienTuKhoa(khoaPhien);
        // Màn hình nội bộ đang dùng đường dẫn cũ, ưu tiên quyền nhân viên đã xác thực.
        if (phienYeuCau != null && phienYeuCau.matches(HoTroChatService.DINH_DANG_MA_PHIEN)) {
            if (coQuyenHoTro(principal)) {
                return lichSu(phienYeuCau);
            }
            if (!phienYeuCau.equals(phienChatId)) {
                throw new AccessDeniedException("Phiên chat không thuộc trình duyệt này");
            }
        }
        return lichSu(phienChatId);
    }

    @GetMapping("/quan-tri/chat/lich-su")
    @PreAuthorize(QUYEN_HO_TRO)
    public ResponseEntity<PhanHoiApi<List<HoTroChatService.TinNhanDto>>> layLichSuQuanTri(
            @RequestParam("phienChatId") String phienChatId
    ) {
        return lichSu(phienChatId);
    }

    @GetMapping("/quan-tri/chat/phien-chat")
    @PreAuthorize(QUYEN_HO_TRO)
    public ResponseEntity<PhanHoiApi<List<String>>> danhSachPhienChat() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(PhanHoiApi.thanhCong(chatService.layDanhSachPhienChat()));
    }

    public record NhanVienPhanHoiRequest(
            @NotBlank @Pattern(regexp = HoTroChatService.DINH_DANG_MA_PHIEN) String phienChatId,
            @NotBlank @Size(max = 2000) String noiDung
    ) {}

    @PostMapping("/quan-tri/chat/tra-loi")
    @PreAuthorize(QUYEN_HO_TRO)
    public ResponseEntity<PhanHoiApi<HoTroChatService.TinNhanDto>> nhanVienTraLoi(
            @Valid @RequestBody NhanVienPhanHoiRequest req,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        if (principal == null) {
            throw new AccessDeniedException("Thiếu thông tin tài khoản nhân viên");
        }
        String hoTen = principal.getHoTen();
        String tenNhanVien = hoTen != null && !hoTen.isBlank() ? hoTen : principal.getUsername();
        if (tenNhanVien.codePointCount(0, tenNhanVien.length()) > 100) {
            tenNhanVien = tenNhanVien.substring(0, tenNhanVien.offsetByCodePoints(0, 100));
        }
        var tinNhan = chatService.nhanVienTraLoi(req.phienChatId(), tenNhanVien, req.noiDung());
        kenh.coTinMoi(req.phienChatId());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(PhanHoiApi.thanhCong(tinNhan));
    }

    private ResponseEntity<PhanHoiApi<List<HoTroChatService.TinNhanDto>>> lichSu(String phienChatId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(PhanHoiApi.thanhCong(chatService.layLichSu(phienChatId)));
    }

    private boolean coQuyenHoTro(TaiKhoanPrincipal principal) {
        return principal != null && principal.getAuthorities().stream().anyMatch(quyen ->
                "ROLE_ADMIN".equals(quyen.getAuthority()) || "ROLE_NHAN_VIEN_BAN_HANG".equals(quyen.getAuthority()));
    }
}
