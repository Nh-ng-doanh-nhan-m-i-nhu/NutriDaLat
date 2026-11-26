
package vn.nutridalat.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import vn.nutridalat.backend.dto.nhanxet.KiemDuyetNhanXetRequest;
import vn.nutridalat.backend.dto.nhanxet.NhanXetQuanTriResponse;
import vn.nutridalat.backend.entity.NhanXetSanPhamEntity;
import vn.nutridalat.backend.entity.NhatKyHoatDongEntity;
import vn.nutridalat.backend.repository.NhanXetSanPhamRepository;
import vn.nutridalat.backend.repository.NhatKyHoatDongRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Service
public class NhanXetKiemDuyetService {

    private static final Set<String> TRANG_THAI_HOP_LE =
            Set.of("CHO_DUYET", "DA_DUYET", "TU_CHOI");

    private final NhanXetSanPhamRepository nhanXetRepository;
    private final NhatKyHoatDongRepository nhatKyRepository;
    private final ObjectMapper objectMapper;

    public NhanXetKiemDuyetService(
            NhanXetSanPhamRepository nhanXetRepository,
            NhatKyHoatDongRepository nhatKyRepository,
            ObjectMapper objectMapper) {
        this.nhanXetRepository = nhanXetRepository;
        this.nhatKyRepository = nhatKyRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public Page<NhanXetQuanTriResponse> layDanhSach(
            String trangThai,
            Pageable pageable) {

        if (trangThai == null || !TRANG_THAI_HOP_LE.contains(trangThai)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Trạng thái nhận xét không hợp lệ");
        }

        return nhanXetRepository
                .findByTrangThaiOrderByCreatedAtDesc(trangThai, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public NhanXetQuanTriResponse kiemDuyet(
            Long id,
            KiemDuyetNhanXetRequest request,
            Long actorId) {

        if (actorId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Không xác định được tài khoản kiểm duyệt");
        }

        if (request == null
                || request.trangThai() == null
                || !(request.trangThai().equals("DA_DUYET")
                || request.trangThai().equals("TU_CHOI"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Trạng thái chỉ được là DA_DUYET hoặc TU_CHOI");
        }

        String lyDo = request.lyDoTuChoi();

        if ("TU_CHOI".equals(request.trangThai())
                && (lyDo == null || lyDo.isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vui lòng nhập lý do từ chối nhận xét");
        }

        NhanXetSanPhamEntity nhanXet = nhanXetRepository.timTheoIdDeKiemDuyet(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy nhận xét"));

        if (!"CHO_DUYET".equals(nhanXet.getTrangThai())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nhận xét này đã được kiểm duyệt");
        }

        String trangThaiCu = nhanXet.getTrangThai();
        String trangThaiMoi = request.trangThai();

        nhanXet.setTrangThai(trangThaiMoi);
        nhanXet.setReviewedAt(OffsetDateTime.now(ZoneOffset.UTC));
        nhanXet.setReviewerTaiKhoanId(actorId);
        nhanXet.setLyDoTuChoi(
                "TU_CHOI".equals(trangThaiMoi) ? lyDo.trim() : null);

        NhanXetSanPhamEntity daLuu = nhanXetRepository.save(nhanXet);

        ghiNhatKy(daLuu, actorId, trangThaiCu, trangThaiMoi);

        return toResponse(daLuu);
    }

    private void ghiNhatKy(
            NhanXetSanPhamEntity nhanXet,
            Long actorId,
            String trangThaiCu,
            String trangThaiMoi) {

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("trangThaiCu", trangThaiCu);
        metadata.put("trangThaiMoi", trangThaiMoi);

        if (nhanXet.getLyDoTuChoi() != null) {
            metadata.put("lyDoTuChoi", nhanXet.getLyDoTuChoi());
        }

        final String metadataJson;
        try {
            metadataJson = objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Không thể tạo dữ liệu nhật ký kiểm duyệt", e);
        }

        NhatKyHoatDongEntity nhatKy = new NhatKyHoatDongEntity();
        nhatKy.setActorTaiKhoanId(actorId);
        nhatKy.setLoaiSuKien("NHAN_XET_KIEM_DUYET");
        nhatKy.setDoiTuong("NHAN_XET_SAN_PHAM");
        nhatKy.setDoiTuongId(String.valueOf(nhanXet.getId()));
        nhatKy.setKetQua("THANH_CONG");
        nhatKy.setMetadata(metadataJson);

        nhatKyRepository.save(nhatKy);
    }

    private NhanXetQuanTriResponse toResponse(
            NhanXetSanPhamEntity entity) {

        int soLuongAnh = entity.getDanhSachAnh() == null
                ? 0
                : entity.getDanhSachAnh().size();

        return new NhanXetQuanTriResponse(
                entity.getId(),
                entity.getChiTietDonHangId(),
                entity.getNoiDung(),
                entity.getTrangThai(),
                entity.getCreatedAt(),
                entity.getReviewedAt(),
                entity.getReviewerTaiKhoanId(),
                entity.getLyDoTuChoi(),
                soLuongAnh
        );
    }
}
