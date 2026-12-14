package com.dung.seoanalyzer.seoanalyzer.service;

import com.dung.seoanalyzer.seoanalyzer.entity.AppUser;
import com.dung.seoanalyzer.seoanalyzer.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;

/** Nghiệp vụ tài khoản: đăng ký người dùng mới. */
@Service
public class UserService {

    /** BCrypt chỉ dùng 72 byte đầu của mật khẩu; dài hơn sẽ bị từ chối thay vì cắt ngầm. */
    static final int BCRYPT_MAX_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Tạo tài khoản mới. Mật khẩu được băm bằng BCrypt trước khi lưu.
     *
     * @throws RegistrationException khi dữ liệu không hợp lệ; field cho biết ô nhập bị lỗi
     */
    @Transactional
    public AppUser register(String rawUsername, String password, String confirmPassword) {
        String username = normalize(rawUsername);
        if (password == null || !password.equals(confirmPassword)) {
            throw new RegistrationException("confirmPassword", "Mật khẩu nhập lại không khớp.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new RegistrationException("password",
                    "Mật khẩu quá dài (tối đa " + BCRYPT_MAX_BYTES + " byte; chữ có dấu chiếm 2–3 byte).");
        }
        if (userRepository.existsByUsername(username)) {
            throw new RegistrationException("username", "Tên đăng nhập này đã được sử dụng.");
        }
        try {
            return userRepository.saveAndFlush(
                    new AppUser(username, passwordEncoder.encode(password), LocalDateTime.now()));
        } catch (DataIntegrityViolationException e) {
            // Hai người đăng ký cùng tên đúng một lúc: ràng buộc UNIQUE của CSDL chặn người thứ hai
            throw new RegistrationException("username", "Tên đăng nhập này đã được sử dụng.");
        }
    }

    static String normalize(String username) {
        return username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
    }

    /** Lỗi đăng ký gắn với một ô nhập cụ thể của form. */
    public static class RegistrationException extends RuntimeException {
        private final String field;

        public RegistrationException(String field, String message) {
            super(message);
            this.field = field;
        }

        public String getField() {
            return field;
        }
    }
}
