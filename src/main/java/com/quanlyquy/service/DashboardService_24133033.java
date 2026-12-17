package com.quanlyquy.service;

import com.quanlyquy.dto.DashboardData_24133033;

import java.time.LocalDate;

public interface DashboardService_24133033 {

    /**
     * Lấy dữ liệu Dashboard của một người dùng, lọc theo khoảng ngày [from, to] (tính cả hai đầu).
     *
     * @throws IllegalArgumentException nếu không tìm thấy người dùng
     */
    DashboardData_24133033 getDashboard(Long userId, LocalDate from, LocalDate to);
}
