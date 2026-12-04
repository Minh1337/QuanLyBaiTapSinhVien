# Tiến độ ứng dụng quản lý bài tập sinh viên

## Báo cáo cuối kỳ cập nhật (04/12/2026)

- Đã cập nhật trực tiếp `BaoCao/Bao_cao.docx` theo bố cục mẫu cuối kỳ do người dùng cung cấp. Bản Word 20 trang gồm phần mở đầu, bốn chương, tài liệu tham khảo và phụ lục; có từ điển chi tiết 8 bảng SQLite, năm hình/sơ đồ, 20 ca kiểm thử, kịch bản demo và phân công 6 phần.
- Nội dung phản ánh đúng mã ở worktree này: ứng dụng 1.2, SQLite 8, bài trắc nghiệm CSV còn cho sửa đáp án trước hạn hoặc khi giáo viên yêu cầu nộp lại; chưa có giới hạn số lượt hay bảng lịch sử lượt làm. Không lấy chức năng quên mật khẩu/chatbot từ thư mục dự án khác gán vào bản này.
- Đã chạy `:app:assembleDebug` và `:app:testDebugUnitTest` thành công sau khi đặt `ANDROID_HOME`. `:app:lintDebug` chưa đạt: 5 lỗi và 76 cảnh báo. Chưa xác nhận giao diện trắc nghiệm và migration 7→8 trên thiết bị trong lần rà soát này.
- Đã kết xuất Word ra PDF nội bộ để xem đủ 20 trang và kiểm tra không tràn lề. Mẫu báo cáo gốc ở Downloads không bị thay đổi. Trang bìa vẫn để trống tên trường, giảng viên, họ tên và mã số 6 thành viên để nhóm điền đúng thông tin.

## Yêu cầu đã thống nhất

- Ứng dụng Android dùng Java và XML, tông hồng và tím theo thiết kế Figma.
- Có ba quyền: `ADMIN`, `TEACHER`, `STUDENT`. Đăng nhập đọc vai trò từ cơ sở dữ liệu rồi mở đúng khu vực.
- Không có đăng ký công khai. Quản trị viên cấp tài khoản giáo viên và sinh viên.
- Quản trị viên quản lý tài khoản, lớp học phần, giáo viên phụ trách và thành viên; lớp đã dùng được lưu trữ để giữ lịch sử.
- Giáo viên quản lý lớp được phân công, giao/sửa/thu hồi bài, xem tiến độ, chấm điểm và phản hồi bài nộp.
- Sinh viên xem bài giáo viên giao, nộp câu trả lời hoặc tệp, xem điểm/nhận xét; đồng thời tự quản lý việc cá nhân, lịch tuần, thống kê và dữ liệu CSV của chính mình.
- Ưu tiên tên biến, hàm, lớp và chú thích bằng tiếng Việt; chỉ giữ chú thích khi giúp giải thích phần cần thiết.
- Đây là đồ án học tập, chỉ cần demo đủ ba vai trò trên một thiết bị. Ưu tiên kiến thức đã học; SQLite là phần mở rộng tối thiểu để lưu tài khoản, lớp và bài nộp.

## Ràng buộc kiến thức môn học

