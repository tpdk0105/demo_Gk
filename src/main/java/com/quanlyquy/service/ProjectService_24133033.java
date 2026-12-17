package com.quanlyquy.service;

import com.quanlyquy.dto.ProjectForm_24133033;
import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.Project_24133033;
import com.quanlyquy.entity.User_24133033;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

public interface ProjectService_24133033 {

    /**
     * Tìm nhiệm vụ theo tên hoặc mã, lọc theo trạng thái, 10 dòng mỗi trang (page bắt đầu từ 1).
     *
     * @param userId chỉ lấy nhiệm vụ của thành viên này, hoặc null để lấy tất cả (Admin)
     */
    Page<Project_24133033> search(Long userId, String keyword, ApprovalStatus_24133033 status, int page);

    /** Chi tiết nhiệm vụ; người không phải Admin chỉ xem được nhiệm vụ của mình. */
    Project_24133033 findDetail(Long id, User_24133033 viewer);

    /**
     * Tạo mới hoặc cập nhật nhiệm vụ kèm ảnh minh chứng.
     * Thành viên chỉ sửa được nhiệm vụ của mình khi chưa duyệt; sau khi sửa, nhiệm vụ quay về "Chờ duyệt".
     * Admin tạo / sửa thì giữ nguyên trạng thái (tạo mới: chờ duyệt).
     */
    Project_24133033 save(ProjectForm_24133033 form, MultipartFile evidence, User_24133033 actor);

    /** Xóa nhiệm vụ: thành viên chỉ xóa được nhiệm vụ chưa duyệt của mình, Admin xóa được mọi nhiệm vụ. */
    void delete(Long id, User_24133033 actor);

    void approve(Long id, Long adminId);

    void reject(Long id, Long adminId, String reason);

    ProjectForm_24133033 toForm(Project_24133033 project);
}
