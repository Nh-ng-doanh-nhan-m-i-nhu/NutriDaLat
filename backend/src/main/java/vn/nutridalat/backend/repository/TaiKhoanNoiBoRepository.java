package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;

import java.util.Optional;

@Repository
public interface TaiKhoanNoiBoRepository extends JpaRepository<TaiKhoanNoiBoEntity, Long> {

    Optional<TaiKhoanNoiBoEntity> findByTenDangNhap(String tenDangNhap);

    boolean existsByTenDangNhap(String tenDangNhap);

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("SELECT COUNT(DISTINCT tk.id) FROM TaiKhoanNoiBoEntity tk JOIN tk.vaiTros vt " +
            "WHERE vt.ma = 'ADMIN' AND tk.dangHoatDong = true")
    long demAdminDangHoatDong();

    @Query("""
        SELECT tk FROM TaiKhoanNoiBoEntity tk
        LEFT JOIN FETCH tk.vaiTros vt
        LEFT JOIN FETCH vt.quyens
        WHERE tk.tenDangNhap = :tenDangNhap
    """)
    Optional<TaiKhoanNoiBoEntity> timTheoTenDangNhapKemVaiTroVaQuyen(@Param("tenDangNhap") String tenDangNhap);
}
