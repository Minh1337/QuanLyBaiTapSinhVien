from pathlib import Path
from PIL import Image
from docx import Document
from docx.enum.table import WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Inches, Pt, RGBColor


GOC = Path(__file__).resolve().parents[1]
DAU_RA = GOC / "BaoCao" / "Bao_cao_ra_soat_So_bai_tap_2026-12-04.docx"
ANH_QUAN_TRI = GOC / "Docs" / "Anh_quan_tri_tong_quan.png"
ANH_TRO_LY = GOC / "Docs" / "Anh_chatbot_faq.png"
MAU_TIM = "603374"
MAU_HONG = "F7DFED"
MAU_CHU = "38243D"
MAU_VIEN = "D9D9D9"


def mau_o(o, mau):
    tc_pr = o._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), mau)
    tc_pr.append(shd)


def vien_bang(bang):
    tbl_pr = bang._tbl.tblPr
    borders = OxmlElement("w:tblBorders")
    for ten in ("top", "left", "bottom", "right", "insideH", "insideV"):
        canh = OxmlElement("w:" + ten)
        canh.set(qn("w:val"), "single")
        canh.set(qn("w:sz"), "5")
        canh.set(qn("w:color"), MAU_VIEN)
        borders.append(canh)
    tbl_pr.append(borders)


def tao_bang(tieu_de, dong, rong=None):
    bang = tai_lieu.add_table(rows=1, cols=len(tieu_de))
    bang.autofit = False
    if rong:
        he_so = min(1, 16.2 / sum(rong))
        rong = [do_rong * he_so for do_rong in rong]
        for cot, do_rong in zip(bang.columns, rong):
            cot.width = Cm(do_rong)
    vien_bang(bang)
    for i, ten in enumerate(tieu_de):
        o = bang.rows[0].cells[i]
        if rong:
            o.width = Cm(rong[i])
        o.text = ten
        mau_o(o, MAU_TIM)
        o.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
        for run in o.paragraphs[0].runs:
            run.font.bold = True
            run.font.color.rgb = RGBColor(255, 255, 255)
            run.font.size = Pt(9)
    bang.rows[0]._tr.get_or_add_trPr().append(OxmlElement("w:tblHeader"))
    for j, du_lieu in enumerate(dong):
        cells = bang.add_row().cells
        for i, gia_tri in enumerate(du_lieu):
            if rong:
                cells[i].width = Cm(rong[i])
            cells[i].text = str(gia_tri)
            cells[i].vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            if j % 2 == 1:
                mau_o(cells[i], "FCF7FA")
            for p in cells[i].paragraphs:
                p.paragraph_format.space_after = Pt(1)
                for run in p.runs:
                    run.font.size = Pt(8.7)
                    run.font.color.rgb = RGBColor.from_string(MAU_CHU)
        bang.rows[-1]._tr.get_or_add_trPr().append(OxmlElement("w:cantSplit"))
    tai_lieu.add_paragraph().paragraph_format.space_after = Pt(1)
    return bang


def doan(noi_dung="", dam=False):
    p = tai_lieu.add_paragraph()
    p.paragraph_format.space_after = Pt(6)
    run = p.add_run(noi_dung)
    run.bold = dam
    return p


def gach(noi_dung):
    p = tai_lieu.add_paragraph(style="List Bullet")
    p.add_run(noi_dung)
    p.paragraph_format.space_after = Pt(3)
    return p


def muc(noi_dung, cap=1):
    p = tai_lieu.add_heading(noi_dung, level=cap)
    p.paragraph_format.keep_with_next = True
    return p


def chu_thich(noi_dung):
    p = tai_lieu.add_paragraph(noi_dung)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    for run in p.runs:
        run.font.italic = True
        run.font.size = Pt(8.5)
    p.paragraph_format.space_after = Pt(8)


def trang_moi():
    tai_lieu.add_page_break()


tai_lieu = Document()
section = tai_lieu.sections[0]
section.page_width = Cm(21)
section.page_height = Cm(29.7)
section.top_margin = Cm(2)
section.bottom_margin = Cm(1.8)
section.left_margin = Cm(2.2)
section.right_margin = Cm(2.0)
section.header_distance = Cm(0.8)
section.footer_distance = Cm(0.8)

