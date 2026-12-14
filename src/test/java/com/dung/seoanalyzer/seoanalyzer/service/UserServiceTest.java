package com.dung.seoanalyzer.seoanalyzer.service;

import com.dung.seoanalyzer.seoanalyzer.entity.AppUser;
import com.dung.seoanalyzer.seoanalyzer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Kiểm thử nghiệp vụ đăng ký: băm mật khẩu, chuẩn hoá tên, chặn trùng và dữ liệu sai. */
class UserServiceTest {

    private UserRepository repository;
    private PasswordEncoder encoder;
    private UserService service;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        encoder = new BCryptPasswordEncoder();
        service = new UserService(repository, encoder);
        when(repository.saveAndFlush(any(AppUser.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void storesBcryptHashAndLowercaseUsername() {
        AppUser user = service.register("  Dung.Nguyen ", "matkhau123", "matkhau123");

        assertEquals("dung.nguyen", user.getUsername());
        assertNotEquals("matkhau123", user.getPasswordHash());
        assertTrue(user.getPasswordHash().startsWith("$2"), "chuỗi băm phải theo định dạng BCrypt");
        assertTrue(encoder.matches("matkhau123", user.getPasswordHash()));
    }

    @Test
    void rejectsDuplicateUsername() {
        when(repository.existsByUsername("dung")).thenReturn(true);

        UserService.RegistrationException e = assertThrows(UserService.RegistrationException.class,
                () -> service.register("Dung", "matkhau123", "matkhau123"));
        assertEquals("username", e.getField());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsPasswordMismatch() {
        UserService.RegistrationException e = assertThrows(UserService.RegistrationException.class,
                () -> service.register("dung", "matkhau123", "matkhau124"));
        assertEquals("confirmPassword", e.getField());
    }

    @Test
    void rejectsPasswordLongerThanBcryptLimit() {
        String longPassword = "ă".repeat(40); // 40 ký tự nhưng 80 byte UTF-8
        UserService.RegistrationException e = assertThrows(UserService.RegistrationException.class,
                () -> service.register("dung", longPassword, longPassword));
        assertEquals("password", e.getField());
    }
}
