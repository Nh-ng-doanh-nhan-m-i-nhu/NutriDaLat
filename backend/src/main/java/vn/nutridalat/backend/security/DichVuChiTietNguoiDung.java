package vn.nutridalat.backend.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;
import vn.nutridalat.backend.repository.TaiKhoanKhachHangRepository;
import vn.nutridalat.backend.repository.TaiKhoanNoiBoRepository;

@Service
public class DichVuChiTietNguoiDung implements UserDetailsService {

    private final TaiKhoanNoiBoRepository taiKhoanRepository;
    private final TaiKhoanKhachHangRepository taiKhoanKhachHangRepository;

    public DichVuChiTietNguoiDung(TaiKhoanNoiBoRepository taiKhoanRepository,
                                  TaiKhoanKhachHangRepository taiKhoanKhachHangRepository) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.taiKhoanKhachHangRepository = taiKhoanKhachHangRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        TaiKhoanNoiBoEntity tk = taiKhoanRepository.timTheoTenDangNhapKemVaiTroVaQuyen(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));

        return new TaiKhoanPrincipal(tk);
    }

    @Transactional(readOnly = true)
    public TaiKhoanKhachHangPrincipal loadKhachHangById(Long id) throws UsernameNotFoundException {
        TaiKhoanKhachHangEntity khach = taiKhoanKhachHangRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản khách"));
        return new TaiKhoanKhachHangPrincipal(khach);
    }
}
