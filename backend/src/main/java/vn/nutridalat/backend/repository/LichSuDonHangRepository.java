package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.LichSuDonHangEntity;

import java.util.List;

@Repository
public interface LichSuDonHangRepository extends JpaRepository<LichSuDonHangEntity, Long> {
    List<LichSuDonHangEntity> findByDonHangIdOrderByCreatedAtDesc(Long donHangId);
    boolean existsByDonHangIdAndHanhDong(Long donHangId, String hanhDong);
}
