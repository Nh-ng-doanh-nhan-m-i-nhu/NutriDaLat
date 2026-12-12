
package vn.nutridalat.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.QuyenTruyCapDonHangEntity;

import java.util.List;
import java.util.Optional;
@Repository
public interface QuyenTruyCapDonHangRepository extends JpaRepository<QuyenTruyCapDonHangEntity, Long> {

    Optional<QuyenTruyCapDonHangEntity> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT q FROM QuyenTruyCapDonHangEntity q WHERE q.tokenHash = :tokenHash")
    Optional<QuyenTruyCapDonHangEntity> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );

    Optional<QuyenTruyCapDonHangEntity> findByDonHangIdAndMucDich(Long donHangId, String mucDich);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT q FROM QuyenTruyCapDonHangEntity q
            WHERE q.chiTietDonHangId = :chiTietDonHangId
              AND q.mucDich = :mucDich
            """)
    Optional<QuyenTruyCapDonHangEntity> findByChiTietDonHangIdAndMucDichForUpdate(
            @Param("chiTietDonHangId") Long chiTietDonHangId,
            @Param("mucDich") String mucDich
    );

    Optional<QuyenTruyCapDonHangEntity> findByChiTietDonHangIdAndMucDich(Long chiTietDonHangId, String mucDich);
	List<QuyenTruyCapDonHangEntity> findAllByChiTietDonHangIdAndMucDich(
        Long chiTietDonHangId,
        String mucDich
);
}
