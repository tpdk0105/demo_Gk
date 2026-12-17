package com.quanlyquy.dto;

import com.quanlyquy.entity.CategoryType_24133033;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Dữ liệu form thêm / sửa / đề xuất danh mục (Category). */
public class CategoryForm_24133033 {

    private Long id;

    @NotBlank(message = "Vui lòng nhập mã danh mục")
    @Pattern(regexp = "^[A-Za-z0-9_-]{2,20}$", message = "Mã 2-20 ký tự, chỉ gồm chữ không dấu, số, - và _")
    private String code;

    @NotBlank(message = "Vui lòng nhập tên danh mục")
    @Size(max = 100, message = "Tên danh mục tối đa 100 ký tự")
    private String name;

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
    private String description;

    @NotNull(message = "Vui lòng chọn loại")
    private CategoryType_24133033 type = CategoryType_24133033.THU;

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
}
