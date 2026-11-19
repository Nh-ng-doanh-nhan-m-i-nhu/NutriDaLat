package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.AnhNhanXetEntity;

import java.util.List;

@Repository
public interface AnhNhanXetRepository extends JpaRepository<AnhNhanXetEntity, Long> {
    List<AnhNhanXetEntity> findByNhanXetIdOrderByThuTuAsc(Long nhanXetId);
}
