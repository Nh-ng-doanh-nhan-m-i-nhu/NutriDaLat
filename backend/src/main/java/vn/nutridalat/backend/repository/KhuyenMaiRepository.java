package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.KhuyenMaiEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface KhuyenMaiRepository extends JpaRepository<KhuyenMaiEntity, Long> {
    Optional<KhuyenMaiEntity> findByMaKhuyenMaiIgnoreCase(String maKhuyenMai);
    List<KhuyenMaiEntity> findAllByOrderByCreatedAtDesc();
    List<KhuyenMaiEntity> findByKichHoatTrueOrderByCreatedAtDesc();
}
