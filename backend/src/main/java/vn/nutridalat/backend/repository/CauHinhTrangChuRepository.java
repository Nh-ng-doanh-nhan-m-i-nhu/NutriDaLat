package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.CauHinhTrangChuEntity;

import java.util.Optional;

@Repository
public interface CauHinhTrangChuRepository extends JpaRepository<CauHinhTrangChuEntity, Long> {
    Optional<CauHinhTrangChuEntity> findByMaCauHinh(String maCauHinh);
}
