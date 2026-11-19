package vn.nutridalat.backend.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;

@Service
public class DichVuChiTietNguoiDung implements UserDetailsService {

    private final TaiKhoanNoiBoRepository taiKhoanRepository;

    public DichVuChiTietNguoiDung(TaiKhoanNoiBoRepository taiKhoanRepository) {
        this.taiKhoanRepository = taiKhoanRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.timTheoTenDangNhapKemVaiTroVaQuyen(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));

        return new TaiKhoanPrincipal(tk);
    }
}
