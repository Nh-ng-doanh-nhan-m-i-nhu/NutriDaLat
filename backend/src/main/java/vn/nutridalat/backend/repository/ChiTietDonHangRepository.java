package vn.nutridalat.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.ChiTietDonHangEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHangEntity, Long> {

    List<ChiTietDonHangEntity> findByDonHangId(Long donHangId);

    List<ChiTietDonHangEntity> findByDonHangIdIn(List<Long> donHangIds);

    Optional<ChiTietDonHangEntity> findByIdAndDonHangId(Long id, Long donHangId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT ct FROM ChiTietDonHangEntity ct
            WHERE ct.id = :id
              AND ct.donHangId = :donHangId
            """)
    Optional<ChiTietDonHangEntity> findByIdAndDonHangIdForUpdate(
            @Param("id") Long id,
            @Param("donHangId") Long donHangId
    );
}
