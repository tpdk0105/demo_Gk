package com.quanlyquy.controller;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.dto.ProjectForm_24133033;
import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.Category_24133033;
import com.quanlyquy.entity.Project_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.service.CategoryService_24133033;
import com.quanlyquy.service.ProjectService_24133033;
import com.quanlyquy.service.UserService_24133033;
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
 * Câu 5: Admin duyệt nhiệm vụ thành viên đã khai báo; CRUD (xem, thêm, sửa, xóa, duyệt, từ chối có lý do)
 * bảng Project; tìm theo tên hoặc mã; phân trang 10 nhiệm vụ mỗi trang.
 */
@Controller
@RequestMapping("/admin/projects")
public class AdminProjectController_24133033 {

    private final ProjectService_24133033 projectService;
    private final CategoryService_24133033 categoryService;
    private final UserService_24133033 userService;

    public AdminProjectController_24133033(ProjectService_24133033 projectService,
                                           CategoryService_24133033 categoryService,
                                           UserService_24133033 userService) {
        this.projectService = projectService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        ApprovalStatus_24133033 statusFilter = ControllerUtils_24133033.parseStatus(status);
        Page<Project_24133033> result = projectService.search(null, keyword, statusFilter, page);
        model.addAttribute("pageData", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", statusFilter == null ? "" : statusFilter.name());
        model.addAttribute("statuses", ApprovalStatus_24133033.values());
        return "admin/projects";
    }

    @GetMapping("/{id}")
    public String detail(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                         @PathVariable Long id, Model model) {
        model.addAttribute("project", projectService.findDetail(id, currentUser));
        return "project-detail";
    }

    @PostMapping("/{id}/approve")
    public String approve(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                          @PathVariable Long id,
                          @RequestParam(required = false) String back,
                          RedirectAttributes redirect) {
        projectService.approve(id, currentUser.getId());
        redirect.addFlashAttribute("successMessage", "Đã duyệt nhiệm vụ");
        return redirectBack(back, id);
    }

    @PostMapping("/{id}/reject")
    public String reject(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                         @PathVariable Long id,
                         @RequestParam(required = false) String rejectReason,
                         @RequestParam(required = false) String back,
                         RedirectAttributes redirect) {
        try {
            projectService.reject(id, currentUser.getId(), rejectReason);
            redirect.addFlashAttribute("successMessage", "Đã từ chối nhiệm vụ");
        } catch (BusinessException_24133033 e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return redirectBack(back, id);
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("projectForm", new ProjectForm_24133033());
        addFormData(model, null);
        return "admin/project-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                           @PathVariable Long id, Model model) {
        Project_24133033 project = projectService.findDetail(id, currentUser);
        model.addAttribute("projectForm", projectService.toForm(project));
        model.addAttribute("project", project);
        addFormData(model, project.getCategory());
        return "admin/project-form";
    }

    @PostMapping("/save")
    public String save(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                       @Valid @ModelAttribute("projectForm") ProjectForm_24133033 form,
                       BindingResult result,
                       @RequestParam(value = "evidence", required = false) MultipartFile evidence,
                       Model model,
                       RedirectAttributes redirect) {
        Project_24133033 existing = form.getId() == null ? null : projectService.findDetail(form.getId(), currentUser);
        if (form.getId() == null && form.getUserId() == null) {
            result.rejectValue("userId", "required", "Vui lòng chọn thành viên");
        }
        if (!result.hasErrors()) {
            try {
                Project_24133033 saved = projectService.save(form, evidence, currentUser);
                redirect.addFlashAttribute("successMessage",
                        (existing == null ? "Đã thêm" : "Đã cập nhật") + " nhiệm vụ " + saved.getCode());
                return "redirect:/admin/projects/" + saved.getId();
            } catch (BusinessException_24133033 e) {
                ControllerUtils_24133033.reject(result, e);
            }
        }
        model.addAttribute("project", existing);
        addFormData(model, existing == null ? null : existing.getCategory());
        return "admin/project-form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                         @PathVariable Long id, RedirectAttributes redirect) {
        projectService.delete(id, currentUser);
        redirect.addFlashAttribute("successMessage", "Đã xóa nhiệm vụ");
        return "redirect:/admin/projects";
    }

    /** Quay lại danh sách (giữ bộ lọc, trang) nếu thao tác từ danh sách, ngược lại về trang chi tiết. */
    private String redirectBack(String back, Long id) {
        if (back != null && back.startsWith("/admin/projects") && !back.contains("//")) {
            return "redirect:" + back;
        }
        return "redirect:/admin/projects/" + id;
    }

    private void addFormData(Model model, Category_24133033 current) {
        List<Category_24133033> categories = new ArrayList<>(categoryService.findApproved());
        if (current != null && categories.stream().noneMatch(c -> Objects.equals(c.getId(), current.getId()))) {
            categories.add(current);
        }
        model.addAttribute("categories", categories);
        model.addAttribute("members", userService.findMembers());
    }
}
