package vn.nutridalat.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.NhanXetSanPhamEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface NhanXetSanPhamRepository extends JpaRepository<NhanXetSanPhamEntity, Long> {

    Optional<NhanXetSanPhamEntity> findByChiTietDonHangId(Long chiTietDonHangId);

    Optional<NhanXetSanPhamEntity> findByQuyenTruyCapDonHangId(Long quyenTruyCapDonHangId);

    @Query("""
        SELECT nx FROM NhanXetSanPhamEntity nx
        JOIN nx.chiTietDonHang ctdh
        JOIN ctdh.bienTheSanPham bt
        WHERE bt.sanPhamId = :sanPhamId
          AND nx.trangThai = 'DA_DUYET'
        ORDER BY nx.createdAt DESC
    """)
    List<NhanXetSanPhamEntity> findApprovedBySanPhamId(@Param("sanPhamId") Long sanPhamId);

    Page<NhanXetSanPhamEntity> findByTrangThaiOrderByCreatedAtDesc(String trangThai, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT nx FROM NhanXetSanPhamEntity nx WHERE nx.id = :id")
    Optional<NhanXetSanPhamEntity> timTheoIdDeKiemDuyet(@Param("id") Long id);
}
