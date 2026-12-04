# Cấu hình quên mật khẩu qua Gmail

Ứng dụng gửi mã xác nhận từ `minhhvcb@gmail.com` cho tài khoản giáo viên hoặc sinh viên đang hoạt động. Mã có hiệu lực 10 phút và được thử tối đa 5 lần.

1. Trong tài khoản Google của hộp thư gửi, bật Xác minh 2 bước và tạo **Mật khẩu ứng dụng (App Password)**.
2. Mở `local.properties` ở thư mục gốc dự án và thêm một dòng: `gmailAppPassword=MAT_KHAU_UNG_DUNG_16_KY_TU`. Dùng mật khẩu ứng dụng của `minhhvcb@gmail.com`, không dùng mật khẩu đăng nhập Gmail thông thường. Tệp này đã nằm trong `.gitignore`.
3. Đồng bộ Gradle, build và cài lại APK. Mã xác nhận sẽ được gửi tự động khi người dùng chọn **Quên mật khẩu?** ở màn hình đăng nhập.

Không chép mật khẩu ứng dụng vào `EmailConfig.java`, tài liệu hoặc Git. Bản demo dùng SQLite trên một thiết bị nên tài khoản cần tồn tại trên chính thiết bị thực hiện đặt lại mật khẩu. Với ứng dụng phát hành cho nhiều người, chức năng gửi thư cần chuyển sang máy chủ để giữ bí mật hộp thư.
