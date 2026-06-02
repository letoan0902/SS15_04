# Phân tích

## Vai trò của UserDetailsService và PasswordEncoder

UserDetailsService là lớp trung gian giúp Spring Security lấy thông tin người dùng từ database. Khi người dùng đăng nhập, Spring gọi `loadUserByUsername`, sau đó service truy vấn bảng `users` để lấy `username`, mật khẩu đã hash và danh sách vai trò.

PasswordEncoder chịu trách nhiệm mã hóa mật khẩu khi lưu và so khớp mật khẩu khi đăng nhập. Spring Security không so sánh mật khẩu nhập vào trực tiếp với hash trong database, mà dùng `matches(rawPassword, encodedPassword)`.

## Vì sao không dùng plain text hoặc NoOpPasswordEncoder

Lưu mật khẩu plain text hoặc dùng NoOpPasswordEncoder rất nguy hiểm vì nếu database, file backup, log, tài khoản quản trị hoặc cấu hình bị lộ thì toàn bộ mật khẩu có thể bị đọc ngay lập tức. Bảo vệ mạng chỉ giảm khả năng truy cập trái phép, nhưng không loại bỏ rủi ro từ SQL injection, lỗi phân quyền, nhân sự nội bộ, rò rỉ backup hoặc máy chủ bị chiếm quyền. Người dùng còn có thể dùng lại mật khẩu ở nhiều hệ thống khác, nên thiệt hại sẽ lan rộng.

BCryptPasswordEncoder được khuyến nghị vì BCrypt là thuật toán hash một chiều, tự sinh salt cho từng mật khẩu và có cost factor để làm chậm quá trình dò mật khẩu. Khi phần cứng mạnh hơn, có thể tăng cost factor để giữ mức bảo vệ phù hợp.

## Kiến trúc đề xuất

```mermaid
graph TD
    A[Client gửi username và password] --> B[Spring Security Filter Chain]
    B --> C[AuthenticationManager]
    C --> D[DaoAuthenticationProvider]
    D --> E[CustomUserDetailsService]
    E --> F[UserRepository]
    F --> G[(Bảng users trong database)]
    G --> F
    F --> E
    E --> H[UserDetails gồm username, password hash, roles]
    H --> D
    D --> I[BCryptPasswordEncoder.matches]
    I --> J{Mật khẩu hợp lệ}
    J -->|Có| K[Tạo Authentication và lưu vào SecurityContext]
    J -->|Không| L[Từ chối đăng nhập]
```
