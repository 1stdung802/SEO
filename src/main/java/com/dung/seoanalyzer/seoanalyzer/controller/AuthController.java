package com.dung.seoanalyzer.seoanalyzer.controller;

import com.dung.seoanalyzer.seoanalyzer.dto.RegisterForm;
import com.dung.seoanalyzer.seoanalyzer.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

/**
 * Trang đăng nhập và đăng ký.
 * Việc kiểm tra mật khẩu khi đăng nhập (POST /login) và đăng xuất (POST /logout)
 * do Spring Security xử lý, controller này chỉ hiển thị trang.
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(Principal principal) {
        return principal != null ? "redirect:/" : "login";
    }

    @GetMapping("/register")
    public String registerForm(Principal principal, Model model) {
        if (principal != null) {
            return "redirect:/";
        }
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult errors) {
        if (errors.hasErrors()) {
            return "register";
        }
        try {
            userService.register(form.getUsername(), form.getPassword(), form.getConfirmPassword());
        } catch (UserService.RegistrationException e) {
            errors.rejectValue(e.getField(), "invalid", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }
}
