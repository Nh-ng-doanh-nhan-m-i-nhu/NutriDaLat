package vn.nutridalat.backend.security;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import vn.nutridalat.backend.entity.TaiKhoanKhachHangEntity;

public class TaiKhoanKhachHangPrincipal implements UserDetails {
    private final Long id;
    private final String passwordHash;
    private final String hoTen;
    private final String email;
    private final String soDienThoai;
    private final boolean enabled;
    private final OffsetDateTime updatedAt;

    public TaiKhoanKhachHangPrincipal(TaiKhoanKhachHangEntity entity) {
        id = entity.getId();
        passwordHash = entity.getMatKhauHash();
        hoTen = entity.getHoTen();
        email = entity.getEmail();
        soDienThoai = entity.getSoDienThoai();
        enabled = Boolean.TRUE.equals(entity.getDangHoatDong());
        updatedAt = entity.getUpdatedAt();
    }

    public Long getId() { return id; }
    public String getHoTen() { return hoTen; }
    public String getEmail() { return email; }
    public String getSoDienThoai() { return soDienThoai; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_KHACH_HANG"));
    }
    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return "khach:" + id; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return enabled; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return enabled; }
}
