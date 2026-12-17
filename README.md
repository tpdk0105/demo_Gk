# Website Quản lý quỹ lớp / quỹ câu lạc bộ

Spring Boot 3 + Spring Data JPA + Thymeleaf. MSSV: 24133033.

## Câu 3: Dashboard của user

Đường dẫn: `/user/dashboard` (hoặc `/dashboard`). Trang chỉ xem được sau khi đăng nhập: controller đọc đối tượng
`User_24133033` trong session với khóa `DashboardController_24133033.SESSION_USER` (`"loggedInUser"`).
Nếu chưa đăng nhập thì chuyển về `/login`. Trang đăng nhập (Câu 2) cần gán khóa này khi đăng nhập thành công:

```java
session.setAttribute(DashboardController_24133033.SESSION_USER, user);
return "redirect:/user/dashboard";
```

Nội dung trang:

- **Bộ lọc** theo ngày bắt đầu và ngày kết thúc (mặc định: đầu năm đến hết tháng hiện tại), các nút lọc nhanh
  (tháng này, tháng trước, quý này, năm nay). Nếu ngày bắt đầu sau ngày kết thúc thì tự đổi chỗ và báo cho người dùng.
- **Thống kê quỹ trong kỳ:** tổng thu, tổng chi, chênh lệch thu chi, số giao dịch; số dư quỹ hiện tại, số thành viên.
- **Thống kê cá nhân** (thành viên): số tiền đã đóng, số nhiệm vụ đã hoàn thành, số nhiệm vụ quá hạn và số tiền còn nợ.
- **Thu chi theo tháng:** biểu đồ cột (Chart.js) và bảng.
- **Nhiệm vụ có hạn trong kỳ:** tiến độ hoàn thành của cả lớp và trạng thái của người đang đăng nhập.
- **Thống kê theo thành viên:** số nhiệm vụ đã và chưa hoàn thành, tổng tiền đã đóng.
- **Lịch sử thu chi trong kỳ.**

## Cơ sở dữ liệu

| Bảng | Entity | Nội dung |
|---|---|---|
| `users` | `User_24133033` | Thành viên, vai trò `USER` / `ADMIN` |
| `tasks` | `Task_24133033` | Nhiệm vụ (ví dụ: đóng quỹ tháng 1/2026), số tiền mỗi người, hạn |
| `fund_transactions` | `Transaction_24133033` | Giao dịch thu/chi; khoản thu gắn với thành viên và nhiệm vụ, có ảnh minh chứng |

Thành viên hoàn thành một nhiệm vụ khi có giao dịch `THU` gắn với thành viên đó và nhiệm vụ đó.
Khi database trống, `DataSeeder_24133033` nạp dữ liệu mẫu năm 2026 (tài khoản `admin`, `user01` … `user06`, mật khẩu `123456`).

## Cấu trúc 3 tầng

```
src/main/java/com/quanlyquy/
├── controller/   DashboardController_24133033        (Presentation Layer)
├── service/      DashboardService_24133033           (Business Layer)
│   └── impl/     DashboardServiceImpl_24133033
├── repository/   *Repository_24133033                (Data Access Layer)
├── entity/       User, Task, Transaction, Role, TransactionType
├── dto/          DashboardData, TaskStatus, MonthlyStat, MemberStat
└── config/       DataSeeder_24133033
src/main/resources/templates/user/dashboard.html
```

## Chạy

Cần JDK 17 trở lên.

```bash
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
./mvnw test                 # chạy test của Dashboard
```

Mặc định dùng H2 trong bộ nhớ (console: `/h2-console`, JDBC URL `jdbc:h2:mem:quanlyquy`).
Muốn dùng MySQL thì sửa phần datasource trong `src/main/resources/application.properties`.
