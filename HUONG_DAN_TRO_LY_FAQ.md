# Trợ lý thông tin trong Sổ bài tập

Trợ lý chạy ngay trong ứng dụng bằng Java và SQLite, không gọi API AI. Nút hình robot tròn xuất hiện ở khu vực quản trị viên, giáo viên và sinh viên. Chạm để mở, kéo để đổi vị trí; vị trí được nhớ trên thiết bị.

Ảnh giao diện thử trên máy ảo: `Docs/Anh_chatbot_faq.png`.

## Phạm vi trả lời

- Quản trị viên: số tài khoản, số lớp đang hoạt động và cách cấp tài khoản, xếp lớp, đổi giáo viên, lưu trữ lớp.
- Giáo viên: số lớp đang phụ trách, số bài nộp chờ chấm và cách giao bài, nhập CSV, chấm bài.
- Sinh viên: lớp đang tham gia, bài giáo viên giao và việc cá nhân sắp đến hạn trong 7 ngày, số bài đã nộp và cách nộp bài, làm lại trắc nghiệm, thêm việc cá nhân.
- Cả ba vai trò: thông tin chung về trợ lý; giáo viên và sinh viên được hướng dẫn dùng chức năng quên mật khẩu.

Câu hỏi gợi ý và câu trả lời hướng dẫn được viết sẵn trong `TroLyFaq.java`. Câu hỏi nhập tay chỉ được trả lời nếu khớp nhóm thông tin đã duyệt. Câu hỏi yêu cầu giải bài, cho đáp án, viết hộ hoặc gian lận nhận câu từ chối cố định. Trợ lý không đọc yêu cầu bài tập, câu hỏi trắc nghiệm hay đáp án đúng để tạo câu trả lời.

## Dữ liệu và giới hạn

Các số liệu được truy vấn từ SQLite theo vai trò và tài khoản đang đăng nhập. Nội dung FAQ giống nhau trên các thiết bị dùng cùng phiên bản APK; dữ liệu lớp, bài tập và lịch sử trò chuyện không tự đồng bộ giữa thiết bị. Lịch sử chat chỉ tồn tại trong phiên màn hình đang mở.
