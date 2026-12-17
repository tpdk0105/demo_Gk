package com.quanlyquy.entity;

/** Trạng thái duyệt của nhiệm vụ (Project) và danh mục (Category). */
public enum ApprovalStatus_24133033 {
    PENDING("Chờ duyệt", "warning"),
    APPROVED("Đã duyệt", "success"),
    REJECTED("Từ chối", "danger");

    private final String label;
    /** Màu badge Bootstrap tương ứng. */
    private final String color;

    ApprovalStatus_24133033(String label, String color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() { return label; }
    public String getColor() { return color; }
}
