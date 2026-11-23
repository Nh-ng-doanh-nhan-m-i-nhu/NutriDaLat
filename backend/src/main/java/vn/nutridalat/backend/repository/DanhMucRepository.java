package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.DanhMucEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface DanhMucRepository extends JpaRepository<DanhMucEntity, Long> {
    Optional<DanhMucEntity> findBySlug(String slug);
    List<DanhMucEntity> findByDangHoatDongTrueAndDeletedAtIsNullOrderByThuTuAsc();
    List<DanhMucEntity> findByDeletedAtIsNullOrderByThuTuAscIdAsc();
    boolean existsBySlug(String slug);
}
