package com.quanlyquy.service.impl;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.dto.ProjectForm_24133033;
import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.Category_24133033;
import com.quanlyquy.entity.Project_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.exception.NotFoundException_24133033;
import com.quanlyquy.repository.CategoryRepository_24133033;
import com.quanlyquy.repository.ProjectRepository_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import com.quanlyquy.service.FileStorageService_24133033;
import com.quanlyquy.service.ProjectService_24133033;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl_24133033 implements ProjectService_24133033 {

    /** Thư mục con chứa ảnh minh chứng trong thư mục upload. */
    public static final String EVIDENCE_FOLDER = "evidence";

    private final ProjectRepository_24133033 projectRepository;
    private final CategoryRepository_24133033 categoryRepository;
    private final UserRepository_24133033 userRepository;
    private final FileStorageService_24133033 fileStorageService;

    public ProjectServiceImpl_24133033(ProjectRepository_24133033 projectRepository,
                                       CategoryRepository_24133033 categoryRepository,
                                       UserRepository_24133033 userRepository,
                                       FileStorageService_24133033 fileStorageService) {
        this.projectRepository = projectRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public Page<Project_24133033> search(Long userId, String keyword, ApprovalStatus_24133033 status, int page) {
        PageRequest pageable = PageRequest.of(Math.max(page, 1) - 1, AppConstants_24133033.PAGE_SIZE,
                Sort.by(Sort.Direction.DESC, "taskDate").and(Sort.by(Sort.Direction.DESC, "id")));
        return projectRepository.search(userId, SearchUtils_24133033.toLikePattern(keyword), status, pageable);
    }

    @Override
    public Project_24133033 findDetail(Long id, User_24133033 viewer) {
        Project_24133033 project = projectRepository.findDetailById(id)
                .orElseThrow(() -> new NotFoundException_24133033("Không tìm thấy nhiệm vụ"));
        if (!viewer.isAdmin() && !Objects.equals(project.getUser().getId(), viewer.getId())) {
            throw new NotFoundException_24133033("Không tìm thấy nhiệm vụ hoặc bạn không có quyền xem");
        }
        return project;
    }

    @Override
    @Transactional
    public Project_24133033 save(ProjectForm_24133033 form, MultipartFile evidence, User_24133033 actor) {
        boolean isNew = form.getId() == null;
        boolean hasNewImage = evidence != null && !evidence.isEmpty();
        Project_24133033 project;
        if (isNew) {
            project = new Project_24133033();
            project.setCode("TMP" + UUID.randomUUID().toString().substring(0, 12));
            if (!hasNewImage) {
                throw new BusinessException_24133033("evidence", "Vui lòng chọn ảnh minh chứng");
            }
        } else {
            project = projectRepository.findDetailById(form.getId())
                    .orElseThrow(() -> new NotFoundException_24133033("Không tìm thấy nhiệm vụ"));
            if (!actor.isAdmin()) {
                if (!Objects.equals(project.getUser().getId(), actor.getId())) {
                    throw new NotFoundException_24133033("Không tìm thấy nhiệm vụ hoặc bạn không có quyền sửa");
                }
                if (!project.isEditable()) {
                    throw new BusinessException_24133033("Nhiệm vụ đã được duyệt, không thể sửa");
                }
            }
        }

        // Danh mục phải tồn tại và đã được duyệt (riêng khi sửa thì được giữ danh mục cũ)
        Category_24133033 category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new BusinessException_24133033("categoryId", "Danh mục không tồn tại"));
        boolean sameCategory = !isNew && Objects.equals(project.getCategory().getId(), category.getId());
        if (category.getStatus() != ApprovalStatus_24133033.APPROVED && !sameCategory) {
            throw new BusinessException_24133033("categoryId", "Danh mục chưa được duyệt");
        }

        // Người khai báo: thành viên tự khai báo, Admin thì chọn thành viên
        if (isNew) {
            if (actor.isAdmin()) {
                if (form.getUserId() == null) {
                    throw new BusinessException_24133033("userId", "Vui lòng chọn thành viên");
                }
                project.setUser(userRepository.findById(form.getUserId())
                        .orElseThrow(() -> new BusinessException_24133033("userId", "Thành viên không tồn tại")));
            } else {
                project.setUser(userRepository.getReferenceById(actor.getId()));
            }
        } else if (actor.isAdmin() && form.getUserId() != null) {
            project.setUser(userRepository.findById(form.getUserId())
                    .orElseThrow(() -> new BusinessException_24133033("userId", "Thành viên không tồn tại")));
        }

        project.setName(form.getName().trim());
        project.setDescription(form.getDescription() == null || form.getDescription().isBlank()
                ? null : form.getDescription().trim());
        project.setAmount(form.getAmount());
        project.setTaskDate(form.getTaskDate());
        project.setCategory(category);

        // Thành viên sửa nhiệm vụ (chờ duyệt / bị từ chối) thì gửi lại để Admin duyệt
        if (!isNew && !actor.isAdmin()) {
            project.setStatus(ApprovalStatus_24133033.PENDING);
            project.setRejectReason(null);
            project.setReviewedBy(null);
            project.setReviewedAt(null);
        }

        if (hasNewImage) {
            String oldImage = project.getEvidenceImage();
            project.setEvidenceImage(fileStorageService.storeImage(evidence, EVIDENCE_FOLDER));
            fileStorageService.delete(oldImage);
        }

        project = projectRepository.save(project);
        if (isNew) {
            project.setCode(String.format("NV%05d", project.getId()));
        }
        return project;
    }

    @Override
    @Transactional
    public void delete(Long id, User_24133033 actor) {
        Project_24133033 project = findDetail(id, actor);
        if (!actor.isAdmin() && !project.isEditable()) {
            throw new BusinessException_24133033("Nhiệm vụ đã được duyệt, không thể xóa");
        }
        projectRepository.delete(project);
        fileStorageService.delete(project.getEvidenceImage());
    }

    @Override
    @Transactional
    public void approve(Long id, Long adminId) {
        Project_24133033 project = projectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException_24133033("Không tìm thấy nhiệm vụ"));
        project.setStatus(ApprovalStatus_24133033.APPROVED);
        project.setRejectReason(null);
        project.setReviewedBy(userRepository.getReferenceById(adminId));
        project.setReviewedAt(LocalDateTime.now());
    }

    @Override
    @Transactional
    public void reject(Long id, Long adminId, String reason) {
        Project_24133033 project = projectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException_24133033("Không tìm thấy nhiệm vụ"));
        project.setRejectReason(SearchUtils_24133033.requireReason(reason));
        project.setStatus(ApprovalStatus_24133033.REJECTED);
        project.setReviewedBy(userRepository.getReferenceById(adminId));
        project.setReviewedAt(LocalDateTime.now());
    }

    @Override
    public ProjectForm_24133033 toForm(Project_24133033 project) {
        ProjectForm_24133033 form = new ProjectForm_24133033();
        form.setId(project.getId());
        form.setName(project.getName());
        form.setDescription(project.getDescription());
        form.setAmount(project.getAmount());
        form.setTaskDate(project.getTaskDate());
        form.setCategoryId(project.getCategory().getId());
        form.setUserId(project.getUser().getId());
        return form;
    }
}
