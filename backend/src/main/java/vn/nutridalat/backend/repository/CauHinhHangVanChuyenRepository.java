package vn.nutridalat.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.CauHinhHangVanChuyenEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface CauHinhHangVanChuyenRepository extends JpaRepository<CauHinhHangVanChuyenEntity, Long> {
    List<CauHinhHangVanChuyenEntity> findAllByOrderByThuTuAscIdAsc();
    Optional<CauHinhHangVanChuyenEntity> findByMaHang(String maHang);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<CauHinhHangVanChuyenEntity> findAllByOrderByIdAsc();
}
