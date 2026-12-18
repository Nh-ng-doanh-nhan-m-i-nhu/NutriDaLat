package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.AnhXaDiaGioiVanChuyenEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnhXaDiaGioiVanChuyenRepository extends JpaRepository<AnhXaDiaGioiVanChuyenEntity, Long> {
    Optional<AnhXaDiaGioiVanChuyenEntity> findByPhuongXaIdAndMaHang(Long phuongXaId, String maHang);
    List<AnhXaDiaGioiVanChuyenEntity> findByMaHangOrderByIdAsc(String maHang);
}
