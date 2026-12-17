package com.quanlyquy.controller;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.dto.RegisterForm_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.service.AuthService_24133033;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/** Câu 2: Đăng ký, Đăng nhập, Đăng xuất bằng Session. */
@Controller
public class AuthController_24133033 {

    private final AuthService_24133033 authService;

    public AuthController_24133033(AuthService_24133033 authService) {
        this.authService = authService;
    }

    /** Trang chủ theo vai trò sau khi đăng nhập. */
    static String homeOf(User_24133033 user) {
        return user.isAdmin() ? "redirect:/admin/dashboard" : "redirect:/user/dashboard";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute(AppConstants_24133033.SESSION_USER) instanceof User_24133033 user) {
            return homeOf(user);
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam(defaultValue = "") String username,
                        @RequestParam(defaultValue = "") String password,
                        HttpServletRequest request,
                        RedirectAttributes redirect) {
        Optional<User_24133033> user = authService.login(username, password);
        if (user.isEmpty()) {
            // Đăng nhập thất bại: quay lại trang đăng nhập
            redirect.addFlashAttribute("errorMessage", "Sai tên đăng nhập hoặc mật khẩu");
            redirect.addFlashAttribute("username", username);
            return "redirect:/login";
        }
        HttpSession session = request.getSession(true);
        request.changeSessionId(); // chống session fixation
        session.setAttribute(AppConstants_24133033.SESSION_USER, user.get());
        redirect.addFlashAttribute("successMessage", "Đăng nhập thành công. Xin chào " + user.get().getFullName() + "!");
        return homeOf(user.get());
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute(AppConstants_24133033.SESSION_USER) instanceof User_24133033 user) {
            return homeOf(user);
        }
        model.addAttribute("registerForm", new RegisterForm_24133033());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm_24133033 form,
                           BindingResult result,
                           RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            authService.register(form);
        } catch (BusinessException_24133033 e) {
            ControllerUtils_24133033.reject(result, e);
            return "auth/register";
        }
        redirect.addFlashAttribute("successMessage", "Đăng ký thành công. Mời bạn đăng nhập.");
        redirect.addFlashAttribute("username", form.getUsername().trim());
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("successMessage", "Bạn đã đăng xuất.");
        return "redirect:/login";
    }
}
