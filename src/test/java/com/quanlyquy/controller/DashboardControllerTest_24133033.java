package com.quanlyquy.controller;

import com.quanlyquy.dto.DashboardData_24133033;
import com.quanlyquy.dto.TaskStatus_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import com.quanlyquy.service.DashboardService_24133033;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class DashboardControllerTest_24133033 {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository_24133033 userRepository;

    @Autowired
    private DashboardService_24133033 dashboardService;

    private MockHttpSession loginAs(String username) {
        User_24133033 user = userRepository.findByUsername(username).orElseThrow();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(DashboardController_24133033.SESSION_USER, user);
        return session;
    }

    @Test
    void chuaDangNhapThiChuyenVeTrangDangNhap() throws Exception {
        mockMvc.perform(get("/user/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void daDangNhapThiXemDuocDashboard() throws Exception {
        MvcResult result = mockMvc.perform(get("/user/dashboard").session(loginAs("user02")))
                .andExpect(status().isOk())
                .andExpect(view().name("user/dashboard"))
                .andExpect(model().attributeExists("data", "presets"))
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertThat(html).contains("Dashboard", "Trần Thị Bình", "Ngày bắt đầu", "Ngày kết thúc",
                "Thống kê quỹ", "Nhiệm vụ có hạn trong kỳ", "Lịch sử thu - chi trong kỳ");
    }

    @Test
    void locTheoThang1Nam2026() throws Exception {
        MvcResult result = mockMvc.perform(get("/user/dashboard")
                        .param("from", "2026-01-01").param("to", "2026-01-31")
                        .session(loginAs("user02")))
                .andExpect(status().isOk())
                .andReturn();

        DashboardData_24133033 data = (DashboardData_24133033) result.getModelAndView().getModel().get("data");
        assertThat(data.getFrom()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(data.getTo()).isEqualTo(LocalDate.of(2026, 1, 31));
        // Dữ liệu mẫu tháng 1: 4/6 thành viên đóng 50.000 đ, chi 150.000 đ
        assertThat(data.getTotalIncome()).isEqualTo(200_000L);
        assertThat(data.getTotalExpense()).isEqualTo(150_000L);
        assertThat(data.getPeriodBalance()).isEqualTo(50_000L);
        assertThat(data.getTransactionCount()).isEqualTo(5);
        assertThat(data.getTasks()).hasSize(1);
        assertThat(data.getMonthlyStats()).hasSize(1);
        // user02 đã đóng quỹ tháng 1
        assertThat(data.getMyTaskDone()).isEqualTo(1);
        assertThat(data.getMyPaidAmount()).isEqualTo(50_000L);
        assertThat(data.getTransactions())
                .allMatch(t -> !t.getTransactionDate().isBefore(data.getFrom())
                        && !t.getTransactionDate().isAfter(data.getTo()));

        assertThat(result.getResponse().getContentAsString()).contains("200.000 đ", "150.000 đ");
    }

    @Test
    void thanhVienChuaDongThiBaoQuaHan() {
        DashboardData_24133033 data = dashboardService.getDashboard(
                userRepository.findByUsername("user01").orElseThrow().getId(),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        TaskStatus_24133033 janTask = data.getTasks().get(0);
        assertThat(janTask.isDone()).isFalse();
        assertThat(janTask.isOverdue()).isTrue();
        assertThat(janTask.getDoneCount()).isEqualTo(4);
        assertThat(data.getMyOverdueCount()).isEqualTo(1);
        assertThat(data.getMyOverdueAmount()).isEqualTo(50_000L);
        assertThat(data.getMyPaidAmount()).isZero();
    }

    @Test
    void ngayBatDauSauNgayKetThucThiDoiCho() throws Exception {
        MvcResult result = mockMvc.perform(get("/user/dashboard")
                        .param("from", "2026-03-31").param("to", "2026-03-01")
                        .session(loginAs("user02")))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("errorMessage"))
                .andReturn();

        DashboardData_24133033 data = (DashboardData_24133033) result.getModelAndView().getModel().get("data");
        assertThat(data.getFrom()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(data.getTo()).isEqualTo(LocalDate.of(2026, 3, 31));
    }

    @Test
    void adminXemDuocDashboardKhongCoPhanCaNhan() throws Exception {
        MvcResult result = mockMvc.perform(get("/user/dashboard").session(loginAs("admin")))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getResponse().getContentAsString()).doesNotContain("Của tôi trong kỳ");
    }
}
