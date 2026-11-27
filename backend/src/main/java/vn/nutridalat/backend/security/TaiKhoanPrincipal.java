package vn.nutridalat.backend.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import vn.nutridalat.backend.entity.QuyenEntity;
import vn.nutridalat.backend.entity.TaiKhoanNoiBoEntity;
import vn.nutridalat.backend.entity.VaiTroEntity;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.time.OffsetDateTime;

public class TaiKhoanPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String passwordHash;
    private final String hoTen;
    private final String email;
    private final boolean enabled;
    private final boolean doiMatKhauLanDau;
    private final OffsetDateTime updatedAt;
    private final Set<GrantedAuthority> authorities;

    public TaiKhoanPrincipal(TaiKhoanNoiBoEntity entity) {
        this.id = entity.getId();
        this.username = entity.getTenDangNhap();
        this.passwordHash = entity.getMatKhauHash();
        this.hoTen = entity.getHoTen();
        this.email = entity.getEmail();
        this.enabled = Boolean.TRUE.equals(entity.getDangHoatDong()) && entity.getDisabledAt() == null;
        this.doiMatKhauLanDau = Boolean.TRUE.equals(entity.getDoiMatKhauLanDau());
        this.updatedAt = entity.getUpdatedAt();

        Set<GrantedAuthority> auths = new HashSet<>();
        if (entity.getVaiTros() != null) {
            for (VaiTroEntity vt : entity.getVaiTros()) {
                if (Boolean.TRUE.equals(vt.getDangHoatDong())) {
                    auths.add(new SimpleGrantedAuthority("ROLE_" + vt.getMa()));
                    if (vt.getQuyens() != null) {
                        for (QuyenEntity q : vt.getQuyens()) {
                            auths.add(new SimpleGrantedAuthority(q.getMa()));
                        }
                    }
                }
            }
        }
        this.authorities = auths;
    }

    public Long getId() { return id; }
    public String getHoTen() { return hoTen; }
    public String getEmail() { return email; }
    public boolean isDoiMatKhauLanDau() { return doiMatKhauLanDau; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public String getUsername() { return username; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return enabled; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return enabled; }
}
