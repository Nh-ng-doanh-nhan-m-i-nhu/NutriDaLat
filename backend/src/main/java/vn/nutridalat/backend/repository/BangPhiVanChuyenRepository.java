package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.BangPhiVanChuyenEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface BangPhiVanChuyenRepository extends JpaRepository<BangPhiVanChuyenEntity, Long> {

    @Query("""
        SELECT b FROM BangPhiVanChuyenEntity b
        WHERE b.loaiQuyTac = 'KM_STEP'
          AND b.dangApDung = true
          AND (b.hieuLucDen IS NULL OR b.hieuLucDen > CURRENT_TIMESTAMP)
        ORDER BY b.hieuLucTu DESC
    """)
    Optional<BangPhiVanChuyenEntity> timQuyTacKmStepHieuLuc();

    @Query("""
        SELECT b FROM BangPhiVanChuyenEntity b
        WHERE b.loaiQuyTac = 'FALLBACK_ZONE'
          AND b.dangApDung = true
          AND b.phamVi = 'PHUONG_XA'
          AND b.phuongXaId = :phuongXaId
          AND (b.hieuLucDen IS NULL OR b.hieuLucDen > CURRENT_TIMESTAMP)
        ORDER BY b.hieuLucTu DESC
    """)
    Optional<BangPhiVanChuyenEntity> timFallbackPhuongXa(@Param("phuongXaId") Long phuongXaId);

    @Query("""
        SELECT b FROM BangPhiVanChuyenEntity b
        WHERE b.loaiQuyTac = 'FALLBACK_ZONE'
          AND b.dangApDung = true
          AND b.phamVi = 'TINH'
          AND b.tinhThanhId = :tinhThanhId
          AND (b.hieuLucDen IS NULL OR b.hieuLucDen > CURRENT_TIMESTAMP)
        ORDER BY b.hieuLucTu DESC
    """)
    Optional<BangPhiVanChuyenEntity> timFallbackTinh(@Param("tinhThanhId") Long tinhThanhId);

    @Query("""
        SELECT b FROM BangPhiVanChuyenEntity b
        WHERE b.loaiQuyTac = 'FALLBACK_ZONE'
          AND b.dangApDung = true
          AND b.phamVi = 'VUNG'
          AND b.khuVucVanChuyenId = :khuVucId
          AND (b.hieuLucDen IS NULL OR b.hieuLucDen > CURRENT_TIMESTAMP)
        ORDER BY b.hieuLucTu DESC
    """)
    Optional<BangPhiVanChuyenEntity> timFallbackVung(@Param("khuVucId") Long khuVucId);

    List<BangPhiVanChuyenEntity> findByDangApDungTrueOrderByLoaiQuyTacAscPhamViAsc();
}
