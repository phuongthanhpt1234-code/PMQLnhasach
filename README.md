# BookStore-Management – Phần mềm Quản lý Nhà sách

Ứng dụng desktop **Java Swing** theo kiến trúc **3 lớp** (GUI – BUS – DAO – Model), build bằng **Maven**, lưu dữ liệu trên **MySQL** qua JDBC.

## Yêu cầu
- JDK 17 trở lên
- Apache Maven 3.8+
- MySQL 8+ (hoặc MariaDB 10.5+)

## Cài đặt & chạy
1. Tạo CSDL và dữ liệu mẫu:
   ```bash
   mysql -u root -p < database/bookstore.sql
   ```
2. Sửa `src/main/resources/db.properties` (user/password MySQL của bạn).
3. Chạy:
   ```bash
   mvn compile exec:java            # chạy trực tiếp
   mvn clean package                # đóng gói
   java -jar target/bookstore-management-1.0.0.jar
   ```

## Tài khoản mẫu
| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị | `admin` | `admin123` |
| Nhân viên | `staff` | `staff123` |

Nhân viên (STAFF) chỉ thấy: Bán hàng, Quản lý sách, Thể loại, Khách hàng. Quản trị (ADMIN) thấy thêm: Nhân viên, Thống kê.

## Chức năng
- **Đăng nhập** (mật khẩu băm SHA-256), phân quyền ADMIN/STAFF, khóa tài khoản.
- **Quản lý sách**: thêm/sửa/xóa, tìm theo tên/tác giả/mã, lọc theo thể loại, **Import/Export CSV** (UTF-8, mở được bằng Excel).
- **Bán hàng (POS)**: chọn sách → giỏ hàng → chọn khách → thanh toán → xem/lưu hóa đơn `.txt`.
- **Thể loại, Khách hàng, Nhân viên**: CRUD đầy đủ.
- **Thống kê** (ADMIN): doanh thu theo ngày, sách bán chạy, lịch sử hóa đơn, sách sắp hết hàng.

## Quy tắc nghiệp vụ (BUS)
- Giá bán > 0, tồn kho ≥ 0, mã sách không trùng.
- Kiểm tra tồn kho trước khi bán; thanh toán chạy trong **một giao dịch** (hóa đơn + chi tiết + trừ kho + cập nhật điểm), lỗi thì rollback toàn bộ.
- Điểm tích lũy: mỗi 10.000 đ thanh toán = 1 điểm; 1 điểm = giảm 1.000 đ, tối đa 50% giá trị hóa đơn (hằng số trong `InvoiceBUS`).
- Không xóa được sách/nhân viên đã phát sinh hóa đơn (nên khóa tài khoản thay vì xóa).

## Định dạng file CSV nhập sách
`Tên sách, Tác giả, Mã thể loại, Giá, Số lượng, Nhà xuất bản` (dòng tiêu đề là tùy chọn; mã sách được tự sinh).

## Cấu trúc
```
src/main/java/com/bookstore/
├── Main.java
├── config/MySQLConnect.java
├── model/  Book, Category, Customer, Employee, Invoice, InvoiceDetail
├── dao/    BookDAO, CategoryDAO, CustomerDAO, EmployeeDAO, InvoiceDAO, InvoiceDetailDAO
├── bus/    BookBUS, CategoryBUS, CustomerBUS, EmployeeBUS, InvoiceBUS
├── gui/    LoginFrame, MainFrame, QuanLySachGUI, QuanLyBanHangGUI, QuanLyTheLoaiGUI,
│           QuanLyKhachHangGUI, QuanLyNhanVienGUI, ThongKeGUI, CrudPanel, UIUtil
└── util/   AppException, CsvUtil, IdUtil, PasswordUtil
database/bookstore.sql
```
"# PMQLnhasach" 
