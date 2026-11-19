package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.BannerEntity;

import java.util.List;

@Repository
public interface BannerRepository extends JpaRepository<BannerEntity, Long> {
    List<BannerEntity> findByDangHoatDongTrueOrderByThuTuAsc();
    List<BannerEntity> findAllByOrderByThuTuAsc();
}
