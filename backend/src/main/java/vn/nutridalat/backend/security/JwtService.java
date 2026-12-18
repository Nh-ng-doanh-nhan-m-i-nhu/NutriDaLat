package vn.nutridalat.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMs;

    public JwtService(
            @Value("${nutridalat.jwt.secret:NutriDaLatSuperSecretKeyForJwtAuthenticationMustBeAtLeast256BitsLong2026!}") String secret,
            @Value("${nutridalat.jwt.expiration-ms:86400000}") long expirationMs
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String sinhToken(TaiKhoanPrincipal principal) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        List<String> authorities = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return Jwts.builder()
                .subject(principal.getUsername())
                .claim("userId", principal.getId())
                .claim("accountType", "NOI_BO")
                .claim("hoTen", principal.getHoTen())
                .claim("authorities", authorities)
                .claim("accountVersion", principal.getUpdatedAt() == null
                        ? 0L : principal.getUpdatedAt().toInstant().toEpochMilli())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public String sinhToken(TaiKhoanKhachHangPrincipal principal) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .subject(principal.getUsername())
                .claim("userId", principal.getId())
                .claim("accountType", "KHACH_HANG")
                .claim("authorities", List.of("ROLE_KHACH_HANG"))
                .claim("accountVersion", principal.getUpdatedAt() == null
                        ? 0L : principal.getUpdatedAt().toInstant().toEpochMilli())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public String layTenDangNhapTuToken(String token) {
        return parseClaims(token).getSubject();
    }

    public long layPhienBanTaiKhoanTuToken(String token) {
        Number version = parseClaims(token).get("accountVersion", Number.class);
        return version == null ? -1L : version.longValue();
    }

    public String layLoaiTaiKhoanTuToken(String token) {
        String accountType = parseClaims(token).get("accountType", String.class);
        return accountType == null ? "NOI_BO" : accountType;
    }

    public Long layIdTaiKhoanTuToken(String token) {
        Number id = parseClaims(token).get("userId", Number.class);
        return id == null ? null : id.longValue();
    }

    public boolean hopLeToken(String token) {
        try {
            Claims claims = parseClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
