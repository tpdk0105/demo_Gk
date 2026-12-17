package com.quanlyquy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Danh mục nhiệm vụ (bảng categories), ví dụ: "Đóng quỹ định kỳ" (THU), "Chi sự kiện" (CHI).
 * Admin tạo thì được duyệt ngay; thành viên đề xuất thì chờ Admin duyệt hoặc từ chối (có lý do).
 */
@Entity
@Table(name = "categories")
public class Category_24133033 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private CategoryType_24133033 type = CategoryType_24133033.THU;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ApprovalStatus_24133033 status = ApprovalStatus_24133033.APPROVED;

    @Column(name = "reject_reason", length = 500)
    private String rejectReason;

    /** Người tạo hoặc đề xuất danh mục. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User_24133033 createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Category_24133033() {
    }

    public Category_24133033(String code, String name, String description, CategoryType_24133033 type) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.type = type;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public CategoryType_24133033 getType() { return type; }
    public void setType(CategoryType_24133033 type) { this.type = type; }

    public ApprovalStatus_24133033 getStatus() { return status; }
    public void setStatus(ApprovalStatus_24133033 status) { this.status = status; }

    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }

    public User_24133033 getCreatedBy() { return createdBy; }
    public void setCreatedBy(User_24133033 createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
