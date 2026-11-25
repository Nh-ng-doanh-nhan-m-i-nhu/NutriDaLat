package vn.nutridalat.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;

import java.util.Optional;

@Repository
public interface TaiKhoanNoiBoRepository extends JpaRepository<TaiKhoanNoiBoEntity, Long> {

    @Query(value = """
        SELECT DISTINCT tk FROM TaiKhoanNoiBoEntity tk
        LEFT JOIN tk.vaiTros vt
        WHERE (:tuKhoa IS NULL OR
               LOWER(tk.tenDangNhap) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR
               LOWER(tk.hoTen) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR
               LOWER(COALESCE(tk.email, '')) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR
               COALESCE(tk.soDienThoai, '') LIKE CONCAT('%', :tuKhoa, '%'))
          AND (:maVaiTro IS NULL OR vt.ma = :maVaiTro)
          AND (:dangHoatDong IS NULL OR tk.dangHoatDong = :dangHoatDong)
        """,
        countQuery = """
        SELECT COUNT(DISTINCT tk.id) FROM TaiKhoanNoiBoEntity tk
        LEFT JOIN tk.vaiTros vt
        WHERE (:tuKhoa IS NULL OR
               LOWER(tk.tenDangNhap) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR
               LOWER(tk.hoTen) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR
               LOWER(COALESCE(tk.email, '')) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR
               COALESCE(tk.soDienThoai, '') LIKE CONCAT('%', :tuKhoa, '%'))
          AND (:maVaiTro IS NULL OR vt.ma = :maVaiTro)
          AND (:dangHoatDong IS NULL OR tk.dangHoatDong = :dangHoatDong)
        """)
    Page<TaiKhoanNoiBoEntity> timKiemQuanTri(
            @Param("tuKhoa") String tuKhoa,
            @Param("maVaiTro") String maVaiTro,
            @Param("dangHoatDong") Boolean dangHoatDong,
            Pageable pageable
    );

    long countByDangHoatDongTrue();

    long countByDangHoatDongFalse();

    @Query("SELECT COUNT(DISTINCT tk.id) FROM TaiKhoanNoiBoEntity tk JOIN tk.vaiTros vt WHERE vt.ma = :maVaiTro")
    long demSoTaiKhoanTheoMaVaiTro(@Param("maVaiTro") String maVaiTro);

    @Query("SELECT COUNT(DISTINCT tk.id) FROM TaiKhoanNoiBoEntity tk JOIN tk.vaiTros vt " +
            "WHERE vt.ma = :maVaiTro AND tk.dangHoatDong = true")
    long demSoTaiKhoanHoatDongTheoMaVaiTro(@Param("maVaiTro") String maVaiTro);

    Optional<TaiKhoanNoiBoEntity> findByTenDangNhap(String tenDangNhap);

    boolean existsByTenDangNhap(String tenDangNhap);

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
        SELECT tk FROM TaiKhoanNoiBoEntity tk
        LEFT JOIN FETCH tk.vaiTros vt
        LEFT JOIN FETCH vt.quyens
        WHERE tk.tenDangNhap = :tenDangNhap
    """)
    Optional<TaiKhoanNoiBoEntity> timTheoTenDangNhapKemVaiTroVaQuyen(@Param("tenDangNhap") String tenDangNhap);
}
