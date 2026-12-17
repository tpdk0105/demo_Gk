package com.quanlyquy.controller;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.dto.CategoryForm_24133033;
import com.quanlyquy.dto.ProjectForm_24133033;
import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.Category_24133033;
import com.quanlyquy.entity.Project_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.service.CategoryService_24133033;
import com.quanlyquy.service.ProjectService_24133033;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Nhiệm vụ (Project) của thành viên: khai báo kèm ảnh minh chứng, xem danh sách, xem chi tiết (Câu 4),
 * sửa / xóa khi chưa duyệt; đề xuất danh mục mới.
 */
@Controller
@RequestMapping("/user")
public class ProjectController_24133033 {

    private final ProjectService_24133033 projectService;
    private final CategoryService_24133033 categoryService;

    public ProjectController_24133033(ProjectService_24133033 projectService,
                                      CategoryService_24133033 categoryService) {
        this.projectService = projectService;
        this.categoryService = categoryService;
    }

    @GetMapping("/projects")
    public String list(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        ApprovalStatus_24133033 statusFilter = ControllerUtils_24133033.parseStatus(status);
        Page<Project_24133033> result = projectService.search(currentUser.getId(), keyword, statusFilter, page);
        model.addAttribute("pageData", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", statusFilter == null ? "" : statusFilter.name());
        model.addAttribute("statuses", ApprovalStatus_24133033.values());
        return "user/projects";
    }

    /** Câu 4: trang chi tiết một nhiệm vụ, có ảnh minh chứng. */
    @GetMapping("/projects/{id}")
    public String detail(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                         @PathVariable Long id, Model model) {
        model.addAttribute("project", projectService.findDetail(id, currentUser));
        return "project-detail";
    }

    @GetMapping("/projects/new")
    public String createForm(Model model) {
        model.addAttribute("projectForm", new ProjectForm_24133033());
        addFormData(model, null);
        return "user/project-form";
    }

    @GetMapping("/projects/{id}/edit")
    public String editForm(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                           @PathVariable Long id, Model model, RedirectAttributes redirect) {
        Project_24133033 project = projectService.findDetail(id, currentUser);
        if (!project.isEditable()) {
            redirect.addFlashAttribute("errorMessage", "Nhiệm vụ đã được duyệt, không thể sửa");
            return "redirect:/user/projects/" + id;
        }
        model.addAttribute("projectForm", projectService.toForm(project));
        model.addAttribute("project", project);
        addFormData(model, project.getCategory());
        return "user/project-form";
    }

    @PostMapping("/projects/save")
    public String save(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                       @Valid @ModelAttribute("projectForm") ProjectForm_24133033 form,
                       BindingResult result,
                       @RequestParam(value = "evidence", required = false) MultipartFile evidence,
                       Model model,
                       RedirectAttributes redirect) {
        Project_24133033 existing = form.getId() == null ? null : projectService.findDetail(form.getId(), currentUser);
        if (!result.hasErrors()) {
            try {
                Project_24133033 saved = projectService.save(form, evidence, currentUser);
                redirect.addFlashAttribute("successMessage", (existing == null ? "Đã khai báo" : "Đã cập nhật")
                        + " nhiệm vụ " + saved.getCode() + ". Nhiệm vụ đang chờ Admin duyệt.");
                return "redirect:/user/projects/" + saved.getId();
            } catch (BusinessException_24133033 e) {
                ControllerUtils_24133033.reject(result, e);
            }
        }
        model.addAttribute("project", existing);
        addFormData(model, existing == null ? null : existing.getCategory());
        return "user/project-form";
    }

    @PostMapping("/projects/{id}/delete")
    public String delete(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                         @PathVariable Long id, RedirectAttributes redirect) {
        try {
            projectService.delete(id, currentUser);
            redirect.addFlashAttribute("successMessage", "Đã xóa nhiệm vụ");
        } catch (BusinessException_24133033 e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/user/projects/" + id;
        }
        return "redirect:/user/projects";
    }

    // ===== Đề xuất danh mục =====

    @GetMapping("/categories/propose")
    public String proposeForm(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                              Model model) {
        model.addAttribute("categoryForm", new CategoryForm_24133033());
        model.addAttribute("myCategories", categoryService.findByCreator(currentUser.getId()));
        return "user/category-propose";
    }

    @PostMapping("/categories/propose")
    public String propose(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                          @Valid @ModelAttribute("categoryForm") CategoryForm_24133033 form,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                categoryService.propose(form, currentUser.getId());
                redirect.addFlashAttribute("successMessage", "Đã gửi đề xuất danh mục, vui lòng chờ Admin duyệt");
                return "redirect:/user/categories/propose";
            } catch (BusinessException_24133033 e) {
                ControllerUtils_24133033.reject(result, e);
            }
        }
        model.addAttribute("myCategories", categoryService.findByCreator(currentUser.getId()));
        return "user/category-propose";
    }

    /** Danh mục được chọn: các danh mục đã duyệt, cộng danh mục hiện tại của nhiệm vụ đang sửa. */
    private void addFormData(Model model, Category_24133033 current) {
        List<Category_24133033> categories = new ArrayList<>(categoryService.findApproved());
        if (current != null && categories.stream().noneMatch(c -> Objects.equals(c.getId(), current.getId()))) {
            categories.add(current);
        }
        model.addAttribute("categories", categories);
    }
}
