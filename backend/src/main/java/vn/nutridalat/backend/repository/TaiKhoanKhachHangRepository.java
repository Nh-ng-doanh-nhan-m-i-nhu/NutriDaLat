package vn.nutridalat.backend.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;

@Repository
public interface TaiKhoanKhachHangRepository extends JpaRepository<TaiKhoanKhachHangEntity, Long> {

    Optional<TaiKhoanKhachHangEntity> findByEmailIgnoreCase(String email);

    Optional<TaiKhoanKhachHangEntity> findBySoDienThoai(String soDienThoai);

    Optional<TaiKhoanKhachHangEntity> findByEmailIgnoreCaseOrSoDienThoai(String email, String soDienThoai);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsBySoDienThoai(String soDienThoai);
}