normal = tai_lieu.styles["Normal"]
normal.font.name = "Arial"
normal.font.size = Pt(10)
normal.font.color.rgb = RGBColor.from_string(MAU_CHU)
normal.paragraph_format.line_spacing = 1.13
normal.paragraph_format.space_after = Pt(5)
for ten, size in (("Title", 23), ("Heading 1", 15), ("Heading 2", 11.5)):
    style = tai_lieu.styles[ten]
    style.font.name = "Arial"
    style.font.size = Pt(size)
    style.font.bold = True
    style.font.color.rgb = RGBColor.from_string("000000" if ten == "Title" else MAU_TIM)
    style.paragraph_format.space_before = Pt(14 if ten != "Title" else 0)
    style.paragraph_format.space_after = Pt(7)
    style.paragraph_format.keep_with_next = True

header = section.header.paragraphs[0]
header.alignment = WD_ALIGN_PARAGRAPH.RIGHT
header.add_run("SỔ BÀI TẬP  |  BÁO CÁO RÀ SOÁT").font.color.rgb = RGBColor.from_string(MAU_TIM)
footer = section.footer.paragraphs[0]
footer.alignment = WD_ALIGN_PARAGRAPH.RIGHT
footer.add_run("04/12/2026  •  Trang ")
page = OxmlElement("w:fldSimple")
page.set(qn("w:instr"), "PAGE")
footer._p.append(page)


# Trang bìa
p = tai_lieu.add_paragraph()
p.paragraph_format.space_before = Pt(80)
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run("SỔ BÀI TẬP").font.size = Pt(16)
p = tai_lieu.add_paragraph(style="Title")
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run("Báo cáo rà soát và cập nhật dự án ứng dụng quản lý bài tập sinh viên")
p = tai_lieu.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run("Android Java XML SQLite  |  Phiên bản 1.4  |  CSDL phiên bản 6").font.color.rgb = RGBColor.from_string(MAU_TIM)
p = tai_lieu.add_paragraph()
p.paragraph_format.space_before = Pt(110)
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run("Nhóm thực hiện: 6 thành viên\nNgày rà soát: 04 tháng 12 năm 2026\nPhạm vi: mã nguồn, bản APK debug và dữ liệu thử trên máy ảo")
trang_moi()

muc("1 Tóm tắt kết quả")
doan("Dự án hiện có ba khu vực theo vai trò quản trị viên, giáo viên và sinh viên. Quản trị viên cấp tài khoản và xếp lớp; giáo viên giao, theo dõi và chấm bài; sinh viên nộp bài, làm trắc nghiệm và quản lý việc cá nhân. Bản 1.4 bổ sung trợ lý FAQ cục bộ; CSDL SQLite ở phiên bản 6.")
doan("Rà soát ngày 04/12/2026 xác nhận APK debug build thành công, Android Lint không có lỗi, một bài kiểm thử mẫu chạy qua. Bản sao CSDL của máy ảo đạt PRAGMA integrity_check = ok và foreign_key_check không phát hiện lỗi. Những kết quả này chưa thay thế kiểm thử đầy đủ các luồng giáo viên, sinh viên, khôi phục mật khẩu và nhập CSV trên nhiều thiết bị.")
doan("Kết luận sử dụng: ứng dụng phù hợp trình bày như đồ án học tập và demo trên một thiết bị. Dữ liệu chưa đồng bộ giữa điện thoại; mật khẩu tài khoản và thông tin gửi mail hiện chưa đạt mức bảo mật để phát hành công khai.")

muc("2 Mục tiêu và phạm vi")
gach("Tập trung quản lý bài giáo viên giao và việc cá nhân của sinh viên trong một ứng dụng Android.")
gach("Đăng nhập bằng tài khoản do quản trị viên cấp; điều hướng theo ADMIN, TEACHER hoặc STUDENT.")
gach("Dùng kiến thức Java, XML, Activity, ListView, Intent, SharedPreferences và SQLiteOpenHelper; không có máy chủ đồng bộ.")
gach("Trợ lý chỉ trả lời FAQ đã duyệt và số liệu cục bộ theo quyền; không làm hoặc giải bài tập.")

