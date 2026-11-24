package vn.nutridalat.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.BaiVietEntity;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
public interface BaiVietRepository extends JpaRepository<BaiVietEntity, Long> {
    Optional<BaiVietEntity> findBySlugAndTrangThai(String slug, String trangThai);
    Optional<BaiVietEntity> findBySlug(String slug);
    Page<BaiVietEntity> findByTrangThaiOrderByPublishedAtDesc(String trangThai, Pageable pageable);
    Page<BaiVietEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<BaiVietEntity> findByTrangThaiOrderByCreatedAtDesc(String trangThai, Pageable pageable);

    @Query("""
        SELECT bv FROM BaiVietEntity bv
        WHERE bv.trangThai = 'XUAT_BAN'
          AND (bv.publishedAt IS NULL OR bv.publishedAt <= :hienTai)
        ORDER BY bv.publishedAt DESC, bv.id DESC
    """)
    Page<BaiVietEntity> timBaiVietCongKhai(@Param("hienTai") OffsetDateTime hienTai, Pageable pageable);

    @Query("""
        SELECT bv FROM BaiVietEntity bv
        WHERE bv.slug = :slug
          AND bv.trangThai = 'XUAT_BAN'
          AND (bv.publishedAt IS NULL OR bv.publishedAt <= :hienTai)
    """)
    Optional<BaiVietEntity> timChiTietCongKhaiTheoSlug(
            @Param("slug") String slug,
            @Param("hienTai") OffsetDateTime hienTai
    );
}
