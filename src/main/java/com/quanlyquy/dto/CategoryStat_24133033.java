package com.quanlyquy.dto;

import com.quanlyquy.entity.Category_24133033;

/** Số nhiệm vụ đã duyệt và tổng tiền của một danh mục trong khoảng lọc. */
public class CategoryStat_24133033 {

    private final Category_24133033 category;
    private long count;
    private long amount;

    public CategoryStat_24133033(Category_24133033 category) {
        this.category = category;
    }

    public void add(long value) {
        count++;
        amount += value;
    }

    public Category_24133033 getCategory() { return category; }
    public long getCount() { return count; }
    public long getAmount() { return amount; }
}
