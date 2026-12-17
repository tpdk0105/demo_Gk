# Website Quản lý quỹ lớp / quỹ câu lạc bộ

Đề thi Quá trình HK1 2026-2027, môn Lập trình Web, **Đề số 3**. MSSV: **24133033**.

Công nghệ: **Spring Boot 3.5 + Spring Data JPA + JSP/JSTL + SiteMesh 3** (decorator), H2 (mặc định) hoặc MySQL.

## Chạy

Cần JDK 17 trở lên.

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
# hoặc đóng gói rồi chạy file war (JSP chỉ chạy được khi đóng gói war)
./mvnw package
java -jar target/quan-ly-quy-0.0.1-SNAPSHOT.war
./mvnw test                     # 30 test cho Câu 2 đến Câu 5
```

Mở http://localhost:8080. Lần chạy đầu tự nạp dữ liệu mẫu năm 2026: tài khoản `admin` (Admin),
`user01` … `user06` (User), mật khẩu `123456`, cùng ảnh biên lai mẫu.

- Database H2 lưu ở `./data` (console: `/h2-console`, JDBC URL `jdbc:h2:file:./data/quanlyquy`).
  Muốn dùng MySQL thì sửa phần datasource trong `src/main/resources/application.properties`.
- Ảnh minh chứng lưu ở thư mục `./uploads/evidence`, phục vụ trên web tại `/uploads/evidence/...`.
- Họ tên, MSSV, Mã đề ở Footer: sửa `app.student.name`, `app.student.id`, `app.exam.code` trong `application.properties`
  (chữ có dấu viết dạng `\uXXXX` vì file `.properties` được đọc theo ISO-8859-1).

## Đối chiếu với đề

| Câu | Yêu cầu | Thực hiện |
|---|---|---|
| 1 | Mô hình 3 tầng | `controller` (Presentation, MVC) → `service` + `service/impl` (Business) → `repository` (Data Access); `entity`, `dto` |
| 1 | Cấu trúc database | 3 bảng `users`, `categories`, `projects` (mục Cơ sở dữ liệu bên dưới) |
| 1 | SiteMesh Decorator cho User và Admin | `SiteMeshConfig_24133033`: `/admin/*` → `WEB-INF/decorators/admin.jsp`, còn lại → `WEB-INF/decorators/user.jsp` |
| 1 | Header: Trang Chủ, Sản phẩm, Đăng nhập/Profile, Đăng xuất | Có ở cả hai decorator; chưa đăng nhập hiện "Đăng nhập", đã đăng nhập hiện "Profile" và "Đăng xuất" |
| 1 | Footer: Họ tên, MSSV, Mã đề | `WEB-INF/views/common/footer.jspf`, lấy từ `application.properties` |
| 2 | Đăng ký, Đăng nhập, Đăng xuất dùng Session | `AuthController_24133033`; người dùng lưu trong session khóa `loggedInUser`; mật khẩu băm BCrypt |
| 2 | Đăng nhập đúng → trang chủ của User, sai → quay lại trang đăng nhập | User → `/user/dashboard`, Admin → `/admin/dashboard`; sai → `/login` kèm thông báo |
| 3 | Dashboard, thống kê theo database Câu 1 | Tổng thu, tổng chi, chênh lệch, số dư quỹ; số nhiệm vụ theo trạng thái; thu chi theo tháng (biểu đồ + bảng); theo danh mục; theo thành viên; nhiệm vụ của tôi |
| 3 | Lọc theo ngày bắt đầu và ngày kết thúc | Ô chọn ngày + nút lọc nhanh (tháng này, tháng trước, quý này, năm nay); ngày bắt đầu sau ngày kết thúc thì tự đổi chỗ |
| 4 | Trang chi tiết 1 nhiệm vụ có hình minh chứng lưu vào thư mục trên web | `/user/projects/{id}`, `/admin/projects/{id}` (`project-detail.jsp`); ảnh upload lưu vào `uploads/evidence`, ví dụ "Đóng phí tháng 1 năm 2026" kèm biên lai chuyển tiền |
| 5 | Admin duyệt nhiệm vụ user đã khai báo | Duyệt / Từ chối ở danh sách và trang chi tiết; từ chối bắt buộc nhập lý do |
| 5 | CRUD (xem, duyệt, từ chối có lý do) bảng Project và Category | `/admin/projects`, `/admin/categories`: xem, thêm, sửa, xóa, duyệt, từ chối có lý do |
| 5 | Tìm theo tên hoặc mã, phân trang 10 nhiệm vụ/trang | Ô tìm kiếm + lọc trạng thái; `PAGE_SIZE = 10` |
| | Tên Class, Interface, Controller, Service: `Tên_MSSV.java` | Mọi file `.java` đều có dạng `Tên_24133033.java` |

## Cơ sở dữ liệu

| Bảng | Entity | Nội dung |
|---|---|---|
| `users` | `User_24133033` | Thành viên: tên đăng nhập, mật khẩu (BCrypt), họ tên, email, SĐT, vai trò `USER` / `ADMIN` |
| `categories` | `Category_24133033` | Danh mục nhiệm vụ: mã, tên, loại `THU` / `CHI`, trạng thái duyệt, lý do từ chối, người tạo |
| `projects` | `Project_24133033` | Nhiệm vụ do thành viên khai báo: mã `NV00001`, tên, số tiền, ngày thực hiện, ảnh minh chứng, danh mục, người khai báo, trạng thái `PENDING` / `APPROVED` / `REJECTED`, lý do từ chối, người duyệt, thời điểm duyệt |

Luồng nghiệp vụ: thành viên khai báo nhiệm vụ kèm ảnh minh chứng → Admin duyệt hoặc từ chối (có lý do) →
chỉ nhiệm vụ đã duyệt được tính vào thu chi của quỹ. Thành viên được sửa / xóa nhiệm vụ chưa duyệt; sửa nhiệm vụ
bị từ chối thì gửi lại để duyệt. Thành viên có thể đề xuất danh mục mới, Admin duyệt hoặc từ chối.

## Cấu trúc

```
src/main/java/com/quanlyquy/
├── controller/      Home, Auth, Profile, Dashboard, Project (User), AdminProject, AdminCategory
├── service/         interface *Service_24133033
│   └── impl/        *ServiceImpl_24133033
├── repository/      *Repository_24133033 (Spring Data JPA)
├── entity/          User, Category, Project, Role, CategoryType, ApprovalStatus
├── dto/             form đăng ký, profile, nhiệm vụ, danh mục; dữ liệu Dashboard
├── config/          SiteMesh, interceptor kiểm tra đăng nhập, BCrypt, thư mục upload, dữ liệu mẫu
├── exception/       lỗi nghiệp vụ, không tìm thấy, trang lỗi
└── common/          hằng số (khóa session, số dòng mỗi trang)
src/main/webapp/WEB-INF/
├── decorators/      user.jsp, admin.jsp (SiteMesh)
└── views/           home, auth/, user/, admin/, project-detail, profile, common/ (header, footer, phân trang...)
```
