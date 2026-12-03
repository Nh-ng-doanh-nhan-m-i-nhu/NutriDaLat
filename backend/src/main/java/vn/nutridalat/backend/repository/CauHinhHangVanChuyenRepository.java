package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.CauHinhHangVanChuyenEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface CauHinhHangVanChuyenRepository extends JpaRepository<CauHinhHangVanChuyenEntity, Long> {
    List<CauHinhHangVanChuyenEntity> findAllByOrderByThuTuAscIdAsc();
    Optional<CauHinhHangVanChuyenEntity> findByMaHang(String maHang);
    Optional<CauHinhHangVanChuyenEntity> findFirstByMacDinhTrue();
}
