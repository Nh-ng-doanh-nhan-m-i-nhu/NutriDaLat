package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.AnhSanPhamEntity;

import java.util.List;

@Repository
public interface AnhSanPhamRepository extends JpaRepository<AnhSanPhamEntity, Long> {
    List<AnhSanPhamEntity> findBySanPhamIdOrderByThuTuAsc(Long sanPhamId);
}
