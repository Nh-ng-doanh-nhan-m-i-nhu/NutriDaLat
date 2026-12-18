package vn.nutridalat.backend.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import vn.nutridalat.backend.security.BoLocXacThucJwt;
import vn.nutridalat.backend.security.DichVuChiTietNguoiDung;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class CauHinhBaoMat {

    @Value("${nutridalat.cors.allowed-origins:http://localhost:5173}")
    private String allowedOriginsRaw;

    private final BoLocXacThucJwt boLocXacThucJwt;
    private final DichVuChiTietNguoiDung dichVuChiTietNguoiDung;

    public CauHinhBaoMat(BoLocXacThucJwt boLocXacThucJwt, DichVuChiTietNguoiDung dichVuChiTietNguoiDung) {
        this.boLocXacThucJwt = boLocXacThucJwt;
        this.dichVuChiTietNguoiDung = dichVuChiTietNguoiDung;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request, response, denied) -> response.setStatus(HttpStatus.FORBIDDEN.value())))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ASYNC).permitAll()
                        .requestMatchers("/api/v1/he-thong/suc-khoe", "/actuator/health").permitAll()
                        .requestMatchers("/api/v1/cong-khai/**").permitAll()
                        .requestMatchers("/api/v1/xac-thuc/dang-nhap", "/api/v1/xac-thuc/dang-nhap-chung").permitAll()
                        .requestMatchers("/api/v1/khach-hang/dang-ky", "/api/v1/khach-hang/dang-nhap",
                                "/api/v1/khach-hang/xac-minh", "/api/v1/khach-hang/xac-minh/yeu-cau",
                                "/api/v1/khach-hang/khoi-phuc/**").permitAll()
                        .requestMatchers("/api/v1/khach-hang/**").hasAuthority("ROLE_KHACH_HANG")
                        .requestMatchers("/api/v1/xac-thuc/**").authenticated()
                        .requestMatchers("/api/v1/quan-tri/**").access(
                                new WebExpressionAuthorizationManager("isAuthenticated() and !hasAuthority('ROLE_KHACH_HANG')"))
                        .anyRequest().authenticated())
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(boLocXacThucJwt, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(dichVuChiTietNguoiDung);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        List<String> origins = Arrays.stream(allowedOriginsRaw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Idempotency-Key", "X-Request-Id"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
