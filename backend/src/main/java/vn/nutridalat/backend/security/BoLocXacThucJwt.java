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
                String loaiTaiKhoan = jwtService.layLoaiTaiKhoanTuToken(token);
                UserDetails userDetails;
                if ("KHACH_HANG".equals(loaiTaiKhoan)) {
                    Long customerId = jwtService.layIdTaiKhoanTuToken(token);
                    if (customerId == null || !tenDangNhap.equals("khach:" + customerId)) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Phiên đăng nhập không hợp lệ");
                        return;
                    }
                    userDetails = dichVuChiTietNguoiDung.loadKhachHangById(customerId);
                } else if ("NOI_BO".equals(loaiTaiKhoan)) {
                    userDetails = dichVuChiTietNguoiDung.loadUserByUsername(tenDangNhap);
                } else {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Loại tài khoản không hợp lệ");
                    return;
                }

                if (userDetails.isEnabled()) {
                    if (userDetails instanceof TaiKhoanPrincipal principal
                            && principal.getUpdatedAt() != null
                            && jwtService.layPhienBanTaiKhoanTuToken(token)
                                    != principal.getUpdatedAt().toInstant().toEpochMilli()) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                                "Phiên đăng nhập đã hết hiệu lực. Vui lòng đăng nhập lại");
                        return;
                    }
                    if (userDetails instanceof TaiKhoanKhachHangPrincipal principal
                            && principal.getUpdatedAt() != null
                            && jwtService.layPhienBanTaiKhoanTuToken(token)
                                    != principal.getUpdatedAt().toInstant().toEpochMilli()) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                                "Phiên đăng nhập khách đã hết hiệu lực. Vui lòng đăng nhập lại");
                        return;
                    }
                    if (userDetails instanceof TaiKhoanPrincipal principal
                            && principal.isDoiMatKhauLanDau()
                            && !duocPhepKhiDoiMatKhauLanDau(request)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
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

    private String trichXuatToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private boolean duocPhepKhiDoiMatKhauLanDau(HttpServletRequest request) {
        String path = request.getServletPath();
        return ("GET".equalsIgnoreCase(request.getMethod())
                        && "/api/v1/xac-thuc/thong-tin-ca-nhan".equals(path))
                || ("PUT".equalsIgnoreCase(request.getMethod())
                        && "/api/v1/xac-thuc/doi-mat-khau".equals(path))
                || ("POST".equalsIgnoreCase(request.getMethod())
                        && "/api/v1/xac-thuc/dang-xuat".equals(path));
    }
}
