package vn.nutridalat.backend.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import vn.nutridalat.backend.common.PhanHoiApi;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.BangPhiVanChuyenRepository;
import vn.nutridalat.backend.security.TaiKhoanPrincipal;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/quan-tri/phi-van-chuyen")
public class QuanTriPhiVanChuyenController {
    private final BangPhiVanChuyenRepository bangPhi;
    private final EntityManager em;

    public QuanTriPhiVanChuyenController(BangPhiVanChuyenRepository bangPhi, EntityManager em) {
        this.bangPhi = bangPhi;
        this.em = em;
    }

    public record MucPhi(String diaBan, String phamVi, BigDecimal phi, short soNgayMin, short soNgayMax) {}
    public record LuuPhi(@NotNull @Positive Long tinhThanhId, @Positive Long phuongXaId,
                         @NotNull @PositiveOrZero @Digits(integer=14, fraction=0) BigDecimal phi,
                         @NotNull @PositiveOrZero Short soNgayMin, @NotNull @PositiveOrZero Short soNgayMax) {}

    @GetMapping
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','PHI_VAN_CHUYEN_XEM','PHI_VAN_CHUYEN_CAU_HINH')")
    public PhanHoiApi<List<MucPhi>> danhSach() {
        var muc = bangPhi.findByDangApDungTrueOrderByLoaiQuyTacAscPhamViAsc().stream()
                .filter(b -> "FALLBACK_ZONE".equals(b.getLoaiQuyTac()))
                .filter(b -> !b.getHieuLucTu().isAfter(OffsetDateTime.now()) && (b.getHieuLucDen() == null || b.getHieuLucDen().isAfter(OffsetDateTime.now())))
                .map(b -> new MucPhi(switch (b.getPhamVi()) {
                    case "PHUONG_XA" -> b.getPhuongXa().getTen() + ", " + b.getPhuongXa().getTinhThanh().getTen();
                    case "TINH" -> b.getTinhThanh().getTen();
                    default -> b.getKhuVucVanChuyen().getTenVung();
                }, b.getPhamVi(), b.getPhi(), b.getSoNgayMin(), b.getSoNgayMax())).toList();
        return PhanHoiApi.thanhCong(muc);
    }

    @PutMapping
    @Transactional
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','PHI_VAN_CHUYEN_CAU_HINH')")
    public PhanHoiApi<Void> luu(@Valid @RequestBody LuuPhi req, @AuthenticationPrincipal TaiKhoanPrincipal actor) {
        var tinh = em.find(TinhThanhEntity.class, req.tinhThanhId(), LockModeType.PESSIMISTIC_WRITE);
        if (tinh == null || !tinh.getDangHieuLuc() || req.soNgayMax() < req.soNgayMin())
            throw new IllegalArgumentException("Tỉnh thành hoặc thời gian giao chưa hợp lệ.");
        boolean theoXa = req.phuongXaId() != null;
        if (theoXa) {
            var xa = em.find(PhuongXaEntity.class, req.phuongXaId());
            if (xa == null || !xa.getDangHieuLuc() || !xa.getTinhThanhId().equals(req.tinhThanhId()))
                throw new IllegalArgumentException("Phường/xã không thuộc tỉnh đã chọn.");
        }
        var cu = theoXa ? bangPhi.timFallbackPhuongXa(req.phuongXaId()) : bangPhi.timFallbackTinh(req.tinhThanhId());
        var bayGio = OffsetDateTime.now();
        cu.ifPresent(b -> {
            b.setDangApDung(false);
            b.setHieuLucDen(bayGio);
            bangPhi.saveAndFlush(b);
        });
        var moi = new BangPhiVanChuyenEntity();
        moi.setLoaiQuyTac("FALLBACK_ZONE");
        moi.setPhamVi(theoXa ? "PHUONG_XA" : "TINH");
        moi.setTinhThanhId(theoXa ? null : tinh.getId());
        moi.setPhuongXaId(req.phuongXaId());
        moi.setPhi(req.phi());
        moi.setSoNgayMin(req.soNgayMin());
        moi.setSoNgayMax(req.soNgayMax());
        moi.setHieuLucTu(bayGio);
        moi.setActorCapNhatId(actor.getId());
        bangPhi.save(moi);
        return PhanHoiApi.thanhCong(null, "Đã lưu biểu phí.");
    }
}
