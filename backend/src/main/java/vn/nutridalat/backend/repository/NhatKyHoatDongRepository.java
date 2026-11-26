package vn.nutridalat.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.NhatKyHoatDongEntity;

@Repository
public interface NhatKyHoatDongRepository extends JpaRepository<NhatKyHoatDongEntity, Long> {
    Page<NhatKyHoatDongEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
