package com.dung.seoanalyzer.seoanalyzer.security;

import com.dung.seoanalyzer.seoanalyzer.repository.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Cầu nối giữa Spring Security và bảng users: khi người dùng đăng nhập,
 * Spring Security gọi hàm này để lấy chuỗi băm mật khẩu rồi tự so khớp bằng BCrypt.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String normalized = username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
        return userRepository.findByUsername(normalized)
                .map(u -> User.withUsername(u.getUsername())
                        .password(u.getPasswordHash())
                        .roles("USER")
                        .build())
                // Thông báo hiển thị cho người dùng vẫn chung chung ("sai tên đăng nhập hoặc mật khẩu"),
                // để không tiết lộ tên đăng nhập nào đã tồn tại.
                .orElseThrow(() -> new UsernameNotFoundException("Không có tài khoản " + normalized));
    }
}
