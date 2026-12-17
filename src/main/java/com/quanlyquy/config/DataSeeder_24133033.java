package com.quanlyquy.config;

import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.CategoryType_24133033;
import com.quanlyquy.entity.Category_24133033;
import com.quanlyquy.entity.Project_24133033;
import com.quanlyquy.entity.Role_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.repository.CategoryRepository_24133033;
import com.quanlyquy.repository.ProjectRepository_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import com.quanlyquy.service.impl.FileStorageServiceImpl_24133033;
import com.quanlyquy.service.impl.ProjectServiceImpl_24133033;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Nạp dữ liệu mẫu năm 2026 khi database còn trống: tài khoản, danh mục, nhiệm vụ (đủ 3 trạng thái)
 * và ảnh biên lai mẫu trong thư mục upload. Không chạy lại nếu bảng users đã có dữ liệu.
 */
@Component
public class DataSeeder_24133033 implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder_24133033.class);
    private static final String DEFAULT_PASSWORD = "123456";
    private static final long MONTHLY_FEE = 50_000L;

    private final UserRepository_24133033 userRepository;
    private final CategoryRepository_24133033 categoryRepository;
    private final ProjectRepository_24133033 projectRepository;
    private final PasswordEncoder passwordEncoder;
    private final Path evidenceDir;

    public DataSeeder_24133033(UserRepository_24133033 userRepository,
                               CategoryRepository_24133033 categoryRepository,
                               ProjectRepository_24133033 projectRepository,
                               PasswordEncoder passwordEncoder,
                               @Value("${app.upload-dir}") String uploadDir) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.projectRepository = projectRepository;
        this.passwordEncoder = passwordEncoder;
        this.evidenceDir = Paths.get(uploadDir).toAbsolutePath().normalize()
                .resolve(ProjectServiceImpl_24133033.EVIDENCE_FOLDER);
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        String password = passwordEncoder.encode(DEFAULT_PASSWORD);

        // ----- Người dùng -----
        User_24133033 admin = userRepository.save(new User_24133033(
                "admin", password, "Thủ quỹ (Admin)", "admin@quanlyquy.vn", "0900000000", Role_24133033.ADMIN));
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
            members.add(userRepository.save(new User_24133033(memberInfo[i][0], password, memberInfo[i][1],
                    memberInfo[i][0] + "@quanlyquy.vn", String.format("09123456%02d", i + 1), Role_24133033.USER)));
        }

        // ----- Danh mục -----
        Category_24133033 monthlyFee = category("DQ", "Đóng quỹ định kỳ", "Phí đóng quỹ hằng tháng của thành viên",
                CategoryType_24133033.THU, admin, ApprovalStatus_24133033.APPROVED, null);
        Category_24133033 eventFee = category("DG", "Đóng góp sự kiện", "Đóng góp cho liên hoan, dã ngoại",
                CategoryType_24133033.THU, admin, ApprovalStatus_24133033.APPROVED, null);
        category("TT", "Tài trợ, ủng hộ", "Tiền tài trợ, ủng hộ từ bên ngoài",
                CategoryType_24133033.THU, admin, ApprovalStatus_24133033.APPROVED, null);
        Category_24133033 eventCost = category("CSK", "Chi sự kiện", "Chi phí tổ chức sự kiện, liên hoan",
                CategoryType_24133033.CHI, admin, ApprovalStatus_24133033.APPROVED, null);
        Category_24133033 shopping = category("CMS", "Chi mua sắm", "Văn phòng phẩm, in ấn, quà tặng",
                CategoryType_24133033.CHI, admin, ApprovalStatus_24133033.APPROVED, null);
        category("KT", "Quỹ khen thưởng", "Đề xuất lập quỹ khen thưởng thành viên có thành tích tốt",
                CategoryType_24133033.THU, members.get(0), ApprovalStatus_24133033.PENDING, null);
        category("PHAT", "Tiền phạt đi trễ", "Đề xuất thu tiền phạt thành viên đi họp trễ",
                CategoryType_24133033.THU, members.get(2), ApprovalStatus_24133033.REJECTED,
                "Lớp không áp dụng hình thức phạt tiền");

        // ----- Nhiệm vụ đóng quỹ hằng tháng năm 2026 -----
        int year = 2026;
        for (int month = 1; month <= 12; month++) {
            for (int i = 0; i < members.size(); i++) {
                if ((i + month) % 7 == 0) {
                    continue; // thành viên này chưa khai báo tháng này
                }
                LocalDate date = YearMonth.of(year, month).atDay(1).plusDays((i * 4L + month) % 25);
                if (date.isAfter(today)) {
                    continue;
                }
                ApprovalStatus_24133033 status = ApprovalStatus_24133033.APPROVED;
                String reason = null;
                if (YearMonth.from(date).equals(YearMonth.from(today)) || (i + month) % 11 == 0) {
                    status = ApprovalStatus_24133033.PENDING;
                } else if ((i * month) % 13 == 5) {
                    status = ApprovalStatus_24133033.REJECTED;
                    reason = "Ảnh biên lai không rõ số tiền, vui lòng chụp lại";
                }
                project("Đóng phí tháng " + month + " năm " + year,
                        "Chuyển khoản phí quỹ tháng " + month + "/" + year + " vào tài khoản của lớp.",
                        MONTHLY_FEE, date, monthlyFee, members.get(i), status, reason, admin, "BIÊN LAI CHUYỂN TIỀN");
            }
        }

        // ----- Đóng góp sự kiện -----
        for (int i = 0; i < members.size(); i++) {
            project("Đóng góp liên hoan giữa năm", "Đóng góp cho buổi liên hoan giữa năm của lớp.",
                    100_000L, LocalDate.of(year, 6, 5 + i), eventFee, members.get(i),
                    ApprovalStatus_24133033.APPROVED, null, admin, "BIÊN LAI CHUYỂN TIỀN");
        }

        // ----- Các khoản chi (thủ quỹ khai báo, đã duyệt) -----
        Object[][] expenses = {
                {LocalDate.of(year, 1, 20), 150_000L, "Mua nước uống buổi họp lớp đầu năm", shopping},
                {LocalDate.of(year, 3, 8), 300_000L, "Hoa và quà tặng 8/3", shopping},
                {LocalDate.of(year, 4, 10), 200_000L, "In tài liệu ôn thi giữa kỳ", shopping},
                {LocalDate.of(year, 6, 20), 900_000L, "Liên hoan giữa năm", eventCost},
                {LocalDate.of(year, 9, 5), 250_000L, "Văn phòng phẩm đầu học kỳ", shopping},
                {LocalDate.of(year, 11, 19), 500_000L, "Hoa và quà tặng thầy cô 20/11", shopping},
                {LocalDate.of(year, 12, 10), 180_000L, "Đặt cọc in áo đồng phục lớp", shopping},
        };
        for (Object[] e : expenses) {
            LocalDate date = (LocalDate) e[0];
            if (!date.isAfter(today)) {
                project((String) e[2], "Khoản chi từ quỹ lớp, có hóa đơn kèm theo.", (Long) e[1], date,
                        (Category_24133033) e[3], admin, ApprovalStatus_24133033.APPROVED, null, admin, "HÓA ĐƠN CHI QUỸ");
            }
        }
        log.info("Đã nạp dữ liệu mẫu: {} người dùng, {} danh mục, {} nhiệm vụ",
                userRepository.count(), categoryRepository.count(), projectRepository.count());
    }

    private Category_24133033 category(String code, String name, String description, CategoryType_24133033 type,
                                       User_24133033 createdBy, ApprovalStatus_24133033 status, String reason) {
        Category_24133033 c = new Category_24133033(code, name, description, type);
        c.setCreatedBy(createdBy);
        c.setStatus(status);
        c.setRejectReason(reason);
        return categoryRepository.save(c);
    }

    private void project(String name, String description, long amount, LocalDate date, Category_24133033 category,
                         User_24133033 user, ApprovalStatus_24133033 status, String reason, User_24133033 admin,
                         String receiptTitle) {
        Project_24133033 p = new Project_24133033();
        p.setCode("TMP" + System.nanoTime());
        p.setName(name);
        p.setDescription(description);
        p.setAmount(amount);
        p.setTaskDate(date);
        p.setCategory(category);
        p.setUser(user);
        p.setStatus(status);
        p.setRejectReason(reason);
        p.setCreatedAt(date.atTime(9, 0));
        if (status != ApprovalStatus_24133033.PENDING) {
            p.setReviewedBy(admin);
            p.setReviewedAt(date.plusDays(1).atTime(20, 0).isAfter(LocalDateTime.now())
                    ? LocalDateTime.now() : date.plusDays(1).atTime(20, 0));
        }
        p = projectRepository.save(p);
        p.setCode(String.format("NV%05d", p.getId()));
        p.setEvidenceImage(createReceiptImage(p, receiptTitle));
    }

    /** Vẽ một ảnh biên lai mẫu và trả về đường dẫn web của ảnh. */
    private String createReceiptImage(Project_24133033 p, String title) {
        String fileName = "seed-" + p.getCode().toLowerCase(Locale.ROOT) + ".png";
        try {
            Files.createDirectories(evidenceDir);
            BufferedImage img = new BufferedImage(520, 320, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(250, 250, 245));
            g.fillRect(0, 0, 520, 320);
            g.setColor(new Color(13, 110, 253));
            g.setStroke(new BasicStroke(4));
            g.drawRect(8, 8, 503, 303);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
            g.drawString(title, 30, 55);
            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
            String amount = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(p.getAmount()) + " đ";
            String[] lines = {
                    "Mã nhiệm vụ: " + p.getCode(),
                    "Người thực hiện: " + p.getUser().getFullName(),
                    "Nội dung: " + p.getName(),
                    "Số tiền: " + amount,
                    "Ngày: " + p.getTaskDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    "Tài khoản nhận: Quỹ lớp - 0123456789",
            };
            for (int i = 0; i < lines.length; i++) {
                g.drawString(lines[i], 30, 100 + i * 34);
            }
            g.dispose();
            ImageIO.write(img, "png", evidenceDir.resolve(fileName).toFile());
            return FileStorageServiceImpl_24133033.WEB_PREFIX + ProjectServiceImpl_24133033.EVIDENCE_FOLDER + "/" + fileName;
        } catch (IOException | RuntimeException e) {
            log.warn("Không tạo được ảnh biên lai mẫu cho {}: {}", p.getCode(), e.getMessage());
            return null;
        }
    }
}