muc("3 Khảo sát ứng dụng cùng chủ đề")
tao_bang(["Ứng dụng", "Điểm tham khảo", "Áp dụng cho Sổ bài tập"], [
    ("Google Classroom", "Giao bài cho lớp, theo dõi và chấm bài.", "Luồng lớp → bài giao → bài nộp → phản hồi."),
    ("Todoist", "Dự án, ngày và mức ưu tiên cho công việc.", "Việc cá nhân có tên môn, hạn, ưu tiên và lọc."),
    ("Microsoft To Do", "Hạn, lời nhắc và các bước của một việc.", "Gợi ý mở rộng nhắc hạn và checklist; bản hiện tại chưa có thông báo đẩy/checklist."),
], [3.4, 6.1, 7.1])
doan("Khảo sát dựa trên tài liệu chính thức được kiểm tra ngày 04/12/2026. Các sản phẩm trên có nhiều khả năng hơn; nhóm chỉ chọn chức năng vừa sức với phạm vi môn học.")

muc("4 Kiến trúc và công nghệ")
tao_bang(["Thành phần", "Vai trò trong mã nguồn"], [
    ("Activity và XML", "WelcomeActivity, LoginActivity, HomeActivity, QuenMatKhauActivity và TroLyActivity điều khiển các màn hình."),
    ("SQLiteOpenHelper", "DatabaseHelper tạo, nâng cấp và truy vấn QuanLyHocTap.db; bật ràng buộc khóa ngoại."),
    ("SharedPreferences", "SessionManager giữ phiên đăng nhập; nút trợ lý lưu vị trí trên thiết bị."),
    ("Tệp và CSV", "Intent chọn tệp; giáo viên nhập câu hỏi trắc nghiệm từ CSV dấu chấm phẩy; sinh viên chia sẻ nội dung CSV qua Intent."),
    ("Email", "GmailSender gửi mã khôi phục qua SMTP; mật khẩu ứng dụng lấy từ local.properties lúc build."),
], [4.0, 12.6])
doan("Cấu hình hiện tại: minSdk 24, targetSdk 37, versionCode 5, versionName 1.4. Không có API AI hoặc dịch vụ đồng bộ dữ liệu. Tệp local.properties không được đưa vào Git, nhưng App Password được nhúng vào BuildConfig của APK khi build.")

muc("5 Chức năng đã có trong mã")
muc("5.1 Quản trị viên", 2)
gach("Cấp tài khoản giáo viên, sinh viên; khóa hoặc mở tài khoản và đặt lại mật khẩu cho tài khoản không phải quản trị viên.")
gach("Tạo lớp có mã duy nhất, chọn giáo viên phụ trách, thêm nhiều sinh viên trong một thao tác, gỡ thành viên và đổi giáo viên.")
gach("Lưu trữ lớp để giữ lịch sử. Ứng dụng chặn tự khóa quản trị viên và chặn khóa quản trị viên hoạt động cuối cùng.")
muc("5.2 Giáo viên", 2)
gach("Chỉ thấy lớp đang được phân công; tạo bài tự luận có yêu cầu, hạn và tệp hướng dẫn; sửa hạn hoặc thu hồi bài.")
gach("Tạo trắc nghiệm bằng CSV gồm 6 cột CauHoi;A;B;C;D;DapAn; đặt tối đa 1–20 lượt, xem câu hỏi và theo dõi số lượt.")
gach("Xem trạng thái nộp theo sinh viên, điểm và tỷ lệ của bài giao; chấm điểm 0–10, nhận xét hoặc yêu cầu nộp lại.")
muc("5.3 Sinh viên", 2)
gach("Xem lớp tham gia, yêu cầu bài và hạn ở chế độ đọc; nộp tự luận bằng văn bản hoặc tệp. Có thể sửa trước hạn hoặc khi giáo viên yêu cầu nộp lại.")
gach("Làm trắc nghiệm, xem điểm tự động và làm lại nếu còn lượt, còn hạn. Lượt đã nộp được lưu riêng trong lịch sử.")
gach("Thêm, sửa, xóa việc cá nhân; tìm theo tên hoặc môn, lọc theo trạng thái, sắp theo hạn hoặc ưu tiên; xem hạn 7 ngày và thống kê tổng quan.")
gach("Chia sẻ dữ liệu của chính mình ở dạng văn bản CSV qua Intent; hiện chưa tạo tệp CSV độc lập trong bộ nhớ.")
muc("5.4 Chức năng dùng chung", 2)
gach("Chỉ có đăng nhập; không có đăng ký công khai. Giáo viên và sinh viên đang hoạt động có thể xin mã đặt lại mật khẩu qua email.")
gach("Nút robot tròn hồng tím có thể kéo và nhớ vị trí. Trợ lý FAQ gợi ý câu hỏi theo vai trò, đọc số liệu từ SQLite và từ chối yêu cầu giải bài.")

