-- =====================================================
-- CSDL phần mềm Quản lý nhà sách 
-- Chạy: mysql -u root -p < database/bookstore.sql
-- =====================================================
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS bookstore CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bookstore;

DROP TABLE IF EXISTS invoice_details;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS employees;

CREATE TABLE categories (
    category_id   VARCHAR(10)  PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE books (
    book_id     VARCHAR(10)   PRIMARY KEY,
    title       VARCHAR(200)  NOT NULL,
    author      VARCHAR(100),
    category_id VARCHAR(10),
    price       DECIMAL(12,0) NOT NULL CHECK (price > 0),
    quantity    INT           NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    publisher   VARCHAR(100),
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL
);

CREATE TABLE customers (
    customer_id VARCHAR(10)  PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    phone       VARCHAR(15)  UNIQUE,
    points      INT          NOT NULL DEFAULT 0 CHECK (points >= 0)
);

CREATE TABLE employees (
    employee_id VARCHAR(10)  PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    role        VARCHAR(10)  NOT NULL DEFAULT 'STAFF',   -- ADMIN | STAFF
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(64)  NOT NULL,                   -- SHA-256 (hex)
    status      TINYINT      NOT NULL DEFAULT 1          -- 1: hoạt động, 0: khóa
);

CREATE TABLE invoices (
    invoice_id  VARCHAR(20)   PRIMARY KEY,
    employee_id VARCHAR(10)   NOT NULL,
    customer_id VARCHAR(10)   NULL,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    discount    DECIMAL(12,0) NOT NULL DEFAULT 0,
    total       DECIMAL(12,0) NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE SET NULL
);

CREATE TABLE invoice_details (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id VARCHAR(20)   NOT NULL,
    book_id    VARCHAR(10)   NOT NULL,
    quantity   INT           NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(12,0) NOT NULL,
    FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id) ON DELETE CASCADE,
    FOREIGN KEY (book_id)    REFERENCES books(book_id)
);

-- ---------------- Dữ liệu mẫu ----------------
-- Tài khoản: admin / admin123  và  staff / staff123
INSERT INTO employees VALUES
('NV001', 'Quản trị viên', 'ADMIN', 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 1),
('NV002', 'Nhân viên bán hàng', 'STAFF', 'staff', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6', 1);

INSERT INTO categories VALUES
('TL001', 'Văn học'), ('TL002', 'Kinh tế'), ('TL003', 'Thiếu nhi'),
('TL004', 'Kỹ năng sống'), ('TL005', 'Công nghệ thông tin'), ('TL006', 'Ngoại ngữ');

INSERT INTO books VALUES
('S001', 'Dế Mèn phiêu lưu ký', 'Tô Hoài', 'TL003', 45000, 50, 'NXB Kim Đồng'),
('S002', 'Nhà giả kim', 'Paulo Coelho', 'TL001', 79000, 40, 'NXB Hội Nhà Văn'),
('S003', 'Đắc nhân tâm', 'Dale Carnegie', 'TL004', 86000, 60, 'NXB Tổng hợp TP.HCM'),
('S004', 'Cha giàu cha nghèo', 'Robert Kiyosaki', 'TL002', 98000, 35, 'NXB Trẻ'),
('S005', 'Clean Code', 'Robert C. Martin', 'TL005', 350000, 15, 'NXB Prentice Hall'),
('S006', 'Lập trình Java cơ bản', 'Nguyễn Văn A', 'TL005', 120000, 25, 'NXB Giáo dục'),
('S007', 'Tiếng Anh giao tiếp', 'Lê Thị B', 'TL006', 95000, 8, 'NXB Giáo dục'),
('S008', 'Tôi thấy hoa vàng trên cỏ xanh', 'Nguyễn Nhật Ánh', 'TL001', 125000, 70, 'NXB Trẻ'),
('S009', 'Sapiens: Lược sử loài người', 'Yuval Noah Harari', 'TL002', 189000, 20, 'NXB Tri Thức'),
('S010', 'Doraemon tập 1', 'Fujiko F. Fujio', 'TL003', 22000, 100, 'NXB Kim Đồng');

INSERT INTO customers VALUES
('KH001', 'Nguyễn Văn An', '0901234567', 20),
('KH002', 'Trần Thị Bình', '0912345678', 5),
('KH003', 'Lê Hoàng Cường', '0987654321', 0);
