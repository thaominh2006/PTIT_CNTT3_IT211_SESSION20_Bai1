-- Xóa dữ liệu cũ
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE tokens;
TRUNCATE TABLE employee_roles;
TRUNCATE TABLE employees;
TRUNCATE TABLE roles;
SET FOREIGN_KEY_CHECKS = 1;

-- Chèn roles
INSERT INTO roles (id, name, description) VALUES
                                              (1, 'ROLE_ADMIN', 'Administrator'),
                                              (2, 'ROLE_MANAGER', 'Manager'),
                                              (3, 'ROLE_EMPLOYEE', 'Employee');

-- Chèn employees (password: 123456 đã được mã hóa)
-- Nếu muốn dùng mật khẩu '123456', hash là: $2a$10$YourHashHere
INSERT INTO employees (id, username, password, full_name, email, is_active, created_at) VALUES
                                                                                            (1, 'admin', '$2a$10$N.Zu9xGkfLJFxZbqWVcFg.pWX.vRqYQ8qHqVvYvVqKqKqKqKqKqK', 'Administrator', 'admin@system.com', true, NOW()),
                                                                                            (2, 'manager', '$2a$10$N.Zu9xGkfLJFxZbqWVcFg.pWX.vRqYQ8qHqVvYvVqKqKqKqKqKqK', 'Manager User', 'manager@system.com', true, NOW()),
                                                                                            (3, 'user', '$2a$10$N.Zu9xGkfLJFxZbqWVcFg.pWX.vRqYQ8qHqVvYvVqKqKqKqKqKqK', 'Normal User', 'user@system.com', true, NOW());

-- Gán roles
INSERT INTO employee_roles (employee_id, role_id) VALUES
                                                      (1, 1), (1, 2), (1, 3),
                                                      (2, 2), (2, 3),
                                                      (3, 3);