muc("6 Các luồng demo và giao diện")
tao_bang(["Luồng", "Các bước trình diễn"], [
    ("Quản trị", "Đăng nhập → cấp tài khoản → tạo lớp → chọn giáo viên → xếp nhiều sinh viên → mở chi tiết lớp."),
    ("Giáo viên", "Đăng nhập → chọn lớp → giao tự luận hoặc trắc nghiệm CSV → xem tiến độ → chấm hoặc yêu cầu nộp lại."),
    ("Sinh viên", "Đăng nhập → mở bài được giao → nộp văn bản/tệp hoặc làm trắc nghiệm → xem điểm → quản lý việc cá nhân."),
    ("Trợ lý", "Chạm nút nổi → chọn câu hỏi gợi ý → xem số liệu SQLite → thử yêu cầu giải bài để thấy câu từ chối."),
], [3.1, 13.5])
doan("Ảnh dưới đây lấy từ bản chạy trên máy ảo. Ảnh quản trị có dữ liệu mẫu của máy kiểm tra; không đại diện cho toàn bộ dữ liệu dự án.")
bang_anh = tai_lieu.add_table(rows=1, cols=2)
bang_anh.autofit = False
for o in bang_anh.rows[0].cells:
    o.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.TOP
if ANH_QUAN_TRI.exists():
    bang_anh.rows[0].cells[0].paragraphs[0].add_run().add_picture(str(ANH_QUAN_TRI), width=Cm(7.0))
if ANH_TRO_LY.exists():
    anh_crop = Path(r"C:\Users\Admin\AppData\Local\Temp\chatbot_report_crop.png")
    anh = Image.open(ANH_TRO_LY)
    anh.crop((0, 0, anh.width, min(anh.height, 1100))).save(anh_crop)
    bang_anh.rows[0].cells[1].paragraphs[0].add_run().add_picture(str(anh_crop), width=Cm(7.0))
chu_thich("Hình 1. Trang quản trị và Hình 2. Trợ lý FAQ trên máy ảo")

trang_moi()
muc("7 Lược đồ cơ sở dữ liệu SQLite phiên bản 6")
doan("CSDL có 11 bảng nghiệp vụ. tai_khoan là gốc cho vai trò; lop_hoc_phan liên kết giáo viên; thanh_vien_lop nối lớp với sinh viên; bai_tap và bai_nop lưu giao và nộp bài. Trắc nghiệm dùng bảng câu hỏi, bài nộp gần nhất và lịch sử từng lượt. bai_ca_nhan tách khỏi bài giáo viên giao. ma_khoi_phuc lưu mã khôi phục có hạn.")
tao_bang(["Quan hệ", "Ý nghĩa"], [
    ("tai_khoan → lop_hoc_phan", "Một giáo viên phụ trách nhiều lớp; lớp lưu giao_vien_id."),
    ("lop_hoc_phan ↔ tai_khoan", "Nhiều sinh viên thuộc nhiều lớp qua thanh_vien_lop; cặp lớp và sinh viên duy nhất."),
    ("lop_hoc_phan → bai_tap → bai_nop", "Lớp có nhiều bài; mỗi sinh viên tối đa một bản ghi bài nộp gần nhất cho mỗi bài."),
    ("bai_tap → cau_hoi_trac_nghiem", "Một bài trắc nghiệm có nhiều câu hỏi, mỗi câu có A–D và đáp án đúng."),
    ("bai_tap → lan_lam_trac_nghiem → dap_an_lan_lam", "Mỗi lượt nộp lưu thời gian, điểm và lựa chọn của từng câu."),
    ("tai_khoan → bai_ca_nhan / ma_khoi_phuc", "Việc cá nhân thuộc một sinh viên; một tài khoản có tối đa một mã khôi phục đang lưu."),
], [6.6, 10.0])
doan("Các bảng sau ghi đúng tên cột, kiểu và ràng buộc trong câu lệnh CREATE TABLE của DatabaseHelper.java. Chữ PK là khóa chính, FK là khóa ngoại; các giá trị trạng thái chủ yếu được kiểm soát bằng mã Java, chưa có CHECK tại CSDL.")

