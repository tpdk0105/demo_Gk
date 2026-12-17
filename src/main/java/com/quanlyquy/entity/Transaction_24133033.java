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

/**
 * Giao dịch thu/chi của quỹ (bảng fund_transactions).
 * - THU gắn với một nhiệm vụ: thành viên {@code user} đã hoàn thành nhiệm vụ {@code task}.
 * - CHI: khoản chi của quỹ, {@code user} là người thực hiện chi.
 */
@Entity
@Table(name = "fund_transactions")
public class Transaction_24133033 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private TransactionType_24133033 type;

    @Column(nullable = false)
    private Long amount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User_24133033 user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private Task_24133033 task;

    /** Đường dẫn ảnh minh chứng (biên lai, hóa đơn) trên web. */
    @Column(name = "evidence_image")
    private String evidenceImage;

    public Transaction_24133033() {
    }

    public Transaction_24133033(TransactionType_24133033 type, Long amount, LocalDate transactionDate,
                                String description, User_24133033 user, Task_24133033 task) {
        this.type = type;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.description = description;
        this.user = user;
        this.task = task;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TransactionType_24133033 getType() { return type; }
    public void setType(TransactionType_24133033 type) { this.type = type; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public User_24133033 getUser() { return user; }
    public void setUser(User_24133033 user) { this.user = user; }

    public Task_24133033 getTask() { return task; }
    public void setTask(Task_24133033 task) { this.task = task; }

    public String getEvidenceImage() { return evidenceImage; }
    public void setEvidenceImage(String evidenceImage) { this.evidenceImage = evidenceImage; }
}
