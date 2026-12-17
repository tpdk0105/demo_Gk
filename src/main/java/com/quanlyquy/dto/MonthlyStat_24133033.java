package com.quanlyquy.dto;

import java.time.YearMonth;

/** Tổng thu, tổng chi của quỹ trong một tháng. */
public class MonthlyStat_24133033 {

    private final YearMonth month;
    private long income;
    private long expense;

    public MonthlyStat_24133033(YearMonth month) {
        this.month = month;
    }

    public void addIncome(long amount) { this.income += amount; }
    public void addExpense(long amount) { this.expense += amount; }

    /** Nhãn hiển thị, ví dụ "01/2026". */
    public String getLabel() {
        return String.format("%02d/%d", month.getMonthValue(), month.getYear());
    }

    public long getBalance() { return income - expense; }

    public YearMonth getMonth() { return month; }
    public long getIncome() { return income; }
    public long getExpense() { return expense; }
}
