package vn.nutridalat.backend.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.dto.donhang.*;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;
import vn.nutridalat.backend.service.DonHangService;

@RestController
@RequestMapping("/api/v1/quan-tri/don-hang")
public class QuanTriDonHangController {

    private final DonHangService donHangService;
    private final TaiKhoanNoiBoRepository taiKhoanNoiBoRepository;

    public QuanTriDonHangController(DonHangService donHangService, TaiKhoanNoiBoRepository taiKhoanNoiBoRepository) {
        this.donHangService = donHangService;
        this.taiKhoanNoiBoRepository = taiKhoanNoiBoRepository;
    }

    private Long layActorId(TaiKhoanPrincipal principal) {
        if (principal != null) {
            return principal.getId();
        }
        return taiKhoanNoiBoRepository.findAll().stream().findFirst()
                .map(TaiKhoanNoiBoEntity::getId)
                .orElse(1L);
    }

    /**
     * FR-045: Danh sách đơn hàng phía Quản trị
     */
    @GetMapping
    @PreAuthorize("hasAuthority('DON_HANG_XEM')")
    public ResponseEntity<PhanHoiApi<Page<DonHangQuanTriDto>>> danhSachDonHang(
            @RequestParam(name = "trangThai", required = false) String trangThai,
            @RequestParam(name = "tuKhoa", required = false) String tuKhoa,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<DonHangQuanTriDto> trang = donHangService.layDanhSachDonHangQuanTri(trangThai, tuKhoa, pageable);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(trang));
    }

    /**
     * FR-045: Chi tiết đơn hàng nội bộ
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('DON_HANG_XEM_CHI_TIET') or hasAuthority('DON_HANG_XEM')")
    public ResponseEntity<PhanHoiApi<DonHangQuanTriDto>> chiTietDonHang(@PathVariable Long id) {
        DonHangQuanTriDto dto = donHangService.layChiTietDonHangQuanTri(id);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(dto));
    }

    /**
     * FR-046: Xác nhận đơn và trừ tồn kho an toàn (DB-T01, DB-T02, DB-T03)
     */
    @PostMapping("/{id}/xac-nhan-vietqr")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('DON_HANG_XAC_NHAN')")
    public ResponseEntity<PhanHoiApi<Void>> xacNhanVietQr(
            @PathVariable Long id, @Valid @RequestBody XacNhanVietQrRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal) {
        donHangService.xacNhanChuyenKhoanVietQr(id, request, principal.getId());
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Đã xác nhận đơn VietQR và chuyển sang chuẩn bị."));
    }

    @PutMapping("/{id}/xac-nhan")
    @PreAuthorize("hasAuthority('DON_HANG_XAC_NHAN')")
    public ResponseEntity<PhanHoiApi<Void>> xacNhanDonHang(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        Long actorId = layActorId(principal);
        donHangService.xacNhanDonHang(id, actorId);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Xác nhận đơn hàng và trừ tồn kho thành công"));
    }

    /**
     * FR-033 / Issue #43: Bàn giao đơn cho đơn vị vận chuyển (có thể chỉ định hãng/dịch vụ)
     */
    @PutMapping("/{id}/ban-giao")
    @PreAuthorize("hasAuthority('DON_HANG_CAP_NHAT_TRANG_THAI')")
    public ResponseEntity<PhanHoiApi<Void>> banGiaoVanChuyen(
            @PathVariable Long id,
            @RequestBody(required = false) BanGiaoVanChuyenRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        Long actorId = layActorId(principal);
        String maHang = request != null ? request.maHangVanChuyen() : null;
        String maDichVu = request != null ? request.maDichVuVanChuyen() : null;
        donHangService.chuyenSangDangGiao(id, maHang, maDichVu, actorId);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Bàn giao vận chuyển thành công"));
    }

    /**
     * Issue #43: Đổi hãng/dịch vụ vận chuyển trên đơn trước khi bàn giao
     */
    @PutMapping("/{id}/doi-hang-van-chuyen")
    @PreAuthorize("hasAuthority('DON_HANG_CAP_NHAT_TRANG_THAI')")
    public ResponseEntity<PhanHoiApi<Void>> doiHangVanChuyen(
            @PathVariable Long id,
            @Valid @RequestBody DoiHangVanChuyenRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        Long actorId = layActorId(principal);
        boolean tinhLaiPhi = request.tinhLaiPhi() == null || request.tinhLaiPhi();
        donHangService.doiHangVanChuyen(id, request.maHangVanChuyen(), request.maDichVuVanChuyen(), tinhLaiPhi, actorId);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Đổi hãng vận chuyển thành công"));
    }

    /**
     * Issue #43: Đồng bộ trạng thái vận đơn từ hãng vận chuyển
     */
    @PostMapping("/{id}/dong-bo-van-don")
    @PreAuthorize("hasAuthority('DON_HANG_CAP_NHAT_TRANG_THAI')")
    public ResponseEntity<PhanHoiApi<String>> dongBoVanDon(@PathVariable Long id) {
        String trangThaiMoi = donHangService.dongBoTrangThaiVanDon(id);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(trangThaiMoi, "Đồng bộ trạng thái vận đơn thành công"));
    }

    /**
     * FR-034: Ghi nhận giao thành công, kích hoạt cấp Review Grant 24h
     */
    @PutMapping("/{id}/giao-thanh-cong")
    @PreAuthorize("hasAuthority('DON_HANG_XAC_NHAN_GIAO')")
    public ResponseEntity<PhanHoiApi<Void>> ghiNhanGiaoThanhCong(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        Long actorId = layActorId(principal);
        donHangService.ghiNhanGiaoThanhCong(id, actorId);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Ghi nhận giao hàng thành công"));
    }

    /**
     * FR-049: Ghi nhận giao thất bại
     */
    @PutMapping("/{id}/giao-that-bai")
    @PreAuthorize("hasAuthority('DON_HANG_XU_LY_GIAO_THAT_BAI')")
    public ResponseEntity<PhanHoiApi<Void>> ghiNhanGiaoThatBai(
            @PathVariable Long id,
            @Valid @RequestBody XuLyDonHangRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        Long actorId = layActorId(principal);
        donHangService.ghiNhanGiaoThatBai(id, request.lyDo(), actorId);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Ghi nhận giao hàng thất bại"));
    }

    /**
     * Chuyển sang chờ hoàn hàng sau 72h
     */
    @PutMapping("/{id}/cho-hoan")
    @PreAuthorize("hasAuthority('DON_HANG_XU_LY_GIAO_THAT_BAI')")
    public ResponseEntity<PhanHoiApi<Void>> chuyenChoHoan(
            @PathVariable Long id,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        Long actorId = layActorId(principal);
        donHangService.chuyenSangChoHoanHang(id, actorId);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Chuyển đơn sang trạng thái chờ hoàn hàng"));
    }

    /**
     * FR-050, D-06, BLOCK-01: Tiếp nhận hàng hoàn tại kho và phân loại chất lượng
     */
    @PostMapping("/{id}/nhap-hoan")
    @PreAuthorize("hasAuthority('DON_HANG_XU_LY_HOAN')")
    public ResponseEntity<PhanHoiApi<Void>> tiepNhanHangHoan(
            @PathVariable Long id,
            @Valid @RequestBody TiepNhanHangHoanRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        Long actorId = layActorId(principal);
        donHangService.tiepNhanHangHoanKho(id, request.danhSachDongHoan(), request.ghiChuKiemTra(), actorId);
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Tiếp nhận hàng hoàn và nhập kho sản phẩm đạt chuẩn thành công"));
    }

    /**
     * FR-048, BR-018: Hủy đơn hàng hợp lệ, bắt buộc ghi lý do, hoàn tồn nếu đã trừ
     */
    @PutMapping("/{id}/huy")
    @PreAuthorize("hasAuthority('DON_HANG_HUY')")
    public ResponseEntity<PhanHoiApi<Void>> huyDonHang(
            @PathVariable Long id,
            @Valid @RequestBody XuLyDonHangRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal
    ) {
        Long actorId = layActorId(principal);
        donHangService.huyDonHang(id, request.lyDo(), actorId, "NHAN_VIEN");
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Hủy đơn hàng thành công"));
    }

    @PutMapping("/{id}/van-don-bien-nhan")
    @PreAuthorize("hasAuthority('DON_HANG_CAP_NHAT_TRANG_THAI')")
    public ResponseEntity<PhanHoiApi<Void>> ghiNhanVanDon(
            @PathVariable Long id, @Valid @RequestBody VanDonBienNhanRequest request,
            @AuthenticationPrincipal TaiKhoanPrincipal principal) {
        donHangService.ghiNhanVanDonTrenBienNhan(id, request.tenHang(), request.maVanDon(), principal.getId());
        return ResponseEntity.ok(PhanHoiApi.thanhCong(null, "Đã lưu vận đơn trên biên nhận."));
    }

    public record VanDonBienNhanRequest(
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 120) String tenHang,
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 80) String maVanDon
    ) {}

    public record BanGiaoVanChuyenRequest(
            String maHangVanChuyen,
            String maDichVuVanChuyen
    ) {}

    public record DoiHangVanChuyenRequest(
            @jakarta.validation.constraints.NotBlank String maHangVanChuyen,
            String maDichVuVanChuyen,
            Boolean tinhLaiPhi
    ) {}
}
