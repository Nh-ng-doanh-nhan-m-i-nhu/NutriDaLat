package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.ChiTietDonHangEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHangEntity, Long> {
    List<ChiTietDonHangEntity> findByDonHangId(Long donHangId);
    List<ChiTietDonHangEntity> findByDonHangIdIn(List<Long> donHangIds);
    Optional<ChiTietDonHangEntity> findByIdAndDonHangId(Long id, Long donHangId);
}
