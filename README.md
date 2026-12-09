# Hệ Thống Quản Lý Nhà Xe (QuanLyNhaXe)

Ứng dụng desktop hỗ trợ quản lý vận hành nhà xe khách liên tỉnh, xây dựng bằng Java Swing theo mô hình phân lớp MVC / DAO kết nối cơ sở dữ liệu MySQL.

## Chức năng chính

* **Xác thực & Phân quyền:** Đăng nhập bảo mật mật khẩu bằng BCrypt, phân tách quyền hạn giữa Quản trị viên (`ADMIN`) và Nhân viên (`STAFF`), tự động ghi nhận nhật ký hoạt động hệ thống.
* **Quản lý danh mục:** Quản lý thông tin Xe, Loại xe, Tài xế, Phụ xe, Tuyến đường, Điểm đón/trả và Khách hàng.
* **Điều phối chuyến xe:** Lập lịch trình, phân công xe, tài xế, phụ xe và theo dõi trạng thái vận hành từng chuyến.
* **Bán vé & Đặt chỗ:** Sơ đồ ghế trực quan theo loại xe, cơ chế giữ ghế tạm thời trong 3 phút và xử lý giao dịch đồng thời an toàn (`Transaction` kết hợp khóa dòng `SELECT ... FOR UPDATE`).
* **Thống kê & Báo cáo:** Thống kê doanh thu và tỷ lệ lấp đầy ghế theo tuyến đường và khoảng thời gian.

## Công nghệ sử dụng

* **Ngôn ngữ:** Java 17
* **Giao diện:** Java Swing & FlatLaf
* **Cơ sở dữ liệu:** MySQL (kết nối qua JDBC)
* **Bảo mật:** jBCrypt
* **Quản lý thư viện:** Apache Maven

## Cấu trúc dự án

* `src/main/java/com/nhaxe/model` — Các lớp thực thể (Entity) ánh xạ bảng dữ liệu.
* `src/main/java/com/nhaxe/dao` — Tầng truy xuất cơ sở dữ liệu sử dụng `PreparedStatement` và `ResultSet`.
* `src/main/java/com/nhaxe/controller` — Tầng xử lý nghiệp vụ, kiểm tra dữ liệu đầu vào (`ActionResult`) và quản lý phiên đăng nhập (`SessionManager`).
* `src/main/java/com/nhaxe/view` — Các màn hình giao diện người dùng (`MainFrame` và các `*Panel`).
* `src/main/java/com/nhaxe/util` — Các lớp tiện ích kết nối cơ sở dữ liệu (`DBConnection`), định dạng bảng và giao diện.
* `quan_ly_nha_xe.sql` — Tệp khởi tạo cấu trúc bảng và dữ liệu mẫu MySQL.

## Hướng dẫn cài đặt và chạy ứng dụng

1. **Khởi tạo cơ sở dữ liệu:**
   Mở MySQL Workbench (hoặc công cụ quản trị MySQL), tạo database tên `quan_ly_nha_xe` và chạy tệp `quan_ly_nha_xe.sql` để tạo bảng cùng dữ liệu mẫu.
2. **Kiểm tra cấu hình kết nối:**
   Mở tệp `DBConnection.java` trong gói `com.nhaxe.util` và đối chiếu thông số kết nối cục bộ:
   * **URL:** `jdbc:mysql://localhost:3306/quan_ly_nha_xe?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh&useSSL=false&allowPublicKeyRetrieval=true`
   * **Tài khoản / Mật khẩu mặc định:** `root` / `root` (cập nhật lại nếu cấu hình MySQL trên máy sử dụng mật khẩu khác).
3. **Chạy chương trình:**
   Mở thư mục dự án bằng IntelliJ IDEA, chờ Maven tải đầy đủ các thư viện khai báo trong `pom.xml`, sau đó chạy phương thức `main` của ứng dụng.

## Thông tin nhóm thực hiện

* **Đề tài:** Xây dựng phần mềm Quản lý nhà xe
* **Sinh viên thực hiện:** Nguyễn Anh Đức
