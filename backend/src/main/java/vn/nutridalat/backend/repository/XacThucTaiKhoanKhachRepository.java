package vn.nutridalat.backend.repository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.nutridalat.backend.entity.XacThucTaiKhoanKhachEntity;

public interface XacThucTaiKhoanKhachRepository extends JpaRepository<XacThucTaiKhoanKhachEntity, Long> {
    boolean existsByTokenHash(String tokenHash);

    List<XacThucTaiKhoanKhachEntity> findAllByTaiKhoanKhachHang_IdAndMucDichAndConsumedAtIsNull(Long accountId, String mucDich);

    Optional<XacThucTaiKhoanKhachEntity> findFirstByTokenHashAndMucDichAndConsumedAtIsNullOrderByCreatedAtDesc(
            String tokenHash, String mucDich);
}
