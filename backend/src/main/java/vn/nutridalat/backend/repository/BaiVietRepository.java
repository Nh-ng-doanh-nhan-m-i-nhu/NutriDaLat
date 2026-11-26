package vn.nutridalat.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.BaiVietEntity;

import java.util.Optional;

@Repository
public interface BaiVietRepository extends JpaRepository<BaiVietEntity, Long> {
    Optional<BaiVietEntity> findBySlugAndTrangThai(String slug, String trangThai);
    Optional<BaiVietEntity> findBySlug(String slug);
    Page<BaiVietEntity> findByTrangThaiOrderByPublishedAtDesc(String trangThai, Pageable pageable);
    Page<BaiVietEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
