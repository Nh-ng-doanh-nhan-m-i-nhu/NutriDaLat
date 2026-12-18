package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.NhatKyWebhookVanChuyenEntity;

import java.util.Optional;

@Repository
public interface NhatKyWebhookVanChuyenRepository extends JpaRepository<NhatKyWebhookVanChuyenEntity, Long> {
    Optional<NhatKyWebhookVanChuyenEntity> findByMaHangVanChuyenAndMaSuKienNgoai(String maHangVanChuyen, String maSuKienNgoai);
}
