package vn.nutridalat.backend.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.entity.TinNhanChatEntity;
import vn.nutridalat.backend.repository.TinNhanChatRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Service
public class HoTroChatService {

    public static final String DINH_DANG_MA_PHIEN = "[0-9a-f]{64}";
    private static final String DINH_DANG_KHOA_PHIEN = "[A-Za-z0-9_-]{43}";

    private final SecureRandom secureRandom = new SecureRandom();
    private final TinNhanChatRepository repository;

    public HoTroChatService(TinNhanChatRepository repository) {
        this.repository = repository;
    }

    public record TinNhanDto(
            Long id,
            String phienChatId,
            String tenNguoiGui,
            String vaiTroNguoiGui,
            String noiDung,
            OffsetDateTime createdAt
    ) {}

    public record GuiTinNhanRequest(
            @Size(max = 100) String tenNguoiGui,
            @NotBlank @Size(max = 2000) String noiDung
    ) {}

    public String taoKhoaPhien() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String maPhienTuKhoa(String khoaPhien) {
        if (khoaPhien == null || !khoaPhien.matches(DINH_DANG_KHOA_PHIEN)) {
            return null;
        }
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(khoaPhien.getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Thiếu thuật toán SHA-256", ex);
        }
    }

    public List<TinNhanDto> layLichSu(String phienChatId) {
        if (phienChatId == null || !phienChatId.matches(DINH_DANG_MA_PHIEN)) {
            return List.of();
        }
        return repository.findByPhienChatIdOrderByCreatedAtAscIdAsc(phienChatId)
                .stream()
                .map(t -> new TinNhanDto(t.getId(), t.getPhienChatId(), t.getTenNguoiGui(), t.getVaiTroNguoiGui(), t.getNoiDung(), t.getCreatedAt()))
                .toList();
    }

    @Transactional
    public List<TinNhanDto> khachGuiTinNhan(String phienId, GuiTinNhanRequest req) {
        if (req.noiDung() == null || req.noiDung().isBlank()) {
            throw new IllegalArgumentException("Nội dung tin nhắn không được để trống");
        }
        String ten = (req.tenNguoiGui() != null && !req.tenNguoiGui().isBlank())
                ? req.tenNguoiGui().trim()
                : "Khách hàng";

        // 1. Lưu tin nhắn của khách
        TinNhanChatEntity userMsg = new TinNhanChatEntity(phienId, ten, "KHACH_HANG", req.noiDung().trim());
        repository.save(userMsg);

        // 2. Tự động phản hồi thông minh dựa trên kiến thức đặc sản Đà Lạt
        String cauTraLoiBot = sinhCauTraLoiTuDong(req.noiDung().trim());
        if (cauTraLoiBot != null) {
            TinNhanChatEntity botMsg = new TinNhanChatEntity(phienId, "Trợ lý NutriDaLat", "TRO_LY_AI", cauTraLoiBot);
            repository.save(botMsg);
        }

        return layLichSu(phienId);
    }

    @Transactional
    public TinNhanDto nhanVienTraLoi(String phienChatId, String tenNhanVien, String noiDung) {
        if (noiDung == null || noiDung.isBlank()) {
            throw new IllegalArgumentException("Nội dung phản hồi không được để trống");
        }
        if (phienChatId == null || !phienChatId.matches(DINH_DANG_MA_PHIEN)
                || !repository.existsByPhienChatId(phienChatId)) {
            throw new IllegalArgumentException("Phiên chat không tồn tại");
        }
        TinNhanChatEntity staffMsg = new TinNhanChatEntity(
                phienChatId.trim(),
                tenNhanVien != null ? tenNhanVien : "Chuyên viên NutriDaLat",
                "TU_VAN_VIEN",
                noiDung.trim()
        );
        TinNhanChatEntity saved = repository.save(staffMsg);
        return new TinNhanDto(saved.getId(), saved.getPhienChatId(), saved.getTenNguoiGui(),
                saved.getVaiTroNguoiGui(), saved.getNoiDung(), saved.getCreatedAt());
    }

