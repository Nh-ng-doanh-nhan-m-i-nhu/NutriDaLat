package vn.nutridalat.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.SanPhamEntity;

import java.util.Optional;

@Repository
public interface SanPhamRepository extends JpaRepository<SanPhamEntity, Long> {

    Optional<SanPhamEntity> findBySlugAndTrangThaiAndDeletedAtIsNull(String slug, String trangThai);

    Optional<SanPhamEntity> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("""
        SELECT sp FROM SanPhamEntity sp
        WHERE sp.trangThai = 'CONG_KHAI'
          AND sp.deletedAt IS NULL
          AND sp.danhMuc.dangHoatDong = true AND sp.danhMuc.deletedAt IS NULL
          AND (:danhMucId IS NULL OR sp.danhMucId = :danhMucId)
          AND (:tuKhoa IS NULL OR cast(function('translate', LOWER(sp.ten), :chuoiCoDau, :chuoiKhongDau) as string) LIKE CONCAT('%', CAST(:tuKhoa AS string), '%')
                             OR cast(function('translate', LOWER(sp.moTaNgan), :chuoiCoDau, :chuoiKhongDau) as string) LIKE CONCAT('%', CAST(:tuKhoa AS string), '%'))
    """)
    Page<SanPhamEntity> timKiemCongKhai(
            @Param("danhMucId") Long danhMucId,
            @Param("tuKhoa") String tuKhoa,
            @Param("chuoiCoDau") String chuoiCoDau,
            @Param("chuoiKhongDau") String chuoiKhongDau,
            Pageable pageable
    );

    @Query("""
        SELECT sp FROM SanPhamEntity sp
        WHERE sp.deletedAt IS NULL
          AND (:danhMucId IS NULL OR sp.danhMucId = :danhMucId)
          AND (:trangThai IS NULL OR sp.trangThai = :trangThai)
          AND (:tuKhoa IS NULL OR LOWER(sp.ten) LIKE LOWER(CONCAT('%', CAST(:tuKhoa AS string), '%')))
    """)
    Page<SanPhamEntity> timKiemQuanTri(
            @Param("danhMucId") Long danhMucId,
            @Param("trangThai") String trangThai,
            @Param("tuKhoa") String tuKhoa,
            Pageable pageable
    );
}
