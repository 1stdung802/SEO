package com.dung.seoanalyzer.seoanalyzer.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Cấu hình xác thực và phân quyền.
 * <p>
 * Hai chuỗi bộ lọc (filter chain) độc lập:
 * <ol>
 *   <li>{@code /api/**}: REST API cho script và công cụ khác. Xác thực bằng HTTP Basic
 *       trên mỗi yêu cầu, không tạo phiên đăng nhập (stateless). Thiếu hoặc sai tài khoản
 *       thì trả 401.</li>
 *   <li>Phần còn lại: giao diện web. Đăng nhập bằng form, lưu phiên bằng cookie, giữ
 *       nguyên bảo vệ CSRF cho mọi form POST (Thymeleaf tự chèn token khi dùng th:action).</li>
 * </ol>
 * Mọi chức năng đều yêu cầu đăng nhập vì mỗi lần phân tích tốn hạn mức PageSpeed Insights
 * và mỗi lần tạo gợi ý tốn hạn mức Gemini.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurity(HttpSecurity http, AppUserDetailsService users) throws Exception {
        http.securityMatcher("/api/**")
                .userDetailsService(users)
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain webSecurity(HttpSecurity http, AppUserDetailsService users) throws Exception {
        // Chỉ định rõ nguồn tài khoản là bảng users, không phụ thuộc vào việc Spring tự dò bean
        http.userDetailsService(users)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/css/**", "/js/**", "/favicon.ico", "/error")
                        .permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", false)
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());
        return http.build();
    }

    /** BCrypt: hàm băm chậm có chủ đích, tự sinh muối ngẫu nhiên cho từng mật khẩu. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
