package vn.nutridalat.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.BienTheSanPhamEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface BienTheSanPhamRepository extends JpaRepository<BienTheSanPhamEntity, Long> {

    Optional<BienTheSanPhamEntity> findBySku(String sku);

    boolean existsBySku(String sku);

    List<BienTheSanPhamEntity> findBySanPhamIdAndDeletedAtIsNullOrderByGiaBanAsc(Long sanPhamId);

    /**
     * Khóa bi quan đơn lẻ phục vụ giao dịch cập nhật tồn kho an toàn (DB-T01)
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BienTheSanPhamEntity b WHERE b.id = :id")
    Optional<BienTheSanPhamEntity> findByIdWithLock(@Param("id") Long id);

    /**
     * Khóa bi quan danh sách biến thể theo thứ tự ID tăng dần để chống deadlock (DB-T02, DB-T03)
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BienTheSanPhamEntity b WHERE b.id IN :ids ORDER BY b.id ASC")
    List<BienTheSanPhamEntity> findAllByIdInOrderByIdAscWithLock(@Param("ids") List<Long> ids);
}