so_do = [
    ("tai_khoan", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("email", "TEXT UNIQUE NOT NULL; email đăng nhập"),
        ("mat_khau", "TEXT NOT NULL; đang lưu dạng rõ"), ("vai_tro", "TEXT NOT NULL; ADMIN / TEACHER / STUDENT"),
        ("trang_thai", "INTEGER NOT NULL DEFAULT 1; 1 hoạt động, 0 khóa"),
        ("ho_ten", "TEXT NOT NULL DEFAULT ''"), ("ma_so", "TEXT NOT NULL DEFAULT ''; UNIQUE khi khác rỗng"),
    ]),
    ("lop_hoc_phan", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("ma_lop", "TEXT NOT NULL UNIQUE"),
        ("ten_hoc_phan", "TEXT NOT NULL"), ("hoc_ky, nam_hoc", "TEXT NOT NULL DEFAULT ''"),
        ("giao_vien_id", "INTEGER NOT NULL FK → tai_khoan.id"),
        ("trang_thai", "TEXT NOT NULL DEFAULT 'ACTIVE'; có ARCHIVED"),
        ("tao_luc", "INTEGER NOT NULL; mili giây"), ("luu_tru_luc", "INTEGER có thể NULL"),
    ]),
    ("thanh_vien_lop", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("lop_id", "INTEGER NOT NULL FK → lop_hoc_phan.id; ON DELETE CASCADE"),
        ("sinh_vien_id", "INTEGER NOT NULL FK → tai_khoan.id"),
        ("tham_gia_luc", "INTEGER NOT NULL"), ("UNIQUE", "Cặp lop_id + sinh_vien_id không trùng"),
    ]),
    ("bai_tap", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("lop_id", "INTEGER NOT NULL FK → lop_hoc_phan.id"),
        ("tieu_de, yeu_cau", "TEXT NOT NULL"), ("tep_uri, tep_ten", "TEXT NOT NULL DEFAULT ''; tệp giáo viên"),
        ("loai_bai", "TEXT NOT NULL DEFAULT 'TU_LUAN'; hoặc TRAC_NGHIEM"),
        ("so_lan_lam", "INTEGER NOT NULL DEFAULT 1; giới hạn lượt trắc nghiệm"),
        ("han_nop", "INTEGER NOT NULL"), ("nguoi_tao_id", "INTEGER NOT NULL FK → tai_khoan.id"),
        ("tao_luc, cap_nhat_luc", "INTEGER NOT NULL"),
        ("trang_thai", "TEXT NOT NULL DEFAULT 'ACTIVE'; có WITHDRAWN"),
    ]),
    ("bai_nop", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("bai_tap_id", "INTEGER NOT NULL FK → bai_tap.id"),
        ("sinh_vien_id", "INTEGER NOT NULL FK → tai_khoan.id"),
        ("noi_dung, tep_uri, tep_ten", "TEXT NOT NULL DEFAULT ''; nội dung/tệp sinh viên"),
        ("nop_luc", "INTEGER NOT NULL"),
        ("trang_thai", "TEXT NOT NULL DEFAULT 'SUBMITTED'; có LATE, GRADED, RESUBMIT"),
        ("diem", "REAL có thể NULL"), ("nhan_xet", "TEXT NOT NULL DEFAULT ''"),
        ("danh_gia_luc", "INTEGER có thể NULL"),
        ("UNIQUE", "Cặp bai_tap_id + sinh_vien_id; giữ bản nộp gần nhất"),
    ]),
    ("bai_ca_nhan", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("sinh_vien_id", "INTEGER NOT NULL FK → tai_khoan.id"),
        ("ten_mon", "TEXT NOT NULL DEFAULT ''; tên môn là văn bản, không có bảng môn riêng"),
        ("tieu_de", "TEXT NOT NULL"), ("ghi_chu", "TEXT NOT NULL DEFAULT ''"),
        ("han_nop", "INTEGER NOT NULL"), ("uu_tien", "TEXT NOT NULL DEFAULT 'Vừa'"),
        ("trang_thai", "TEXT NOT NULL DEFAULT 'TODO'; có DONE"), ("tao_luc", "INTEGER NOT NULL"),
    ]),
    ("cau_hoi_trac_nghiem", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("bai_tap_id", "INTEGER NOT NULL FK → bai_tap.id; ON DELETE CASCADE"),
        ("noi_dung", "TEXT NOT NULL"), ("lua_chon_a/b/c/d", "Bốn cột TEXT NOT NULL"),
        ("dap_an_dung", "INTEGER NOT NULL; vị trí 0–3"), ("thu_tu", "INTEGER NOT NULL"),
    ]),
    ("dap_an_trac_nghiem", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("bai_nop_id", "INTEGER NOT NULL FK → bai_nop.id; ON DELETE CASCADE"),
        ("cau_hoi_id", "INTEGER NOT NULL FK → cau_hoi_trac_nghiem.id; ON DELETE CASCADE"),
        ("dap_an_chon", "INTEGER NOT NULL; vị trí 0–3"),
        ("UNIQUE", "Cặp bai_nop_id + cau_hoi_id"),
    ]),
    ("lan_lam_trac_nghiem", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("bai_tap_id", "INTEGER NOT NULL FK → bai_tap.id; ON DELETE CASCADE"),
        ("sinh_vien_id", "INTEGER NOT NULL FK → tai_khoan.id"),
        ("lan_thu, nop_luc", "INTEGER NOT NULL"), ("diem", "REAL NOT NULL"),
        ("UNIQUE", "Bộ bai_tap_id + sinh_vien_id + lan_thu"),
    ]),
    ("dap_an_lan_lam", [
        ("id", "INTEGER PK AUTOINCREMENT"), ("lan_lam_id", "INTEGER NOT NULL FK → lan_lam_trac_nghiem.id; ON DELETE CASCADE"),
        ("cau_hoi_id", "INTEGER NOT NULL FK → cau_hoi_trac_nghiem.id"),
        ("dap_an_chon", "INTEGER NOT NULL"), ("UNIQUE", "Cặp lan_lam_id + cau_hoi_id"),
    ]),
    ("ma_khoi_phuc", [
        ("tai_khoan_id", "INTEGER PK FK → tai_khoan.id; ON DELETE CASCADE"),
        ("ma_xac_nhan", "TEXT NOT NULL; mã 6 chữ số"),
        ("het_han", "INTEGER NOT NULL; hết hạn sau 10 phút"),
        ("so_lan_sai", "INTEGER NOT NULL DEFAULT 0; tối đa 5 lần sai"),
    ]),
]

