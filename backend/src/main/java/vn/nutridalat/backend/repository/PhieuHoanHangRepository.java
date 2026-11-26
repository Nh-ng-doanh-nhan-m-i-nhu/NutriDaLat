package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.PhieuHoanHangEntity;

import java.util.Optional;

@Repository
public interface PhieuHoanHangRepository extends JpaRepository<PhieuHoanHangEntity, Long> {
    Optional<PhieuHoanHangEntity> findByDonHangId(Long donHangId);
    Optional<PhieuHoanHangEntity> findByLanGiaoHangId(Long lanGiaoHangId);
}
