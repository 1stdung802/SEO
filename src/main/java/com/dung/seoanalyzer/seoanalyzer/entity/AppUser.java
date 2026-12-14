package com.dung.seoanalyzer.seoanalyzer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Tài khoản người dùng (bảng "users").
 * <p>
 * Đặt tên lớp là AppUser để không trùng với lớp User của Spring Security.
 * Mật khẩu không bao giờ được lưu dạng rõ: cột password_hash chứa chuỗi băm BCrypt
 * (60 ký tự, đã gồm "muối" ngẫu nhiên riêng cho từng tài khoản).
 */
@Entity
@Table(name = "users")
public class AppUser {

    public static final int MAX_USERNAME_LENGTH = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên đăng nhập, luôn lưu ở dạng chữ thường để "Dung" và "dung" là một tài khoản. */
    @Column(nullable = false, unique = true, length = MAX_USERNAME_LENGTH)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** Constructor rỗng bắt buộc cho JPA. */
    protected AppUser() {
    }

    public AppUser(String username, String passwordHash, LocalDateTime createdAt) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
