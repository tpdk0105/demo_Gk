package com.quanlyquy.config;

import com.quanlyquy.entity.Role_24133033;
import com.quanlyquy.entity.Task_24133033;
import com.quanlyquy.entity.TransactionType_24133033;
import com.quanlyquy.entity.Transaction_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.repository.TaskRepository_24133033;
import com.quanlyquy.repository.TransactionRepository_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Nạp dữ liệu mẫu năm 2026 khi database còn trống, để trang Dashboard có số liệu khi chạy thử.
 * Không chạy lại nếu bảng users đã có dữ liệu.
 */
@Component
public class DataSeeder_24133033 implements CommandLineRunner {

    private static final long MONTHLY_FEE = 50_000L;

    private final UserRepository_24133033 userRepository;
    private final TaskRepository_24133033 taskRepository;
    private final TransactionRepository_24133033 transactionRepository;

    public DataSeeder_24133033(UserRepository_24133033 userRepository,
                               TaskRepository_24133033 taskRepository,
                               TransactionRepository_24133033 transactionRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();

        // ----- Người dùng -----
        User_24133033 admin = userRepository.save(new User_24133033(
                "admin", "123456", "Thủ quỹ (Admin)", "admin@quanlyquy.vn", "0900000000", Role_24133033.ADMIN));
        String[][] memberInfo = {
                {"user01", "Nguyễn Văn An"},
                {"user02", "Trần Thị Bình"},
                {"user03", "Lê Hoàng Cường"},
                {"user04", "Phạm Minh Dũng"},
                {"user05", "Võ Thị Hoa"},
                {"user06", "Đặng Quốc Khánh"},
        };
        List<User_24133033> members = new ArrayList<>();
        for (int i = 0; i < memberInfo.length; i++) {
            members.add(userRepository.save(new User_24133033(
                    memberInfo[i][0], "123456", memberInfo[i][1],
                    memberInfo[i][0] + "@quanlyquy.vn", String.format("09123456%02d", i + 1), Role_24133033.USER)));
        }

        // ----- Nhiệm vụ: đóng quỹ hằng tháng năm 2026 + một khoản đóng góp riêng -----
        int year = 2026;
        List<Task_24133033> tasks = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            YearMonth ym = YearMonth.of(year, month);
            tasks.add(taskRepository.save(new Task_24133033(
                    "Đóng quỹ tháng " + month + "/" + year,
                    "Mỗi thành viên đóng 50.000 đ quỹ tháng " + month + "/" + year
                            + ". Nộp kèm ảnh biên lai chuyển khoản làm minh chứng.",
                    MONTHLY_FEE, ym.atEndOfMonth())));
        }
        tasks.add(taskRepository.save(new Task_24133033(
                "Đóng góp liên hoan giữa năm",
                "Mỗi thành viên đóng 100.000 đ cho buổi liên hoan giữa năm.",
                100_000L, LocalDate.of(year, 6, 15))));
        tasks.add(taskRepository.save(new Task_24133033(
                "Đóng góp liên hoan cuối năm",
                "Mỗi thành viên đóng 100.000 đ cho buổi liên hoan cuối năm.",
                100_000L, LocalDate.of(year, 12, 24))));

        // ----- Giao dịch THU: thành viên hoàn thành nhiệm vụ (có vài người chưa đóng) -----
        for (int t = 0; t < tasks.size(); t++) {
            Task_24133033 task = tasks.get(t);
            for (int i = 0; i < members.size(); i++) {
                if ((i + t) % 5 == 0) {
                    continue; // thành viên này chưa hoàn thành nhiệm vụ
                }
                LocalDate paidDate = task.getDueDate().minusDays((i * 3L + t) % 20);
                if (paidDate.isAfter(today)) {
                    continue; // chưa đến ngày đóng
                }
                transactionRepository.save(new Transaction_24133033(
                        TransactionType_24133033.THU, task.getAmount(), paidDate,
                        members.get(i).getFullName() + " - " + task.getTitle(), members.get(i), task));
            }
        }

        // ----- Giao dịch CHI của quỹ -----
        Object[][] expenses = {
                {LocalDate.of(year, 1, 20), 150_000L, "Mua nước uống buổi họp lớp đầu năm"},
                {LocalDate.of(year, 3, 8), 300_000L, "Hoa và quà tặng 8/3"},
                {LocalDate.of(year, 4, 10), 200_000L, "In tài liệu ôn thi giữa kỳ"},
                {LocalDate.of(year, 6, 20), 900_000L, "Liên hoan giữa năm"},
                {LocalDate.of(year, 9, 5), 250_000L, "Văn phòng phẩm đầu học kỳ"},
                {LocalDate.of(year, 11, 19), 500_000L, "Hoa và quà tặng thầy cô 20/11"},
                {LocalDate.of(year, 12, 10), 180_000L, "In áo đồng phục (đặt cọc)"},
        };
        for (Object[] e : expenses) {
            LocalDate date = (LocalDate) e[0];
            if (date.isAfter(today)) {
                continue;
            }
            transactionRepository.save(new Transaction_24133033(
                    TransactionType_24133033.CHI, (Long) e[1], date, (String) e[2], admin, null));
        }
    }
}
