package vn.nutridalat.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.entity.TinNhanChatEntity;
import vn.nutridalat.backend.repository.TinNhanChatRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class HoTroChatService {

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
            String phienChatId,
            String tenNguoiGui,
            String noiDung
    ) {}

    public List<TinNhanDto> layLichSu(String phienChatId) {
        if (phienChatId == null || phienChatId.isBlank()) {
            return List.of();
        }
        return repository.findByPhienChatIdOrderByCreatedAtAsc(phienChatId.trim())
                .stream()
                .map(t -> new TinNhanDto(t.getId(), t.getPhienChatId(), t.getTenNguoiGui(), t.getVaiTroNguoiGui(), t.getNoiDung(), t.getCreatedAt()))
                .toList();
    }

    @Transactional
    public List<TinNhanDto> khachGuiTinNhan(GuiTinNhanRequest req) {
        if (req.noiDung() == null || req.noiDung().isBlank()) {
            throw new IllegalArgumentException("Nội dung tin nhắn không được để trống");
        }
        String phienId = (req.phienChatId() != null && !req.phienChatId().isBlank())
                ? req.phienChatId().trim()
                : "guest_" + System.currentTimeMillis();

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

    public List<String> layDanhSachPhienChat() {
        return repository.findRecentPhienChatIds();
    }

    private String sinhCauTraLoiTuDong(String message) {
        String lower = message.toLowerCase(Locale.ROOT);

        if (lower.contains("chào") || lower.contains("hi") || lower.contains("hello") || lower.contains("tư vấn")) {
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
        if (lower.contains("thanh toán") || lower.contains("cod") || lower.contains("vnpay") || lower.contains("chuyển khoản")) {
            return "Quý khách có thể chọn: 1) Thanh toán COD tiền mặt tận tay khi nhận hàng; hoặc 2) Thanh toán trực tuyến VNPay Sandbox qua quét mã QR/thẻ ATM/Visa bảo mật cao. Quý khách được đồng kiểm mở hộp kiểm tra đúng số lượng trước khi nhận!";
        }
        if (lower.contains("khuyến mãi") || lower.contains("voucher") || lower.contains("mã giảm") || lower.contains("discount")) {
            return "Hiện NutriDaLat đang có các mã ưu đãi đặc biệt: Nhập [NUTRIDALAT10] để được giảm 10% đơn hàng hoặc [FREESHIP] để giảm 30.000₫ cước vận chuyển tại trang Giỏ hàng & Thanh toán quý khách nhé!";
        }

        return "Cảm ơn quý khách đã gửi tin nhắn! Chuyên viên tư vấn NutriDaLat đã ghi nhận câu hỏi và sẽ phản hồi quý khách trong ít phút. Quý khách cũng có thể để lại số điện thoại để shop hỗ trợ nhanh nhất nhé!";
    }
}
