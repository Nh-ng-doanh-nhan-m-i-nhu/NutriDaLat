package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.LanGiaoHangEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface LanGiaoHangRepository extends JpaRepository<LanGiaoHangEntity, Long> {
    List<LanGiaoHangEntity> findByDonHangIdOrderByLanThuAsc(Long donHangId);
    Optional<LanGiaoHangEntity> findByDonHangIdAndLanThu(Long donHangId, Short lanThu);
    Optional<LanGiaoHangEntity> findTopByDonHangIdOrderByLanThuDesc(Long donHangId);
}
