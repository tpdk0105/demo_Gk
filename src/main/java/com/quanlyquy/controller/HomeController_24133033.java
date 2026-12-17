package com.quanlyquy.controller;

import com.quanlyquy.service.CategoryService_24133033;
import com.quanlyquy.service.DashboardService_24133033;
import com.quanlyquy.service.UserService_24133033;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Trang chủ chung (khách chưa đăng nhập). */
@Controller
public class HomeController_24133033 {

    private final DashboardService_24133033 dashboardService;
    private final UserService_24133033 userService;
    private final CategoryService_24133033 categoryService;

    public HomeController_24133033(DashboardService_24133033 dashboardService,
                                   UserService_24133033 userService,
                                   CategoryService_24133033 categoryService) {
        this.dashboardService = dashboardService;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("fundBalance", dashboardService.getFundBalance());
        model.addAttribute("memberCount", userService.findMembers().size());
        model.addAttribute("categories", categoryService.findApproved());
        return "home";
    }
}
