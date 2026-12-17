package com.quanlyquy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Nhiệm vụ mà mỗi thành viên phải hoàn thành (bảng tasks),
 * ví dụ: "Đóng quỹ tháng 1/2026", mỗi người 50.000 đ, hạn 31/01/2026.
 */
@Entity
@Table(name = "tasks")
public class Task_24133033 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String description;

    /** Số tiền mỗi thành viên phải đóng (VNĐ). */
    @Column(nullable = false)
    private Long amount;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    public Task_24133033() {
    }

    public Task_24133033(String title, String description, Long amount, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.amount = amount;
        this.dueDate = dueDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
