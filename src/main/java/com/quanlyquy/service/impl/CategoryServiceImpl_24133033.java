package com.quanlyquy.service.impl;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.dto.CategoryForm_24133033;
import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.Category_24133033;
import com.quanlyquy.exception.BusinessException_24133033;
import com.quanlyquy.exception.NotFoundException_24133033;
import com.quanlyquy.repository.CategoryRepository_24133033;
import com.quanlyquy.repository.ProjectRepository_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import com.quanlyquy.service.CategoryService_24133033;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryServiceImpl_24133033 implements CategoryService_24133033 {

    private final CategoryRepository_24133033 categoryRepository;
    private final ProjectRepository_24133033 projectRepository;
    private final UserRepository_24133033 userRepository;

    public CategoryServiceImpl_24133033(CategoryRepository_24133033 categoryRepository,
                                        ProjectRepository_24133033 projectRepository,
                                        UserRepository_24133033 userRepository) {
        this.categoryRepository = categoryRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Page<Category_24133033> search(String keyword, ApprovalStatus_24133033 status, int page) {
        PageRequest pageable = PageRequest.of(Math.max(page, 1) - 1, AppConstants_24133033.PAGE_SIZE,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));
        return categoryRepository.search(SearchUtils_24133033.toLikePattern(keyword), status, pageable);
    }

    @Override
    public List<Category_24133033> findApproved() {
        return categoryRepository.findByStatusOrderByNameAsc(ApprovalStatus_24133033.APPROVED);
    }

    @Override
    public Category_24133033 findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException_24133033("Không tìm thấy danh mục"));
    }

    @Override
    public List<Category_24133033> findByCreator(Long userId) {
        return categoryRepository.findByCreatedByIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional
    public Category_24133033 create(CategoryForm_24133033 form, Long adminId) {
        Category_24133033 category = newCategory(form, adminId);
        category.setStatus(ApprovalStatus_24133033.APPROVED);
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public Category_24133033 propose(CategoryForm_24133033 form, Long userId) {
        Category_24133033 category = newCategory(form, userId);
        category.setStatus(ApprovalStatus_24133033.PENDING);
        return categoryRepository.save(category);
    }

    private Category_24133033 newCategory(CategoryForm_24133033 form, Long creatorId) {
        String code = form.getCode().trim().toUpperCase();
        if (categoryRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException_24133033("code", "Mã danh mục đã tồn tại");
        }
        Category_24133033 category = new Category_24133033(code, form.getName().trim(),
                trimToNull(form.getDescription()), form.getType());
        category.setCreatedBy(userRepository.getReferenceById(creatorId));
        return category;
    }

    @Override
    @Transactional
    public Category_24133033 update(Long id, CategoryForm_24133033 form) {
        Category_24133033 category = findById(id);
        String code = form.getCode().trim().toUpperCase();
        if (categoryRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new BusinessException_24133033("code", "Mã danh mục đã tồn tại");
        }
        category.setCode(code);
        category.setName(form.getName().trim());
        category.setDescription(trimToNull(form.getDescription()));
        category.setType(form.getType());
        return category;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category_24133033 category = findById(id);
        if (projectRepository.existsByCategoryId(id)) {
            throw new BusinessException_24133033("Không thể xóa danh mục \"" + category.getName()
                    + "\" vì đã có nhiệm vụ thuộc danh mục này");
        }
        categoryRepository.delete(category);
    }

    @Override
    @Transactional
    public void approve(Long id) {
        Category_24133033 category = findById(id);
        category.setStatus(ApprovalStatus_24133033.APPROVED);
        category.setRejectReason(null);
    }

    @Override
    @Transactional
    public void reject(Long id, String reason) {
        Category_24133033 category = findById(id);
        category.setStatus(ApprovalStatus_24133033.REJECTED);
        category.setRejectReason(SearchUtils_24133033.requireReason(reason));
    }

    @Override
    public CategoryForm_24133033 toForm(Category_24133033 category) {
        CategoryForm_24133033 form = new CategoryForm_24133033();
        form.setId(category.getId());
        form.setCode(category.getCode());
        form.setName(category.getName());
        form.setDescription(category.getDescription());
        form.setType(category.getType());
        return form;
    }

    private static String trimToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
