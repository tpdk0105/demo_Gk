package com.quanlyquy.service;

import com.quanlyquy.dto.CategoryForm_24133033;
import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.Category_24133033;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CategoryService_24133033 {

    /** Tìm theo tên hoặc mã, lọc theo trạng thái, 10 dòng mỗi trang (page bắt đầu từ 1). */
    Page<Category_24133033> search(String keyword, ApprovalStatus_24133033 status, int page);

    /** Danh mục đã duyệt, dùng khi khai báo nhiệm vụ. */
    List<Category_24133033> findApproved();

    Category_24133033 findById(Long id);

    /** Danh mục do thành viên đề xuất (kèm trạng thái duyệt). */
    List<Category_24133033> findByCreator(Long userId);

    /** Admin thêm danh mục: được duyệt ngay. */
    Category_24133033 create(CategoryForm_24133033 form, Long adminId);

    /** Thành viên đề xuất danh mục: chờ Admin duyệt. */
    Category_24133033 propose(CategoryForm_24133033 form, Long userId);

    Category_24133033 update(Long id, CategoryForm_24133033 form);

    /** Xóa danh mục; không cho xóa nếu đã có nhiệm vụ thuộc danh mục. */
    void delete(Long id);

    void approve(Long id);

    void reject(Long id, String reason);

    CategoryForm_24133033 toForm(Category_24133033 category);
}
