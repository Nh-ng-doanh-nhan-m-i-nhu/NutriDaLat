package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.VaiTroEntity;

import java.util.Optional;

@Repository
public interface VaiTroRepository extends JpaRepository<VaiTroEntity, Long> {
    Optional<VaiTroEntity> findByMa(String ma);
    boolean existsByMa(String ma);
}
