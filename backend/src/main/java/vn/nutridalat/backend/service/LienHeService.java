package vn.nutridalat.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.common.KhongTimThayException;
import vn.nutridalat.backend.common.KiemTraDuLieuAnToan;
import vn.nutridalat.backend.dto.lienhe.CapNhatLienHeRequest;
import vn.nutridalat.backend.dto.lienhe.GuiLienHeRequest;
import vn.nutridalat.backend.dto.lienhe.GuiLienHeResponse;
import vn.nutridalat.backend.dto.lienhe.LienHeQuanTriDto;
import vn.nutridalat.backend.entity.LienHeEntity;
import vn.nutridalat.backend.entity.NhatKyHoatDongEntity;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.repository.LienHeRepository;
import vn.nutridalat.backend.repository.NhatKyHoatDongRepository;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;

import java.time.OffsetDateTime;
import java.util.Set;

@Service
public class LienHeService {

    private static final Set<String> TRANG_THAI_HOP_LE = Set.of("CHO_XU_LY", "DANG_XU_LY", "DA_XU_LY");

    private final LienHeRepository lienHeRepository;
    private final TaiKhoanNoiBoRepository taiKhoanRepository;
    private final NhatKyHoatDongRepository nhatKyRepository;
    private final GioiHanTanSuatService gioiHanTanSuatService;
    private final ObjectMapper objectMapper;