for thu_tu, (ten_bang, cot) in enumerate(so_do, 1):
    muc(f"7.{thu_tu} Bảng {ten_bang}", 2)
    tao_bang(["Cột", "Kiểu và ràng buộc"], cot, [4.5, 12.1])

doan("Chỉ mục bổ sung: idx_account_code (UNIQUE ma_so khác rỗng), idx_class_teacher (giao_vien_id, trang_thai), idx_member_student (sinh_vien_id), idx_assignment_class (lop_id, trang_thai, han_nop), idx_submission_student (sinh_vien_id, bai_tap_id), idx_personal_student (sinh_vien_id, han_nop). onUpgrade thêm các cột cũ còn thiếu và chuyển bài trắc nghiệm đã nộp sang lịch sử khi nâng từ trước phiên bản 5; chưa chạy kiểm thử tự động đầy đủ các đường nâng cấp cũ.")

trang_moi()
muc("8 Kết quả kiểm tra")
tao_bang(["Hạng mục", "Kết quả", "Giới hạn chứng cứ"], [
    ("Biên dịch", "assembleDebug thành công; APK debug 1.4 được tạo.", "Không phải bản phát hành ký chính thức."),
    ("Android Lint", "0 lỗi, 110 cảnh báo sau sửa locale email.", "Cảnh báo gồm tài nguyên chưa dùng, overdraw, autofill và các lưu ý khác."),
    ("Unit test", "testDebugUnitTest thành công: 1 bài mẫu addition_isCorrect.", "Chưa có kiểm thử nghiệp vụ cho phân quyền, CSDL, CSV hoặc khôi phục mật khẩu."),
    ("CSDL máy ảo", "user_version 6; integrity_check = ok; foreign_key_check = 0 lỗi; 11 bảng nghiệp vụ.", "Kiểm tra một bản cài máy ảo, không đại diện mọi máy."),
    ("Giao diện", "Đã mở trang quản trị và trợ lý trên máy ảo. Nút nổi kéo, nhớ vị trí; FAQ trả số liệu cục bộ và từ chối yêu cầu giải bài.", "Luồng giáo viên và sinh viên được thử ở đợt trước; chưa chạy lại toàn bộ trong đợt này."),
    ("Gửi email", "SMTP đã chấp nhận gửi một thư thử về chính hộp thư cấu hình ở đợt trước.", "Chưa xác nhận toàn bộ luồng nhập mã và đổi mật khẩu trong app."),
], [3.2, 7.1, 6.3])
doan("Rà soát mã nguồn xác nhận các điều kiện quyền được kiểm tra tại DatabaseHelper đối với các thao tác ghi chính. Đây là đánh giá tĩnh; cần thêm ca kiểm thử tự động và kiểm thử giao diện để xác nhận mọi đường đi của từng vai trò.")