    public List<TinNhanChatRepository.MocTinKhach> layMocTinKhach() {
        return repository.layMocTinKhach();
    }

    public List<String> layDanhSachPhienChat() {
        return repository.findRecentPhienChatIds();
    }

    private String sinhCauTraLoiTuDong(String message) {
        String lower = message.toLowerCase(Locale.ROOT);

        if (lower.contains("chào") || lower.equals("hi") || lower.contains("hello") || lower.contains("tư vấn")) {
            return "Dạ NutriDaLat xin chào quý khách! Em là trợ lý tư vấn đặc sản Đà Lạt. Quý khách đang quan tâm đến Trà Oolong, Cà phê Cầu Đất, Bột Matcha, Hồng treo gió hay Hạt dinh dưỡng ạ?";
        }
        if (lower.contains("cà phê") || lower.contains("cafe") || lower.contains("cầu đất")) {
            return "Cà phê NutriDaLat được thu hoạch từ vùng cao Cầu Đất (độ cao trên 1.500m), gồm 100% Arabica Cầu Đất thượng hạng (hương thơm thanh khiết, vị chua thanh tự nhiên) và dòng Robusta Honey phối trộn đậm đà. Quý khách thích vị nhẹ nhàng hương hoa hay đậm vị truyền thống ạ?";
        }
        if (lower.contains("matcha") || lower.contains("trà xanh")) {
            return "Bột Matcha NutriDaLat được nghiền mịn từ búp trà xanh trồng trên cao nguyên sương mờ Lâm Đồng, màu xanh ngọc bích tự nhiên, không phẩm màu, thích hợp tuyệt vời để pha Latte, trà sữa hay làm bánh cake/matcha cookie!";
        }
        if (lower.contains("hồng") || lower.contains("treo gió") || lower.contains("trái cây sấy") || lower.contains("mứt")) {
            return "Hồng treo gió NutriDaLat được làm theo công nghệ Nhật Bản, trái dẻo quánh, mật ngọt lịm tự nhiên bên trong, vỏ ngoài dai thơm. Bảo quản ngăn mát tủ lạnh dùng ngon nhất trong vòng 6 tháng ạ!";
        }
        if (lower.contains("hạt") || lower.contains("macca") || lower.contains("hạt dinh dưỡng")) {
            return "Hạt Mắc ca (Macadamia) NutriDaLat được thu hái từ vùng đất đỏ bazan Lâm Hà - Đà Lạt, sấy nứt tự nhiên nguyên bản, hạt to tròn béo ngậy, giàu Omega 3-6-9 rất tốt cho mẹ bầu và tim mạch!";
        }
        if (lower.contains("ship") || lower.contains("vận chuyển") || lower.contains("bao lâu") || lower.contains("giao hàng")) {
            return "Dạ NutriDaLat giao hàng toàn quốc từ kho Đà Lạt: Nội tỉnh Lâm Đồng giao trong 1-2 ngày, khu vực TP.HCM & Miền Nam từ 2-3 ngày, Miền Trung & Hà Nội từ 3-4 ngày. Cước phí được tự động tính toán chuẩn xác theo km.";
        }
        if (lower.contains("thanh toán") || lower.contains("cod") || lower.contains("chuyển khoản")) {
            return "NutriDaLat áp dụng thanh toán COD. Quý khách thanh toán cho đơn vị giao hàng khi nhận hàng.";
        }
        if (lower.contains("khuyến mãi") || lower.contains("voucher") || lower.contains("mã giảm") || lower.contains("discount")) {
            return "Quý khách có thể nhập một mã ưu đãi ở bước thanh toán. Hệ thống sẽ kiểm tra hiệu lực, điều kiện đơn và cập nhật tổng COD.";
        }

        return "NutriDaLat đã nhận tin nhắn. Nhân viên sẽ trả lời trong hội thoại này khi có thể.";
    }
}
