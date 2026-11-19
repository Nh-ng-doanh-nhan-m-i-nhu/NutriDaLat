package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.KhuVucVanChuyenEntity;

import java.util.Optional;

@Repository
public interface KhuVucVanChuyenRepository extends JpaRepository<KhuVucVanChuyenEntity, Long> {
    Optional<KhuVucVanChuyenEntity> findByMaVung(String maVung);
}
