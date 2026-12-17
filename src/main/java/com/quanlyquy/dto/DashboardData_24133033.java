package com.quanlyquy.dto;

import com.quanlyquy.entity.Transaction_24133033;
import com.quanlyquy.entity.User_24133033;

import java.time.LocalDate;
import java.util.List;

/** Toàn bộ dữ liệu hiển thị trên trang Dashboard cho khoảng ngày [from, to]. */
public class DashboardData_24133033 {

    private User_24133033 user;
    private LocalDate from;
    private LocalDate to;

    // ----- Thống kê quỹ trong khoảng lọc -----
    private long totalIncome;
    private long totalExpense;
    private long transactionCount;
    // ----- Thống kê quỹ từ trước đến nay -----
    private long fundBalance;
    private long memberCount;

    // ----- Thống kê cá nhân trong khoảng lọc -----
    private long myPaidAmount;
    private long myTaskDone;
    private long myTaskTotal;
    private long myOverdueCount;
    private long myOverdueAmount;

    private List<TaskStatus_24133033> tasks;
    private List<MonthlyStat_24133033> monthlyStats;
    private List<MemberStat_24133033> memberStats;
    private List<Transaction_24133033> transactions;

    /** Chênh lệch thu - chi trong khoảng lọc. */
    public long getPeriodBalance() {
        return totalIncome - totalExpense;
    }

    /** Phần trăm nhiệm vụ cá nhân đã hoàn thành trong khoảng lọc. */
    public int getMyDonePercent() {
        return myTaskTotal == 0 ? 0 : (int) Math.round(myTaskDone * 100.0 / myTaskTotal);
    }

    // ----- Dữ liệu cho biểu đồ thu - chi theo tháng -----
    public List<String> getChartLabels() {
        return monthlyStats.stream().map(MonthlyStat_24133033::getLabel).toList();
    }

    public List<Long> getChartIncome() {
        return monthlyStats.stream().map(MonthlyStat_24133033::getIncome).toList();
    }

    public List<Long> getChartExpense() {
        return monthlyStats.stream().map(MonthlyStat_24133033::getExpense).toList();
    }

    public User_24133033 getUser() { return user; }
    public void setUser(User_24133033 user) { this.user = user; }

    public LocalDate getFrom() { return from; }
    public void setFrom(LocalDate from) { this.from = from; }

    public LocalDate getTo() { return to; }
    public void setTo(LocalDate to) { this.to = to; }

    public long getTotalIncome() { return totalIncome; }
    public void setTotalIncome(long totalIncome) { this.totalIncome = totalIncome; }

    public long getTotalExpense() { return totalExpense; }
    public void setTotalExpense(long totalExpense) { this.totalExpense = totalExpense; }

    public long getTransactionCount() { return transactionCount; }
    public void setTransactionCount(long transactionCount) { this.transactionCount = transactionCount; }

    public long getFundBalance() { return fundBalance; }
    public void setFundBalance(long fundBalance) { this.fundBalance = fundBalance; }

    public long getMemberCount() { return memberCount; }
    public void setMemberCount(long memberCount) { this.memberCount = memberCount; }

    public long getMyPaidAmount() { return myPaidAmount; }
    public void setMyPaidAmount(long myPaidAmount) { this.myPaidAmount = myPaidAmount; }

    public long getMyTaskDone() { return myTaskDone; }
    public void setMyTaskDone(long myTaskDone) { this.myTaskDone = myTaskDone; }

    public long getMyTaskTotal() { return myTaskTotal; }
    public void setMyTaskTotal(long myTaskTotal) { this.myTaskTotal = myTaskTotal; }

    public long getMyOverdueCount() { return myOverdueCount; }
    public void setMyOverdueCount(long myOverdueCount) { this.myOverdueCount = myOverdueCount; }

    public long getMyOverdueAmount() { return myOverdueAmount; }
    public void setMyOverdueAmount(long myOverdueAmount) { this.myOverdueAmount = myOverdueAmount; }

    public List<TaskStatus_24133033> getTasks() { return tasks; }
    public void setTasks(List<TaskStatus_24133033> tasks) { this.tasks = tasks; }

    public List<MonthlyStat_24133033> getMonthlyStats() { return monthlyStats; }
    public void setMonthlyStats(List<MonthlyStat_24133033> monthlyStats) { this.monthlyStats = monthlyStats; }

    public List<MemberStat_24133033> getMemberStats() { return memberStats; }
    public void setMemberStats(List<MemberStat_24133033> memberStats) { this.memberStats = memberStats; }

    public List<Transaction_24133033> getTransactions() { return transactions; }
    public void setTransactions(List<Transaction_24133033> transactions) { this.transactions = transactions; }
}
