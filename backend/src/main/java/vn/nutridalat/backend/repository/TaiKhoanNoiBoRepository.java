package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;

import java.util.Optional;
import jakarta.persistence.LockModeType;

@Repository
public interface TaiKhoanNoiBoRepository extends JpaRepository<TaiKhoanNoiBoEntity, Long> {

    Optional<TaiKhoanNoiBoEntity> findByTenDangNhap(String tenDangNhap);

    @Query("select tk.tenDangNhap from TaiKhoanNoiBoEntity tk where lower(trim(tk.tenDangNhap)) = :ten")
    java.util.List<String> timTenDangNhapChuan(@Param("ten") String ten);

    @Query("select tk.tenDangNhap from TaiKhoanNoiBoEntity tk where substring(tk.tenDangNhap, 1, 1) " +
            "in ('0','1','2','3','4','5','6','7','8','9','+','(')")
    java.util.List<String> timTenDangNhapDangSo();

    boolean existsByTenDangNhap(String tenDangNhap);

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByDangHoatDongTrue();

    long countByDangHoatDongFalse();

    @Query("SELECT COUNT(DISTINCT tk.id) FROM TaiKhoanNoiBoEntity tk JOIN tk.vaiTros vt WHERE vt.ma = 'ADMIN'")
    long demTatCaAdmin();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT tk FROM TaiKhoanNoiBoEntity tk WHERE LOWER(tk.tenDangNhap) = 'admin'")
    Optional<TaiKhoanNoiBoEntity> khoaTaiKhoanQuanTriGoc();

    @Query(value = """
        SELECT DISTINCT tk FROM TaiKhoanNoiBoEntity tk
        LEFT JOIN tk.vaiTros vt
        WHERE (:tuKhoa IS NULL OR
            LOWER(tk.tenDangNhap) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR
            LOWER(tk.hoTen) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR
            LOWER(COALESCE(tk.email, '')) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) OR
            COALESCE(tk.soDienThoai, '') LIKE CONCAT('%', :tuKhoa, '%'))
          AND (:vaiTro IS NULL OR vt.ma = :vaiTro)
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
          AND (:vaiTro IS NULL OR vt.ma = :vaiTro)
          AND (:dangHoatDong IS NULL OR tk.dangHoatDong = :dangHoatDong)
        """)
    Page<TaiKhoanNoiBoEntity> timKiemQuanTri(
            @Param("tuKhoa") String tuKhoa,
            @Param("vaiTro") String vaiTro,
            @Param("dangHoatDong") Boolean dangHoatDong,
            Pageable pageable
    );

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
