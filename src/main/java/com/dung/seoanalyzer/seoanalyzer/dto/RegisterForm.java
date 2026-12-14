package com.dung.seoanalyzer.seoanalyzer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Dữ liệu form đăng ký, kiểm tra hợp lệ bằng Bean Validation. */
public class RegisterForm {

    @NotBlank(message = "Vui lòng nhập tên đăng nhập.")
    @Size(min = 3, max = 30, message = "Tên đăng nhập dài từ 3 đến 30 ký tự.")
    @Pattern(regexp = "[A-Za-z0-9._-]*",
            message = "Tên đăng nhập chỉ gồm chữ cái không dấu, chữ số và các ký tự . _ -")
    private String username;

    @NotBlank(message = "Vui lòng nhập mật khẩu.")
    @Size(min = 8, max = 64, message = "Mật khẩu dài từ 8 đến 64 ký tự.")
    private String password;

    @NotBlank(message = "Vui lòng nhập lại mật khẩu.")
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
