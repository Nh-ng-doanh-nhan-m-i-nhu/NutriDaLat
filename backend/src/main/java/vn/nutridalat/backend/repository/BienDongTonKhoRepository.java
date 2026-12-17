package vn.nutridalat.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.BienDongTonKhoEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface BienDongTonKhoRepository extends JpaRepository<BienDongTonKhoEntity, Long> {
    Optional<BienDongTonKhoEntity> findByKhoaIdempotency(String khoaIdempotency);
    boolean existsByKhoaIdempotency(String khoaIdempotency);
    List<BienDongTonKhoEntity> findByBienTheSanPhamIdOrderByCreatedAtDesc(Long bienTheSanPhamId);
    Page<BienDongTonKhoEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = "actor")
    Page<BienDongTonKhoEntity> findByBienTheSanPhamIdOrderByCreatedAtDescIdDesc(Long bienTheId, Pageable pageable);
}