muc("9 Điểm cần lưu ý và hướng hoàn thiện")
tao_bang(["Mức", "Vấn đề hiện tại", "Hướng xử lý phù hợp"], [
    ("Trước khi chia sẻ APK", "App Password gửi mail được đóng gói vào APK; mật khẩu tài khoản lưu dạng rõ; đáp án trắc nghiệm ở SQLite cùng thiết bị.", "Chỉ dùng dữ liệu demo; không phát hành công khai APK có thông tin gửi mail thật. Muốn dùng thật cần thiết kế lại phần xác thực và gửi mail."),
    ("Giới hạn kiến trúc", "SQLite lưu riêng trên từng điện thoại; giáo viên và sinh viên không tự chia sẻ lớp, bài, bài nộp.", "Demo trên một thiết bị, đổi tài khoản theo vai trò. Đồng bộ qua mạng nằm ngoài phạm vi hiện tại."),
    ("Nghiệp vụ chưa đủ", "Chưa có checklist riêng, thông báo nhắc hạn đẩy, lịch dạng lưới tuần, lọc mọi trường hợp theo lớp/môn.", "Nếu thầy yêu cầu, bổ sung theo thứ tự ưu tiên và cập nhật lại lược đồ."),
    ("Đảm bảo chất lượng", "Một unit test mẫu không kiểm tra nghiệp vụ; nâng cấp CSDL cũ và quên mật khẩu chưa thử đủ.", "Thử các ca: tạo/xếp lớp trùng, đổi giáo viên, nộp trễ, làm lại trắc nghiệm, nhập CSV lỗi, mã hết hạn."),
    ("Tài liệu", "Slide tuần 10 trong BaoCao/ còn ghi đăng ký công khai và nhiều bảng dự kiến đã thay đổi.", "Dùng báo cáo này làm nguồn cập nhật slide trước lần trình bày kế tiếp."),
], [2.5, 7.0, 7.1])

muc("10 Kết luận")
doan("Nhóm đã có một bản demo chạy được với các chức năng chính của ba vai trò và trợ lý FAQ giới hạn phạm vi trả lời. Nền tảng Java, XML và SQLite bám sát kiến thức môn học. Báo cáo xác nhận trạng thái mã nguồn tại ngày rà soát, đồng thời chỉ rõ các tính năng và mức kiểm thử chưa đủ để gọi là hệ thống triển khai nhiều thiết bị.")

muc("Nguồn tham khảo")
for dong in [
    "Google for Education, Classroom features: https://edu.google.com/workspace-for-education/products/classroom/editions/",
    "Todoist Help, Get started with Todoist: https://www.todoist.com/help/todoist/get-started/get-started-with-todoist-OgNNJR",
    "Microsoft Support, Manage tasks with To Do: https://support.microsoft.com/en-us/outlook/calendar/manage-tasks-with-to-do-in-outlook",
]:
    p = doan(dong)
    p.paragraph_format.space_after = Pt(2)
    for run in p.runs:
        run.font.size = Pt(9)

DAU_RA.parent.mkdir(parents=True, exist_ok=True)
tai_lieu.save(DAU_RA)
print(DAU_RA)
