package vn.nutridalat.backend.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import vn.nutridalat.backend.entity.XacThucTaiKhoanKhachEntity;

public interface XacThucTaiKhoanKhachRepository extends JpaRepository<XacThucTaiKhoanKhachEntity, Long> {
    boolean existsByTokenHash(String tokenHash);

    List<XacThucTaiKhoanKhachEntity> findAllByTaiKhoanKhachHang_IdAndMucDichAndConsumedAtIsNull(Long accountId, String mucDich);

    List<XacThucTaiKhoanKhachEntity> findAllByTaiKhoanKhachHang_IdAndConsumedAtIsNull(Long accountId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<XacThucTaiKhoanKhachEntity> findFirstByTokenHashAndMucDichAndConsumedAtIsNullOrderByCreatedAtDesc(
            String tokenHash, String mucDich);
}
