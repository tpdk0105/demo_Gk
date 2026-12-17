package com.quanlyquy.controller;

import com.quanlyquy.dto.DashboardData_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.service.DashboardService_24133033;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.IsoFields;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Câu 3: trang Dashboard của user sau khi đăng nhập thành công.
 * Trang đăng nhập (Câu 2) cần lưu đối tượng {@link User_24133033} vào session
 * với khóa {@link #SESSION_USER}.
 */
@Controller
public class DashboardController_24133033 {

    /** Khóa session chứa người dùng đã đăng nhập (dùng chung với trang đăng nhập). */
    public static final String SESSION_USER = "loggedInUser";

    private final DashboardService_24133033 dashboardService;

    public DashboardController_24133033(DashboardService_24133033 dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping({"/user/dashboard", "/dashboard"})
    public String dashboard(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                            HttpSession session,
                            Model model) {
        Object sessionUser = session.getAttribute(SESSION_USER);
        if (!(sessionUser instanceof User_24133033 user)) {
            return "redirect:/login";
        }

        // Mặc định: từ đầu năm nay đến hết tháng hiện tại
        LocalDate today = LocalDate.now();
        if (from == null) {
            from = today.withDayOfYear(1);
        }
        if (to == null) {
            to = YearMonth.from(today).atEndOfMonth();
        }
        if (from.isAfter(to)) {
            model.addAttribute("errorMessage", "Ngày bắt đầu phải trước hoặc bằng ngày kết thúc. Đã tự đổi chỗ hai ngày.");
            LocalDate tmp = from;
            from = to;
            to = tmp;
        }

        DashboardData_24133033 data = dashboardService.getDashboard(user.getId(), from, to);
        model.addAttribute("data", data);
        model.addAttribute("presets", buildPresets(today));
        return "user/dashboard";
    }

    /** Các khoảng lọc nhanh: tên -> {từ ngày, đến ngày}. */
    private Map<String, LocalDate[]> buildPresets(LocalDate today) {
        Map<String, LocalDate[]> presets = new LinkedHashMap<>();
        YearMonth thisMonth = YearMonth.from(today);
        presets.put("Tháng này", new LocalDate[]{thisMonth.atDay(1), thisMonth.atEndOfMonth()});
        YearMonth lastMonth = thisMonth.minusMonths(1);
        presets.put("Tháng trước", new LocalDate[]{lastMonth.atDay(1), lastMonth.atEndOfMonth()});
        LocalDate quarterStart = today.with(IsoFields.DAY_OF_QUARTER, 1);
        presets.put("Quý này", new LocalDate[]{quarterStart, quarterStart.plusMonths(3).minusDays(1)});
        presets.put("Năm nay", new LocalDate[]{today.withDayOfYear(1), today.withDayOfYear(today.lengthOfYear())});
        return presets;
    }
}
