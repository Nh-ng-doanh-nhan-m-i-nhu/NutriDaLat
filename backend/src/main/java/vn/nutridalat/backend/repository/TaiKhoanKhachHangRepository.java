package vn.nutridalat.backend.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;

@Repository
public interface TaiKhoanKhachHangRepository extends JpaRepository<TaiKhoanKhachHangEntity, Long> {

    Optional<TaiKhoanKhachHangEntity> findByEmailIgnoreCase(String email);

    Optional<TaiKhoanKhachHangEntity> findBySoDienThoai(String soDienThoai);

    Optional<TaiKhoanKhachHangEntity> findByEmailIgnoreCaseOrSoDienThoai(String email, String soDienThoai);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsBySoDienThoai(String soDienThoai);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select k from TaiKhoanKhachHangEntity k where k.id = :id")
    Optional<TaiKhoanKhachHangEntity> khoaTheoId(@Param("id") Long id);

    long countByDangHoatDongTrue();

    long countByDangHoatDongFalse();

    @Query("""
            select k from TaiKhoanKhachHangEntity k
            where (:tuKhoa is null or lower(k.hoTen) like lower(concat('%', :tuKhoa, '%'))
                or lower(coalesce(k.email, '')) like lower(concat('%', :tuKhoa, '%'))
                or coalesce(k.soDienThoai, '') like concat('%', :tuKhoa, '%'))
              and (:dangHoatDong is null or k.dangHoatDong = :dangHoatDong)
              and (:daXacMinh is null
                or (:daXacMinh = true and (k.emailDaXacMinhAt is not null or k.soDienThoaiDaXacMinhAt is not null))
                or (:daXacMinh = false and k.emailDaXacMinhAt is null and k.soDienThoaiDaXacMinhAt is null))
            """)
    Page<TaiKhoanKhachHangEntity> timKiemQuanTri(
            @Param("tuKhoa") String tuKhoa,
            @Param("dangHoatDong") Boolean dangHoatDong,
            @Param("daXacMinh") Boolean daXacMinh,
            Pageable pageable);
}
