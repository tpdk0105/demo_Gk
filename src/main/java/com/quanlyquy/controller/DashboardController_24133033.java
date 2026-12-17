package com.quanlyquy.controller;

import com.quanlyquy.common.AppConstants_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.service.DashboardService_24133033;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Câu 3: Dashboard sau khi đăng nhập, lọc theo ngày bắt đầu và ngày kết thúc. */
@Controller
public class DashboardController_24133033 {

    private final DashboardService_24133033 dashboardService;

    public DashboardController_24133033(DashboardService_24133033 dashboardService) {
        this.dashboardService = dashboardService;
    }

    /** Trang chủ của User sau khi đăng nhập thành công. */
    @GetMapping("/user/dashboard")
    public String userDashboard(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                Model model) {
        fill(model, currentUser, from, to, "/user/dashboard");
        return "user/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(@SessionAttribute(AppConstants_24133033.SESSION_USER) User_24133033 currentUser,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                 Model model) {
        fill(model, currentUser, from, to, "/admin/dashboard");
        return "admin/dashboard";
    }

    private void fill(Model model, User_24133033 user, LocalDate from, LocalDate to, String url) {
        // Mặc định: từ đầu năm nay đến hết tháng hiện tại
        LocalDate today = LocalDate.now();
        if (from == null) {
            from = today.withDayOfYear(1);
        }
        if (to == null) {
            to = YearMonth.from(today).atEndOfMonth();
        }
        if (from.isAfter(to)) {
            model.addAttribute("filterError", "Ngày bắt đầu phải trước hoặc bằng ngày kết thúc. Đã tự đổi chỗ hai ngày.");
            LocalDate tmp = from;
            from = to;
            to = tmp;
        }
        model.addAttribute("data", dashboardService.getDashboard(user.getId(), from, to));
        model.addAttribute("dashboardUrl", url);
        model.addAttribute("presets", presets(today));
    }

    /** Các khoảng lọc nhanh: {nhãn, từ ngày, đến ngày}. */
    private List<Map<String, Object>> presets(LocalDate today) {
        List<Map<String, Object>> presets = new ArrayList<>();
        YearMonth thisMonth = YearMonth.from(today);
        YearMonth lastMonth = thisMonth.minusMonths(1);
        LocalDate quarterStart = today.with(IsoFields.DAY_OF_QUARTER, 1);
        presets.add(Map.of("label", "Tháng này", "from", thisMonth.atDay(1), "to", thisMonth.atEndOfMonth()));
        presets.add(Map.of("label", "Tháng trước", "from", lastMonth.atDay(1), "to", lastMonth.atEndOfMonth()));
        presets.add(Map.of("label", "Quý này", "from", quarterStart, "to", quarterStart.plusMonths(3).minusDays(1)));
        presets.add(Map.of("label", "Năm nay", "from", today.withDayOfYear(1), "to", today.withDayOfYear(today.lengthOfYear())));
        return presets;
    }
}
