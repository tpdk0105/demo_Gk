package com.quanlyquy.repository;

import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.Category_24133033;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository_24133033 extends JpaRepository<Category_24133033, Long> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    /** Danh mục đã duyệt, dùng cho ô chọn khi khai báo nhiệm vụ. */
    List<Category_24133033> findByStatusOrderByNameAsc(ApprovalStatus_24133033 status);

    long countByStatus(ApprovalStatus_24133033 status);

    /** Danh mục do một thành viên đề xuất, mới nhất trước. */
    List<Category_24133033> findByCreatedByIdOrderByCreatedAtDesc(Long userId);

    /**
     * Tìm theo tên hoặc mã (không phân biệt hoa thường) và lọc theo trạng thái, có phân trang.
     *
     * @param keyword chuỗi dạng "%từ khóa%" viết thường, hoặc null để bỏ qua
     * @param status  trạng thái, hoặc null để lấy tất cả
     */
    @EntityGraph(attributePaths = "createdBy")
    @Query(value = "SELECT c FROM Category_24133033 c "
            + "WHERE (:keyword IS NULL OR LOWER(c.name) LIKE :keyword OR LOWER(c.code) LIKE :keyword) "
            + "AND (:status IS NULL OR c.status = :status)",
            countQuery = "SELECT COUNT(c) FROM Category_24133033 c "
                    + "WHERE (:keyword IS NULL OR LOWER(c.name) LIKE :keyword OR LOWER(c.code) LIKE :keyword) "
                    + "AND (:status IS NULL OR c.status = :status)")
    Page<Category_24133033> search(@Param("keyword") String keyword,
                                  @Param("status") ApprovalStatus_24133033 status,
                                  Pageable pageable);
}
