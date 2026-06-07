# BÁO CÁO TÍCH HỢP - Module Xác thực JWT
## Hệ thống Quản lý Nhân sự (Employee Management System)

## 1. Phân tích sự khác biệt cốt lõi giữa Access Token và Refresh Token

### 1.1. Mục đích
- **Access Token:** Xác thực request đến API, gửi kèm mọi request authenticated, chứa username, roles, employeeId
- **Refresh Token:** Cấp mới Access Token khi hết hạn, chỉ dùng cho endpoint `/refresh`, chứa username, employeeId

### 1.2. Vòng đời
- **Access Token:** Ngắn (15 phút) → Giảm thiểu rủi ro khi bị lộ
- **Refresh Token:** Dài (7 ngày) → Giảm số lần user phải đăng nhập

### 1.3. Phương án lưu trữ an toàn phía Client
- **Access Token:** Lưu trong Memory RAM hoặc Session Storage, không lưu trong Local Storage vì dễ bị XSS
- **Refresh Token:** Lưu trong HTTP-Only Cookie, không thể truy cập bằng JavaScript, an toàn với XSS

## 2. Rủi ro khi bị lộ token và cách phòng ngự

### 2.1. Rủi ro khi bị lộ Access Token
**Tác động:** Attacker có thể gọi API thay mặt user trong 15 phút, truy cập dữ liệu nhạy cảm.
**Cách phòng ngự:** Mỗi request đều kiểm tra database xem token có bị revoked không. Khi logout, cập nhật ngay revoked=true nên token không còn giá trị dù chưa hết hạn.

### 2.2. Rủi ro khi bị lộ Refresh Token
**Tác động:** Attacker có thể tạo Access Token mới trong 7 ngày, duy trì truy cập trái phép.
**Cách phòng ngự:** Kiểm tra token trong database trước khi refresh, thu hồi toàn bộ token khi logout hoặc phát hiện bất thường.

### 2.3. Cách thiết kế database với cờ revoked giúp phòng ngự
```sql
CREATE TABLE tokens (
    id BIGINT PRIMARY KEY,
    token_value TEXT NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,  -- Cờ thu hồi
    expired BOOLEAN DEFAULT FALSE,  -- Cờ hết hạn
    employee_id BIGINT
);