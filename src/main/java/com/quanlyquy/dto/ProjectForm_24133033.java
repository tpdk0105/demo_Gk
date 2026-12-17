package com.quanlyquy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Dữ liệu form khai báo / sửa nhiệm vụ (Project). */
public class ProjectForm_24133033 {

    private Long id;

    @NotBlank(message = "Vui lòng nhập tên nhiệm vụ")
    @Size(max = 200, message = "Tên nhiệm vụ tối đa 200 ký tự")
    private String name;

    @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự")
    private String description;

    @NotNull(message = "Vui lòng nhập số tiền")
    @Min(value = 1000, message = "Số tiền tối thiểu 1.000 đ")
    @Max(value = 1_000_000_000, message = "Số tiền tối đa 1.000.000.000 đ")
    private Long amount;

    @NotNull(message = "Vui lòng chọn ngày thực hiện")
    @PastOrPresent(message = "Ngày thực hiện không được ở tương lai")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate taskDate;

    @NotNull(message = "Vui lòng chọn danh mục")
    private Long categoryId;

    /** Chỉ Admin dùng: thành viên khai báo nhiệm vụ. */
    private Long userId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public LocalDate getTaskDate() { return taskDate; }
    public void setTaskDate(LocalDate taskDate) { this.taskDate = taskDate; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
