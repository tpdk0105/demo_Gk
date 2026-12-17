package com.quanlyquy.controller;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.dto.CategoryForm_24133033;
import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.CategoryType_24133033;
import com.quanlyquy.entity.Category_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.service.CategoryService_24133033;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Câu 5: CRUD bảng Category (xem, thêm, sửa, xóa, duyệt, từ chối có lý do),
 * tìm theo tên hoặc mã, phân trang 10 dòng mỗi trang.
 */
@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController_24133033 {

    private final CategoryService_24133033 categoryService;

    public AdminCategoryController_24133033(CategoryService_24133033 categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        ApprovalStatus_24133033 statusFilter = ControllerUtils_24133033.parseStatus(status);
        Page<Category_24133033> result = categoryService.search(keyword, statusFilter, page);
        model.addAttribute("pageData", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", statusFilter == null ? "" : statusFilter.name());
        model.addAttribute("statuses", ApprovalStatus_24133033.values());
        return "admin/categories";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("categoryForm", new CategoryForm_24133033());
        model.addAttribute("types", CategoryType_24133033.values());
        return "admin/category-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("categoryForm", categoryService.toForm(categoryService.findById(id)));
        model.addAttribute("types", CategoryType_24133033.values());
        return "admin/category-form";
    }

    @PostMapping("/save")
    public String save(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                       @Valid @ModelAttribute("categoryForm") CategoryForm_24133033 form,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                if (form.getId() == null) {
                    categoryService.create(form, currentUser.getId());
                    redirect.addFlashAttribute("successMessage", "Đã thêm danh mục");
                } else {
                    categoryService.update(form.getId(), form);
                    redirect.addFlashAttribute("successMessage", "Đã cập nhật danh mục");
                }
                return "redirect:/admin/categories";
            } catch (BusinessException_24133033 e) {
                ControllerUtils_24133033.reject(result, e);
            }
        }
        model.addAttribute("types", CategoryType_24133033.values());
        return "admin/category-form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @RequestParam(required = false) String back,
                         RedirectAttributes redirect) {
        try {
            categoryService.delete(id);
            redirect.addFlashAttribute("successMessage", "Đã xóa danh mục");
        } catch (BusinessException_24133033 e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return redirectBack(back);
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, @RequestParam(required = false) String back,
                          RedirectAttributes redirect) {
        categoryService.approve(id);
        redirect.addFlashAttribute("successMessage", "Đã duyệt danh mục");
        return redirectBack(back);
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam(required = false) String rejectReason,
                         @RequestParam(required = false) String back,
                         RedirectAttributes redirect) {
        try {
            categoryService.reject(id, rejectReason);
            redirect.addFlashAttribute("successMessage", "Đã từ chối danh mục");
        } catch (BusinessException_24133033 e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return redirectBack(back);
    }

    private String redirectBack(String back) {
        if (back != null && back.startsWith("/admin/categories") && !back.contains("//")) {
            return "redirect:" + back;
        }
        return "redirect:/admin/categories";
    }
}
