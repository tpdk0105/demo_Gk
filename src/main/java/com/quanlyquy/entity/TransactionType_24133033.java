package com.quanlyquy.entity;

/** Loại giao dịch quỹ: THU (tiền vào quỹ) hoặc CHI (tiền ra khỏi quỹ). */
public enum TransactionType_24133033 {
    THU("Thu"),
    CHI("Chi");

    private final String label;

    TransactionType_24133033(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
