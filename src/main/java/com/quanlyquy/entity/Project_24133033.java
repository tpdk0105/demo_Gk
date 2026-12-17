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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Nhiệm vụ do thành viên khai báo (bảng projects), ví dụ: "Đóng phí tháng 1 năm 2026",
 * kèm ảnh minh chứng là biên lai chuyển tiền. Admin duyệt hoặc từ chối (có lý do).
 * Chỉ nhiệm vụ đã duyệt mới được tính vào thu/chi của quỹ.
 */
@Entity
@Table(name = "projects")
public class Project_24133033 {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã nhiệm vụ, sinh tự động dạng NV00001. */
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    /** Số tiền (VNĐ). */
    @Column(nullable = false)
    private Long amount;

    /** Ngày thực hiện nhiệm vụ (ngày chuyển tiền / ngày chi). */
    @Column(name = "task_date", nullable = false)
    private LocalDate taskDate;

    /** Đường dẫn web của ảnh minh chứng, ví dụ /uploads/evidence/abc.png. */
    @Column(name = "evidence_image")
    private String evidenceImage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ApprovalStatus_24133033 status = ApprovalStatus_24133033.PENDING;

    @Column(name = "reject_reason", length = 500)
    private String rejectReason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category_24133033 category;

    /** Thành viên khai báo nhiệm vụ. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User_24133033 user;

    /** Admin đã duyệt / từ chối. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User_24133033 reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ----- Định dạng ngày để hiển thị trên JSP (JSTL fmt không hỗ trợ java.time) -----
    public String getTaskDateText() {
        return taskDate == null ? "" : taskDate.format(DATE);
    }

    public String getCreatedAtText() {
        return createdAt == null ? "" : createdAt.format(DATE_TIME);
    }

    public String getReviewedAtText() {
        return reviewedAt == null ? "" : reviewedAt.format(DATE_TIME);
    }

    /** Thành viên chỉ được sửa / xóa khi nhiệm vụ chưa được duyệt. */
    public boolean isEditable() {
        return status != ApprovalStatus_24133033.APPROVED;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public LocalDate getTaskDate() { return taskDate; }
    public void setTaskDate(LocalDate taskDate) { this.taskDate = taskDate; }

    public String getEvidenceImage() { return evidenceImage; }
    public void setEvidenceImage(String evidenceImage) { this.evidenceImage = evidenceImage; }

    public ApprovalStatus_24133033 getStatus() { return status; }
    public void setStatus(ApprovalStatus_24133033 status) { this.status = status; }

    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }

    public Category_24133033 getCategory() { return category; }
    public void setCategory(Category_24133033 category) { this.category = category; }

    public User_24133033 getUser() { return user; }
    public void setUser(User_24133033 user) { this.user = user; }

    public User_24133033 getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User_24133033 reviewedBy) { this.reviewedBy = reviewedBy; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
