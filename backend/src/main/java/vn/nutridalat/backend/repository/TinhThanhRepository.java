package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.TinhThanhEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface TinhThanhRepository extends JpaRepository<TinhThanhEntity, Long> {
    List<TinhThanhEntity> findByDangHieuLucTrueOrderByTenAsc();
    Optional<TinhThanhEntity> findByMa(String ma);
}