Đã đọc `So_tay_on_tap_lap_trinh_di_dong_4_tai_lieu.docx` tại `C:\Users\Admin\Desktop\Project\Web_TT\Music\`.

Kiến thức sổ tay tập trung vào Activity, XML layout, View, EditText, kiểm tra dữ liệu, Toast, ListView/Adapter, ArrayList, CRUD, tìm kiếm/sắp xếp, Menu và Intent. Sổ tay ghi rõ SQLite hoặc Room, lưu trạng thái, API/HTTP, bảo mật và kiến trúc ứng dụng chưa được dạy sâu. Vì vậy chỉ dùng SQLite ở mức cần thiết cho tài khoản, lớp và bài nộp; các màn hình và luồng thao tác tiếp tục theo ví dụ Java/XML căn bản trong môn. Không yêu cầu máy chủ, Firebase hay kiến trúc phức tạp để hoàn thành đồ án.

## Trạng thái mã nguồn lúc lưu

- Cập nhật ngày 04/12/2026 trên nhánh `codex/promote-student-app-to-master`: bổ sung bài trắc nghiệm nhập từ CSV, tăng `versionName` lên 1.2, `versionCode` lên 3 và SQLite từ phiên bản 7 lên 8. Bài tập cũ tự nhận loại `TU_LUAN`; migration thêm cột và bảng mới, không xóa bảng cũ.
- Giáo viên chọn loại bài “Tự luận” hoặc “Trắc nghiệm từ CSV”. File dùng UTF-8, dấu `;`, tiêu đề `CauHoi;A;B;C;D;DapAn`; mỗi câu có 4 phương án và một đáp án đúng. Ứng dụng kiểm tra dòng sai, hiện số câu và cho xem trước trước khi lưu. Có file ví dụ `Mau_cau_hoi_trac_nghiem.csv`.
- Câu hỏi được lưu trong `cau_hoi_trac_nghiem`; lựa chọn của sinh viên gắn với `bai_nop` qua `dap_an_trac_nghiem`. Sinh viên chọn đáp án cho tất cả câu, nộp và được chấm tự động trên thang 10. Được sửa câu trả lời trước hạn hoặc khi giáo viên yêu cầu nộp lại. Giáo viên xem câu trả lời từng người và đáp án đúng; chỉ thay câu hỏi khi chưa có bài nộp.
- README và prompt dự án đã cập nhật. `:app:assembleDebug` thành công ngày 04/12/2026; APK debug được tạo tại `app/build/outputs/apk/debug/app-debug.apk`. Chưa chạy luồng giao diện và nhập CSV trên điện thoại; chưa xác nhận migration trực tiếp từ CSDL phiên bản 7 trên thiết bị.
- Tài liệu Word cục bộ `BaoCao/Bao_cao.docx` đã có sẵn và không được sửa trong đợt này.

- Bản mã nguồn nền được hoàn thiện trên nhánh `feature/homepage-branding-and-report` và được đưa lên nhánh mặc định `master`.
- Bản hoàn thiện trên nhánh tính năng dùng SQLite phiên bản 3. Khi đưa lên `master`, đã nâng lên phiên bản 7 để tương thích với CSDL phiên bản 6 của bản cũ: giữ tài khoản và các bảng legacy, thêm cột thông tin tài khoản cùng các bảng mới; lớp/môn theo cấu trúc cũ cần được tạo và xếp lại trong giao diện mới.
- `HomeActivity.java` có màn hình theo quyền quản trị viên, giáo viên, sinh viên; danh sách dùng `ListView` và `ArrayAdapter`. Sinh viên có tìm kiếm, lọc trạng thái, sắp xếp, lịch tuần, thống kê và chia sẻ dữ liệu CSV.
- Luồng đăng ký công khai đã được gỡ khỏi `WelcomeActivity`, `LoginActivity` và `AndroidManifest.xml`; `RegisterActivity.java` cùng các layout đăng ký đã xóa. Chỉ tài khoản quản trị viên tạo tài khoản mới.
- Bản trên nhánh tính năng đã biên dịch APK debug bằng JDK 21 giải nén tạm trong `C:\Users\Admin\AppData\Local\Temp\codex-jdk21`; `:app:assembleDebug` thành công. Bản đưa lên `master` đã tăng `versionCode` lên 2, `versionName` lên 1.1 và thêm migration SQLite phiên bản 7; chưa chạy lại build sau các thay đổi này. Máy chưa cấu hình `JAVA_HOME` cố định.
- Theo cơ chế CST người dùng mô tả (không yêu cầu đăng nhập hệ thống CST): quản trị viên cấp tài khoản, tạo lớp, chọn giáo viên và xếp sinh viên. Đã làm rõ lối vào “Xếp lớp / quản lý lớp”, hướng dẫn ngay trên màn hình lớp, cho phép chạm trạng thái chưa có lớp để tạo lớp, đổi nút thành “Xếp sinh viên” và sau khi tạo lớp chuyển về danh sách lớp.
- Sửa lỗi chạm vào thẻ lớp không mở chi tiết: bỏ `clickable` và `focusable` khỏi hàng con của `ListView` để sự kiện được xử lý bởi `OnItemClickListener` của danh sách. Cần chạy lại ứng dụng để xác nhận trên điện thoại.
- Xếp sinh viên hỗ trợ chọn nhiều người bằng danh sách checkbox, đếm số đã chọn, chọn/bỏ chọn tất cả và thêm vào lớp bằng một thao tác. Danh sách chỉ gồm sinh viên đang hoạt động chưa thuộc lớp; kết quả hiển thị số người thêm thành công.
- Đã gỡ nút và hàm tạo 60 tài khoản mẫu theo yêu cầu mới. Quản trị viên cấp từng tài khoản qua biểu mẫu; dữ liệu tài khoản từng được tạo trên thiết bị vẫn được giữ nguyên.
- Trong bản hoàn thiện trên nhánh tính năng, cơ sở dữ liệu nâng lên phiên bản 3, thêm URI và tên tệp hướng dẫn cho bài tập cùng migration giữ dữ liệu cũ. Giáo viên có thể chọn/đổi/gỡ tệp khi giao hoặc sửa bài; giáo viên và sinh viên mở được tệp ở trang chi tiết. Sinh viên được sửa bài nộp của mình trước hạn hoặc khi giáo viên yêu cầu nộp lại; đề bài và hạn nộp vẫn chỉ đọc.
- Trang chi tiết bài giáo viên giao hiển thị hạn, yêu cầu, tệp hướng dẫn, tình trạng nộp, điểm/nhận xét, thời gian còn lại và bài làm/tệp đã nộp. Trước khi nộp chỉ có nút cuối trang “Nộp bài”; nút mở biểu mẫu nhập nội dung hoặc đính kèm tệp. Sau khi lưu, trang chi tiết cập nhật thông tin và đổi nút thành “Sửa bài tập” khi còn trong hạn hoặc giáo viên yêu cầu nộp lại. Hủy biểu mẫu giữ nguyên bài nộp đã lưu; nộp lại cập nhật bài làm mới.
- Đợt rà soát: đã kiểm tra điều kiện sửa bài ở SQLite ngay khi lưu, chặn tài khoản sinh viên/giáo viên không còn hoạt động, gộp xếp nhiều sinh viên trong một giao dịch, sửa thống kê chỉ đếm bài đang hoạt động, không tính bài chờ nộp lại vào tiến độ, sửa nhãn `ACTIVE`, che mật khẩu cấp tài khoản, giữ biểu mẫu khi nhập thiếu và sửa nút Back sau đăng nhập. Đã chia cột CSV thành “Điểm” và “Ưu tiên”.
- Trên máy ảo Pixel 7a đã kiểm tra đăng nhập đủ ba quyền; quản trị viên tạo thủ công một giáo viên/một sinh viên, tạo lớp và xếp sinh viên; giáo viên giao bài; sinh viên nộp rồi sửa nội dung; giáo viên xem bài và yêu cầu nộp lại; tỷ lệ tiến độ về 0/1; giáo viên chọn tệp hướng dẫn qua DocumentsUI và lưu lại. Đã sửa khoảng cách với thanh trạng thái Android, xác nhận nút Đăng xuất hoạt động sau sửa.
- `PROMPT_DU_AN.md` đã đồng bộ lại với yêu cầu mới: chỉ quản trị viên cấp tài khoản, giáo viên giao/chấm bài, sinh viên nộp/sửa bài; tính năng chưa làm được ghi riêng.
- Dữ liệu hiện lưu trong SQLite cục bộ trên một thiết bị. Chưa có máy chủ/API để đồng bộ giữa điện thoại của giáo viên và sinh viên.
- Lịch tuần lấy hạn nộp trực tiếp từ cơ sở dữ liệu nên tự phản ánh khi giáo viên sửa hạn hoặc thu hồi bài; thông báo đẩy của Android chưa triển khai.
- Các tệp chưa được Git theo dõi như `.idea/deviceManager.xml`, `.slide-build/`, `BaoCao/Bao_cao_tien_do_tuan_10.pptx`, `Docs/Bao_cao_tien_do_tuan_10.pptx` là dữ liệu cục bộ có sẵn, cần giữ nguyên và không đưa vào commit nếu không được yêu cầu.

## Việc cần làm tiếp

1. Cài APK mới trên thiết bị có SQLite phiên bản 7 để kiểm tra migration lên phiên bản 8 và xác nhận tài khoản/lớp/bài cũ còn nguyên.
2. Thử tạo bài trắc nghiệm từ file mẫu và CSV tự soạn; kiểm tra báo lỗi theo dòng, xem trước, nộp bài, tự chấm, sửa trước hạn và xem chi tiết đáp án ở quyền giáo viên.
3. Rà các trường hợp chưa thử trên thiết bị: nộp bài kèm tệp sinh viên, nộp trễ, chấm điểm 0, sửa bài sau hạn khi giáo viên yêu cầu nộp lại, khóa tài khoản và đổi giáo viên.
4. Kiểm tra nâng cấp từ cơ sở dữ liệu phiên bản 1, trùng mã lớp/thành viên và bảo vệ quản trị viên duy nhất.

## Giới hạn của bản demo, không phải việc bắt buộc

- SQLite chỉ chia sẻ dữ liệu trong cùng một bản cài ứng dụng; demo đổi tài khoản trên một thiết bị. Đồng bộ nhiều điện thoại bằng máy chủ/API hoặc Firebase là ý tưởng mở rộng.
- Mật khẩu đơn giản chỉ phù hợp dữ liệu demo. Bảo mật cho hệ thống dùng thật nằm ngoài phạm vi môn học hiện tại.
- CSV hiện chia sẻ nội dung dạng văn bản qua Intent. Checklist, thông báo nhắc hạn, lọc riêng theo lớp/môn và thống kê chi tiết theo tuần/môn chưa hoàn thiện; chỉ làm thêm nếu giảng viên yêu cầu.
