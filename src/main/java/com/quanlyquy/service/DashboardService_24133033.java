package com.quanlyquy.service;

import com.quanlyquy.dto.DashboardData_24133033;

import java.time.LocalDate;

public interface DashboardService_24133033 {

    /** Dữ liệu Dashboard của một người dùng, lọc theo khoảng ngày [from, to] (tính cả hai đầu). */
    DashboardData_24133033 getDashboard(Long userId, LocalDate from, LocalDate to);

    /** Số dư quỹ hiện tại (tổng thu - tổng chi đã duyệt), dùng ở trang chủ. */
    long getFundBalance();
}
