package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.PhuongXaEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface PhuongXaRepository extends JpaRepository<PhuongXaEntity, Long> {
    Optional<PhuongXaEntity> findByMa(String ma);

    List<PhuongXaEntity> findByTinhThanhIdAndDangHieuLucTrueOrderByTenAsc(Long tinhThanhId);

    @Query("SELECT px FROM PhuongXaEntity px LEFT JOIN FETCH px.tinhThanh WHERE px.id = :id AND px.tinhThanhId = :tinhThanhId")
    Optional<PhuongXaEntity> findByIdAndTinhThanhId(@Param("id") Long id, @Param("tinhThanhId") Long tinhThanhId);
}
