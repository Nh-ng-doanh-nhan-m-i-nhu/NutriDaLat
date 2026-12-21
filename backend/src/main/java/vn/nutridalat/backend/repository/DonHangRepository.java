package vn.nutridalat.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.DonHangEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DonHangRepository extends JpaRepository<DonHangEntity, Long> {

    Optional<DonHangEntity> findByMaDonHang(String maDonHang);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DonHangEntity d WHERE d.maDonHang = :maDon")
    Optional<DonHangEntity> findByMaDonHangWithLock(@Param("maDon") String maDon);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DonHangEntity d WHERE d.vietqrMaThanhToan = :maThanhToan")
    Optional<DonHangEntity> findByVietqrMaThanhToanWithLock(@Param("maThanhToan") String maThanhToan);
    boolean existsByVietqrSepayGiaoDichId(UUID id);

    List<DonHangEntity> findTop5BySoDienThoaiInOrderByCreatedAtDescIdDesc(List<String> soDienThoais);

    boolean existsByVietqrSoTaiKhoanAndVietqrMaGiaoDichIgnoreCase(String taiKhoan, String maGiaoDich);
    Optional<DonHangEntity> findByMaDonHangAndTaiKhoanKhachHang_Id(String maDonHang, Long khachId);

    Optional<DonHangEntity> findByMaVanDonDoiTac(String maVanDonDoiTac);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DonHangEntity d WHERE d.maVanDonDoiTac = :maVanDon")
    Optional<DonHangEntity> findByMaVanDonDoiTacWithLock(@Param("maVanDon") String maVanDon);

    Optional<DonHangEntity> findByKhoaIdempotency(String khoaIdempotency);

    boolean existsByKhoaIdempotency(String khoaIdempotency);

    /**
     * Khóa bi quan đơn hàng phục vụ cập nhật trạng thái an toàn (DB-T01, DB-T06)
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DonHangEntity d WHERE d.id = :id")
    Optional<DonHangEntity> findByIdWithLock(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DonHangEntity d WHERE d.thanhToanMaPhien = :maPhien")
    Optional<DonHangEntity> findByThanhToanMaPhienWithLock(@Param("maPhien") String maPhien);

    @Query("""
        SELECT d FROM DonHangEntity d
        WHERE (:trangThai IS NULL OR d.trangThai = :trangThai)
          AND (:tuKhoa IS NULL OR LOWER(d.maDonHang) LIKE LOWER(CONCAT('%', CAST(:tuKhoa AS string), '%'))
                               OR LOWER(d.hoTenNguoiNhan) LIKE LOWER(CONCAT('%', CAST(:tuKhoa AS string), '%'))
                               OR d.soDienThoai LIKE CONCAT('%', CAST(:tuKhoa AS string), '%'))
    """)
    Page<DonHangEntity> timKiemQuanTri(
            @Param("trangThai") String trangThai,
            @Param("tuKhoa") String tuKhoa,
            Pageable pageable
    );

    Page<DonHangEntity> findByTaiKhoanKhachHang_IdOrderByCreatedAtDesc(
            Long taiKhoanKhachHangId,
            Pageable pageable
    );

    Optional<DonHangEntity> findByIdAndTaiKhoanKhachHang_Id(Long id, Long taiKhoanKhachHangId);

    java.util.List<DonHangEntity> findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtAsc(
            java.time.OffsetDateTime batDau,
            java.time.OffsetDateTime ketThuc
    );
}
