package vn.nutridalat.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.LienHeEntity;

@Repository
public interface LienHeRepository extends JpaRepository<LienHeEntity, Long> {
    Page<LienHeEntity> findByTrangThaiOrderByCreatedAtDesc(String trangThai, Pageable pageable);
    Page<LienHeEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
