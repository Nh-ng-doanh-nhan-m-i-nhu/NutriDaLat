package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.ChiTietHangHoanEntity;

import java.util.List;

@Repository
public interface ChiTietHangHoanRepository extends JpaRepository<ChiTietHangHoanEntity, Long> {
    List<ChiTietHangHoanEntity> findByPhieuHoanHangId(Long phieuHoanHangId);
}
