package vn.nutridalat.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class BoLocXacThucJwt extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final DichVuChiTietNguoiDung dichVuChiTietNguoiDung;

    public BoLocXacThucJwt(JwtService jwtService, DichVuChiTietNguoiDung dichVuChiTietNguoiDung) {
        this.jwtService = jwtService;
        this.dichVuChiTietNguoiDung = dichVuChiTietNguoiDung;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String token = trichXuatToken(request);

        if (StringUtils.hasText(token) && jwtService.hopLeToken(token)) {
            String tenDangNhap = jwtService.layTenDangNhapTuToken(token);

            if (tenDangNhap != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = dichVuChiTietNguoiDung.loadUserByUsername(tenDangNhap);

                if (userDetails.isEnabled()) {
                    if (userDetails instanceof TaiKhoanPrincipal principal
                            && principal.isDoiMatKhauLanDau()
                            && !duocPhepKhiCanDoiMatKhau(request)) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Vui lòng đổi mật khẩu trước khi tiếp tục");
                        return;
                    }

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean duocPhepKhiCanDoiMatKhau(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String method = request.getMethod();
        return ("PUT".equals(method) && "/api/v1/xac-thuc/doi-mat-khau".equals(uri))
                || ("POST".equals(method) && "/api/v1/xac-thuc/dang-xuat".equals(uri))
                || ("GET".equals(method) && "/api/v1/xac-thuc/thong-tin-ca-nhan".equals(uri));
    }

    private String trichXuatToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
