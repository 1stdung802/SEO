package com.dung.seoanalyzer.seoanalyzer.security;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

/**
 * Đưa tên người dùng đang đăng nhập vào mọi trang (biến currentUser),
 * để thanh điều hướng hiển thị tên và nút Đăng xuất.
 */
@ControllerAdvice
public class CurrentUserAdvice {

    @ModelAttribute("currentUser")
    public String currentUser(Principal principal) {
        return principal == null ? null : principal.getName();
    }
}
