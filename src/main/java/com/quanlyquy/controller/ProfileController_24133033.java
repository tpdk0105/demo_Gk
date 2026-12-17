package com.quanlyquy.controller;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.dto.ProfileForm_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.service.UserService_24133033;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Trang Profile của User (/user/profile) và Admin (/admin/profile). */
@Controller
public class ProfileController_24133033 {

    private final UserService_24133033 userService;

    public ProfileController_24133033(UserService_24133033 userService) {
        this.userService = userService;
    }

    @GetMapping({"/user/profile", "/admin/profile"})
    public String profile(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                          HttpServletRequest request, Model model) {
        User_24133033 user = userService.findById(currentUser.getId());
        ProfileForm_24133033 form = new ProfileForm_24133033();
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setPhone(user.getPhone());
        model.addAttribute("profileForm", form);
        model.addAttribute("profileUser", user);
        model.addAttribute("profileUrl", request.getServletPath());
        return "profile";
    }

    @PostMapping({"/user/profile", "/admin/profile"})
    public String updateProfile(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                                @Valid @ModelAttribute("profileForm") ProfileForm_24133033 form,
                                BindingResult result,
                                HttpServletRequest request,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirect) {
        String url = request.getServletPath();
        if (!result.hasErrors()) {
            try {
                User_24133033 updated = userService.updateProfile(currentUser.getId(), form);
                session.setAttribute(AppConstants_24133033.SESSION_USER, updated);
                redirect.addFlashAttribute("successMessage", "Đã cập nhật thông tin cá nhân");
                return "redirect:" + url;
            } catch (BusinessException_24133033 e) {
                ControllerUtils_24133033.reject(result, e);
            }
        }
        model.addAttribute("profileUser", userService.findById(currentUser.getId()));
        model.addAttribute("profileUrl", url);
        return "profile";
    }
}