    public LienHeService(
            LienHeRepository lienHeRepository,
            TaiKhoanNoiBoRepository taiKhoanRepository,
            NhatKyHoatDongRepository nhatKyRepository,
            GioiHanTanSuatService gioiHanTanSuatService,
            ObjectMapper objectMapper
    ) {
        this.lienHeRepository = lienHeRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.nhatKyRepository = nhatKyRepository;
        this.gioiHanTanSuatService = gioiHanTanSuatService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public GuiLienHeResponse tiepNhanLienHe(GuiLienHeRequest request, String clientIp) {
        gioiHanTanSuatService.kiemTraGuiLienHe(clientIp != null && !clientIp.isBlank() ? clientIp : "unknown");

        String hoTen = KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.hoTen(), "Họ tên");
        String thongTinLienHe = KiemTraDuLieuAnToan.kiemTraThongTinLienHe(request.thongTinLienHe());
        String chuDe = KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.chuDe(), "Chủ đề");
        String noiDung = KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.noiDung(), "Nội dung");

        if (hoTen == null || chuDe == null || noiDung == null) {
            throw new IllegalArgumentException("Vui lòng điền đầy đủ họ tên, chủ đề và nội dung liên hệ.");
        }

        OffsetDateTime hienTai = OffsetDateTime.now();
        LienHeEntity entity = new LienHeEntity();
        entity.setHoTen(hoTen);
        entity.setThongTinLienHe(thongTinLienHe);
        entity.setChuDe(chuDe);
        entity.setNoiDung(noiDung);
        entity.setTrangThai("CHO_XU_LY");
        entity.setCreatedAt(hienTai);
        entity.setUpdatedAt(hienTai);

        LienHeEntity saved = lienHeRepository.save(entity);
        return new GuiLienHeResponse(saved.getId(), saved.getTrangThai(), saved.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public Page<LienHeQuanTriDto> danhSachLienHe(
            TaiKhoanPrincipal nguoiDung,
            String trangThai,
            String tuKhoa,
            int trang,
            int kichThuoc
    ) {
        TaiKhoanPrincipal principal = xacMinhNguoiDung(nguoiDung);
        String trangThaiChuan = null;
        if (trangThai != null && !trangThai.isBlank()) {
            trangThaiChuan = trangThai.trim();
            if (!TRANG_THAI_HOP_LE.contains(trangThaiChuan)) {
                throw new IllegalArgumentException("Trạng thái liên hệ không hợp lệ.");
            }
        }

        String tuKhoaPattern = null;
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            tuKhoaPattern = "%" + tuKhoa.trim().toLowerCase() + "%";
        }

        int trangHopLe = Math.max(0, trang);
        int kichThuocHopLe = Math.min(50, Math.max(1, kichThuoc));
        boolean laAdmin = laAdmin(principal);

        return lienHeRepository.timKiemTheoPhamVi(
                        laAdmin,
                        principal.getId(),
                        trangThaiChuan,
                        tuKhoaPattern,
                        PageRequest.of(trangHopLe, kichThuocHopLe)
                )
                .map(this::chuyenThanhDto);
    }

    @Transactional(readOnly = true)
    public LienHeQuanTriDto xemChiTietLienHe(Long id, TaiKhoanPrincipal nguoiDung) {
        TaiKhoanPrincipal principal = xacMinhNguoiDung(nguoiDung);
        LienHeEntity entity = lienHeRepository.findById(id)
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy yêu cầu liên hệ."));
        kiemTraPhamViXuLy(entity, principal);
        return chuyenThanhDto(entity);
    }

    @Transactional
    public LienHeQuanTriDto xuLyLienHe(Long id, CapNhatLienHeRequest request, TaiKhoanPrincipal nguoiDung) {
        TaiKhoanPrincipal principal = xacMinhNguoiDung(nguoiDung);
        LienHeEntity entity = lienHeRepository.findById(id)
                .orElseThrow(() -> new KhongTimThayException("Không tìm thấy yêu cầu liên hệ."));
        kiemTraPhamViXuLy(entity, principal);

        boolean laAdmin = laAdmin(principal);
        String trangThaiCu = entity.getTrangThai();
        String trangThaiMoi = request.trangThai().trim();

        if ("DA_XU_LY".equals(trangThaiCu)) {
            throw new IllegalStateException("Yêu cầu liên hệ đã hoàn tất xử lý và đã được khóa, không thể chỉnh sửa hay thay đổi trạng thái.");
        }
        if (thuTuTrangThai(trangThaiMoi) < thuTuTrangThai(trangThaiCu)) {
            throw new IllegalStateException(
                    "Không thể chuyển lùi trạng thái liên hệ từ " + tenTrangThai(trangThaiCu) + " về " + tenTrangThai(trangThaiMoi) + ".");
        }

        String ghiChu = KiemTraDuLieuAnToan.kiemTraVanBanAnToan(request.ghiChuXuLy(), "Ghi chú xử lý");

        if (request.assignedTo() != null) {
            if (!laAdmin && !request.assignedTo().equals(principal.getId())) {
                throw new AccessDeniedException("Chỉ quản trị viên mới được phân công liên hệ cho nhân viên khác.");
            }
            TaiKhoanNoiBoEntity nguoiNhan = taiKhoanRepository.findById(request.assignedTo())
                    .filter(tk -> Boolean.TRUE.equals(tk.getDangHoatDong()) && tk.getDisabledAt() == null)
                    .orElseThrow(() -> new IllegalArgumentException("Nhân viên được phân công không tồn tại hoặc đã bị vô hiệu hóa."));
            entity.setAssignedTo(nguoiNhan.getId());
        } else if (entity.getAssignedTo() == null
                && ("DANG_XU_LY".equals(trangThaiMoi) || "DA_XU_LY".equals(trangThaiMoi))) {
            entity.setAssignedTo(principal.getId());
        }

        OffsetDateTime hienTai = OffsetDateTime.now();
        entity.setTrangThai(trangThaiMoi);
        if (ghiChu != null || request.ghiChuXuLy() == null) {
            entity.setGhiChuXuLy(ghiChu);
        }
        if ("DA_XU_LY".equals(trangThaiMoi)) {
            if (entity.getResolvedAt() == null || !"DA_XU_LY".equals(trangThaiCu)) {
                entity.setResolvedAt(hienTai);
            }
        } else {
            entity.setResolvedAt(null);
        }
        entity.setUpdatedAt(hienTai);

        LienHeEntity saved = lienHeRepository.save(entity);
        ghiNhatKyXuLy(principal.getId(), saved.getId(), trangThaiCu, trangThaiMoi, saved.getAssignedTo());
        return chuyenThanhDto(saved);
    }

    private int thuTuTrangThai(String trangThai) {
        return switch (trangThai) {
            case "CHO_XU_LY" -> 0;
            case "DANG_XU_LY" -> 1;
            case "DA_XU_LY" -> 2;
            default -> -1;
        };
    }

    private String tenTrangThai(String trangThai) {
        return switch (trangThai) {
            case "CHO_XU_LY" -> "Chờ xử lý";
            case "DANG_XU_LY" -> "Đang xử lý";
            case "DA_XU_LY" -> "Đã xử lý (Hoàn tất)";
            default -> trangThai;
        };
    }

    private TaiKhoanPrincipal xacMinhNguoiDung(TaiKhoanPrincipal nguoiDung) {
        if (nguoiDung == null || nguoiDung.getId() == null) {
            throw new AccessDeniedException("Không xác định được tài khoản thực hiện.");
        }
        return nguoiDung;
    }

    private boolean laAdmin(TaiKhoanPrincipal nguoiDung) {
        return nguoiDung.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));
    }

    private void kiemTraPhamViXuLy(LienHeEntity entity, TaiKhoanPrincipal nguoiDung) {
        if (laAdmin(nguoiDung)) {
            return;
        }
        if (entity.getAssignedTo() != null && !entity.getAssignedTo().equals(nguoiDung.getId())) {
            throw new AccessDeniedException("Bạn không có quyền truy cập liên hệ đang được giao cho nhân viên khác.");
        }
    }

    private LienHeQuanTriDto chuyenThanhDto(LienHeEntity entity) {
        String tenNhanVien = null;
        if (entity.getAssignedTo() != null) {
            tenNhanVien = taiKhoanRepository.findById(entity.getAssignedTo())
                    .map(TaiKhoanNoiBoEntity::getHoTen)
                    .orElse(null);
        }
        return new LienHeQuanTriDto(
                entity.getId(),
                entity.getHoTen(),
                entity.getThongTinLienHe(),
                entity.getChuDe(),
                entity.getNoiDung(),
                entity.getTrangThai(),
                entity.getAssignedTo(),
                tenNhanVien,
                entity.getGhiChuXuLy(),
                entity.getResolvedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private void ghiNhatKyXuLy(Long actorId, Long lienHeId, String trangThaiCu, String trangThaiMoi, Long assignedTo) {
        try {
            ObjectNode metadata = objectMapper.createObjectNode();
            metadata.put("trangThaiCu", trangThaiCu);
            metadata.put("trangThaiMoi", trangThaiMoi);
            if (assignedTo != null) {
                metadata.put("assignedTo", assignedTo);
            }
            NhatKyHoatDongEntity nhatKy = new NhatKyHoatDongEntity();
            nhatKy.setActorTaiKhoanId(actorId);
            nhatKy.setLoaiSuKien("XU_LY_LIEN_HE");
            nhatKy.setDoiTuong("lien_he");
            nhatKy.setDoiTuongId(lienHeId.toString());
            nhatKy.setKetQua("THANH_CONG");
            nhatKy.setMetadata(objectMapper.writeValueAsString(metadata));
            nhatKyRepository.save(nhatKy);
        } catch (Exception ignored) {
            // Đảm bảo không lỗi giao dịch nếu tuần tự hóa metadata gặp sự cố
        }
    }
}
