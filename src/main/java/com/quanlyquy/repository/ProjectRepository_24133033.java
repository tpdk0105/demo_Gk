package com.quanlyquy.repository;

import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.CategoryType_24133033;
import com.quanlyquy.entity.Project_24133033;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository_24133033 extends JpaRepository<Project_24133033, Long> {

    String SEARCH_WHERE = "WHERE (:userId IS NULL OR p.user.id = :userId) "
            + "AND (:keyword IS NULL OR LOWER(p.name) LIKE :keyword OR LOWER(p.code) LIKE :keyword) "
            + "AND (:status IS NULL OR p.status = :status)";

    /**
     * Tìm nhiệm vụ theo tên hoặc mã, lọc theo trạng thái và người khai báo, có phân trang.
     *
     * @param userId  chỉ lấy nhiệm vụ của thành viên này, hoặc null để lấy tất cả
     * @param keyword chuỗi dạng "%từ khóa%" viết thường, hoặc null để bỏ qua
     * @param status  trạng thái, hoặc null để lấy tất cả
     */
    @EntityGraph(attributePaths = {"user", "category"})
    @Query(value = "SELECT p FROM Project_24133033 p " + SEARCH_WHERE,
            countQuery = "SELECT COUNT(p) FROM Project_24133033 p " + SEARCH_WHERE)
    Page<Project_24133033> search(@Param("userId") Long userId,
                                 @Param("keyword") String keyword,
                                 @Param("status") ApprovalStatus_24133033 status,
                                 Pageable pageable);

    /** Lấy chi tiết một nhiệm vụ kèm người khai báo, danh mục và người duyệt. */
    @EntityGraph(attributePaths = {"user", "category", "reviewedBy"})
    @Query("SELECT p FROM Project_24133033 p WHERE p.id = :id")
    Optional<Project_24133033> findDetailById(@Param("id") Long id);

    /** Toàn bộ nhiệm vụ có ngày thực hiện trong khoảng [from, to], dùng cho Dashboard. */
    @EntityGraph(attributePaths = {"user", "category"})
    @Query("SELECT p FROM Project_24133033 p WHERE p.taskDate BETWEEN :from AND :to "
            + "ORDER BY p.taskDate DESC, p.id DESC")
    List<Project_24133033> findByTaskDateBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Tổng tiền các nhiệm vụ đã duyệt theo loại danh mục (THU/CHI) từ trước đến nay. */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Project_24133033 p "
            + "WHERE p.status = com.quanlyquy.entity.ApprovalStatus_24133033.APPROVED AND p.category.type = :type")
    long sumApprovedAmountByType(@Param("type") CategoryType_24133033 type);

    long countByStatus(ApprovalStatus_24133033 status);

    boolean existsByCategoryId(Long categoryId);
}
