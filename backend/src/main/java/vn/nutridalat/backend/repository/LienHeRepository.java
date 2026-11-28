package vn.nutridalat.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.LienHeEntity;

@Repository
public interface LienHeRepository extends JpaRepository<LienHeEntity, Long> {
    Page<LienHeEntity> findByTrangThaiOrderByCreatedAtDesc(String trangThai, Pageable pageable);
    Page<LienHeEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("""
        SELECT lh FROM LienHeEntity lh
        WHERE (:laAdmin = true OR lh.assignedTo IS NULL OR lh.assignedTo = :nhanVienId)
          AND (:trangThai IS NULL OR lh.trangThai = :trangThai)
          AND (:tuKhoaPattern IS NULL
               OR LOWER(lh.hoTen) LIKE :tuKhoaPattern
               OR LOWER(lh.chuDe) LIKE :tuKhoaPattern
               OR LOWER(lh.thongTinLienHe) LIKE :tuKhoaPattern)
        ORDER BY lh.createdAt DESC, lh.id DESC
    """)
    Page<LienHeEntity> timKiemTheoPhamVi(
            @Param("laAdmin") boolean laAdmin,
            @Param("nhanVienId") Long nhanVienId,
            @Param("trangThai") String trangThai,
            @Param("tuKhoaPattern") String tuKhoaPattern,
            Pageable pageable
    );
}
