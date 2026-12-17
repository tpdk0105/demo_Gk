package com.quanlyquy.dto;

import com.quanlyquy.entity.Project_24133033;
import com.quanlyquy.entity.User_24133033;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/** Toàn bộ dữ liệu hiển thị trên trang Dashboard cho khoảng ngày [from, to]. */
public class DashboardData_24133033 {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private User_24133033 user;
    private LocalDate from;
    private LocalDate to;

    // ----- Quỹ trong khoảng lọc (chỉ tính nhiệm vụ đã duyệt) -----
    private long totalIncome;
    private long totalExpense;
    // ----- Quỹ từ trước đến nay -----
    private long fundBalance;
    private long memberCount;
    private long pendingCategoryCount;

    // ----- Số nhiệm vụ trong khoảng lọc theo trạng thái (toàn quỹ) -----
    private long projectCount;
    private long approvedCount;
    private long pendingCount;
    private long rejectedCount;

    // ----- Của người đang đăng nhập trong khoảng lọc -----
    private long myCount;
    private long myApprovedCount;
    private long myPendingCount;
    private long myRejectedCount;
    private long myPaidAmount;
    private long myPendingAmount;

    private List<MonthlyStat_24133033> monthlyStats;
    private List<CategoryStat_24133033> categoryStats;
    private List<MemberStat_24133033> memberStats;
    private List<Project_24133033> myProjects;
    private List<Project_24133033> recentProjects;

    public long getPeriodBalance() { return totalIncome - totalExpense; }

    public String getFromText() { return from.format(DATE); }
    public String getToText() { return to.format(DATE); }

    // ----- Dữ liệu cho biểu đồ (chuỗi mảng JavaScript) -----
    public String getChartLabelsJs() {
        return monthlyStats.stream().map(m -> "\"" + m.getLabel() + "\"").collect(Collectors.joining(",", "[", "]"));
    }

    public String getChartIncomeJs() {
        return monthlyStats.stream().map(m -> String.valueOf(m.getIncome())).collect(Collectors.joining(",", "[", "]"));
    }

    public String getChartExpenseJs() {
        return monthlyStats.stream().map(m -> String.valueOf(m.getExpense())).collect(Collectors.joining(",", "[", "]"));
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

    public long getFundBalance() { return fundBalance; }
    public void setFundBalance(long fundBalance) { this.fundBalance = fundBalance; }

    public long getMemberCount() { return memberCount; }
    public void setMemberCount(long memberCount) { this.memberCount = memberCount; }

    public long getPendingCategoryCount() { return pendingCategoryCount; }
    public void setPendingCategoryCount(long pendingCategoryCount) { this.pendingCategoryCount = pendingCategoryCount; }

    public long getProjectCount() { return projectCount; }
    public void setProjectCount(long projectCount) { this.projectCount = projectCount; }

    public long getApprovedCount() { return approvedCount; }
    public void setApprovedCount(long approvedCount) { this.approvedCount = approvedCount; }

    public long getPendingCount() { return pendingCount; }
    public void setPendingCount(long pendingCount) { this.pendingCount = pendingCount; }

    public long getRejectedCount() { return rejectedCount; }
    public void setRejectedCount(long rejectedCount) { this.rejectedCount = rejectedCount; }

    public long getMyCount() { return myCount; }
    public void setMyCount(long myCount) { this.myCount = myCount; }

    public long getMyApprovedCount() { return myApprovedCount; }
    public void setMyApprovedCount(long myApprovedCount) { this.myApprovedCount = myApprovedCount; }

    public long getMyPendingCount() { return myPendingCount; }
    public void setMyPendingCount(long myPendingCount) { this.myPendingCount = myPendingCount; }

    public long getMyRejectedCount() { return myRejectedCount; }
    public void setMyRejectedCount(long myRejectedCount) { this.myRejectedCount = myRejectedCount; }

    public long getMyPaidAmount() { return myPaidAmount; }
    public void setMyPaidAmount(long myPaidAmount) { this.myPaidAmount = myPaidAmount; }

    public long getMyPendingAmount() { return myPendingAmount; }
    public void setMyPendingAmount(long myPendingAmount) { this.myPendingAmount = myPendingAmount; }

    public List<MonthlyStat_24133033> getMonthlyStats() { return monthlyStats; }
    public void setMonthlyStats(List<MonthlyStat_24133033> monthlyStats) { this.monthlyStats = monthlyStats; }

    public List<CategoryStat_24133033> getCategoryStats() { return categoryStats; }
    public void setCategoryStats(List<CategoryStat_24133033> categoryStats) { this.categoryStats = categoryStats; }

    public List<MemberStat_24133033> getMemberStats() { return memberStats; }
    public void setMemberStats(List<MemberStat_24133033> memberStats) { this.memberStats = memberStats; }

    public List<Project_24133033> getMyProjects() { return myProjects; }
    public void setMyProjects(List<Project_24133033> myProjects) { this.myProjects = myProjects; }

    public List<Project_24133033> getRecentProjects() { return recentProjects; }
    public void setRecentProjects(List<Project_24133033> recentProjects) { this.recentProjects = recentProjects; }
}
