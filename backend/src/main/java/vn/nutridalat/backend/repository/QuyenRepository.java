package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.QuyenEntity;

import java.util.Optional;

@Repository
public interface QuyenRepository extends JpaRepository<QuyenEntity, Long> {
    Optional<QuyenEntity> findByMa(String ma);
}
