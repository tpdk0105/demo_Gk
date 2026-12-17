package com.quanlyquy.controller;

import com.quanlyquy.dto.DashboardData_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Câu 3: Dashboard với thống kê và lọc theo ngày bắt đầu, ngày kết thúc. */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class DashboardControllerTest_24133033 {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository_24133033 userRepository;

    private DashboardData_24133033 dashboard(String url, String username, String from, String to) throws Exception {
        MvcResult result = mockMvc.perform(get(url).param("from", from).param("to", to)
                        .session(TestSupport_24133033.loginAs(userRepository, username)))
                .andExpect(status().isOk())
                .andReturn();
        return (DashboardData_24133033) result.getModelAndView().getModel().get("data");
    }

    @Test
    void userXemDashboardMacDinh() throws Exception {
        mockMvc.perform(get("/user/dashboard").session(TestSupport_24133033.loginAs(userRepository, "user01")))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/WEB-INF/views/user/dashboard.jsp"))
                .andExpect(model().attributeExists("data", "presets", "dashboardUrl"));
    }

    @Test
    void locThang1Nam2026() throws Exception {
        DashboardData_24133033 data = dashboard("/user/dashboard", "user01", "2026-01-01", "2026-01-31");
        // Dữ liệu mẫu tháng 1: 6 thành viên khai báo 50.000 đ (5 duyệt, 1 từ chối) và 1 khoản chi 150.000 đ
        assertThat(data.getTotalIncome()).isEqualTo(250_000L);
        assertThat(data.getTotalExpense()).isEqualTo(150_000L);
        assertThat(data.getPeriodBalance()).isEqualTo(100_000L);
        assertThat(data.getProjectCount()).isEqualTo(7);
        assertThat(data.getApprovedCount()).isEqualTo(6);
        assertThat(data.getRejectedCount()).isEqualTo(1);
        assertThat(data.getPendingCount()).isZero();
        assertThat(data.getMonthlyStats()).hasSize(1);
        // Thống kê của user01
        assertThat(data.getMyCount()).isEqualTo(1);
        assertThat(data.getMyApprovedCount()).isEqualTo(1);
        assertThat(data.getMyPaidAmount()).isEqualTo(50_000L);
        assertThat(data.getMyProjects()).allMatch(p -> p.getUser().getUsername().equals("user01")
                && !p.getTaskDate().isBefore(LocalDate.of(2026, 1, 1))
                && !p.getTaskDate().isAfter(LocalDate.of(2026, 1, 31)));
        assertThat(data.getChartIncomeJs()).isEqualTo("[250000]");
    }

    @Test
    void ngayBatDauSauNgayKetThucThiDoiCho() throws Exception {
        MvcResult result = mockMvc.perform(get("/user/dashboard").param("from", "2026-03-31").param("to", "2026-03-01")
                        .session(TestSupport_24133033.loginAs(userRepository, "user01")))
                .andExpect(model().attributeExists("filterError"))
                .andReturn();
        DashboardData_24133033 data = (DashboardData_24133033) result.getModelAndView().getModel().get("data");
        assertThat(data.getFrom()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(data.getTo()).isEqualTo(LocalDate.of(2026, 3, 31));
    }

    @Test
    void adminXemDashboardAdmin() throws Exception {
        DashboardData_24133033 data = dashboard("/admin/dashboard", "admin", "2026-01-01", "2026-12-31");
        assertThat(data.getUser().isAdmin()).isTrue();
        assertThat(data.getRecentProjects()).hasSizeLessThanOrEqualTo(10).isNotEmpty();
        assertThat(data.getMemberStats()).noneMatch(m -> m.getUser().isAdmin());
        assertThat(data.getPendingCategoryCount()).isEqualTo(1);
    }
}
