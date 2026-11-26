package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.QuyenTruyCapDonHangEntity;

import java.util.Optional;

@Repository
public interface QuyenTruyCapDonHangRepository extends JpaRepository<QuyenTruyCapDonHangEntity, Long> {
    Optional<QuyenTruyCapDonHangEntity> findByTokenHash(String tokenHash);
    Optional<QuyenTruyCapDonHangEntity> findByDonHangIdAndMucDich(Long donHangId, String mucDich);
    Optional<QuyenTruyCapDonHangEntity> findByChiTietDonHangIdAndMucDich(Long chiTietDonHangId, String mucDich);
}
