package com.example.quanlybaitapsinhvien;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TroLyFaq {
    private static final String TU_CHOI = "Mình chỉ hỗ trợ thông tin về ứng dụng, lớp học, hạn nộp và trạng thái bài tập. Mình không thể làm hoặc giải bài tập giúp bạn.";
    private final DatabaseHelper coSoDuLieu;
    private final int maTaiKhoan;
    private final String vaiTro;

    public TroLyFaq(DatabaseHelper coSoDuLieu, int maTaiKhoan, String vaiTro) {
        this.coSoDuLieu = coSoDuLieu;
        this.maTaiKhoan = maTaiKhoan;
        this.vaiTro = vaiTro;
    }

    public String[] layCauHoiGoiY() {
        if ("ADMIN".equals(vaiTro)) return new String[]{
                "Có bao nhiêu tài khoản?", "Có bao nhiêu lớp?", "Cách cấp tài khoản?",
                "Cách xếp lớp?", "Cách đổi giáo viên?", "Cách lưu trữ lớp?"};
        if ("TEACHER".equals(vaiTro)) return new String[]{
                "Tôi có bao nhiêu lớp?", "Có bao nhiêu bài chờ chấm?", "Cách giao bài?",
                "Cách nhập CSV?", "Cách chấm bài?", "Cách xuất điểm Excel?"};
        return new String[]{
                "Bài nào sắp đến hạn?", "Tôi đã nộp bao nhiêu bài?", "Tôi có bao nhiêu lớp?",
                "Cách nộp bài?", "Cách làm lại trắc nghiệm?", "Cách thêm việc cá nhân?"};
    }

    public String traLoi(String cauHoi) {
        String q = chuanHoa(cauHoi);
        if (q.isEmpty()) return "Bạn hãy nhập câu hỏi hoặc chọn một gợi ý bên dưới.";
        if (yeuCauLamBai(q)) return TU_CHOI;
        if (q.contains("quen mat khau")) {
            if ("ADMIN".equals(vaiTro)) return "Chức năng quên mật khẩu trong app chỉ dành cho giáo viên và sinh viên; tài khoản quản trị viên không dùng luồng này.";
            return "Ở màn hình đăng nhập, chọn Quên mật khẩu, nhập email tài khoản được cấp, rồi nhập mã trong email và mật khẩu mới. Mã có hiệu lực 10 phút.";
        }
        if (q.contains("ban la ai") || q.contains("giup duoc gi"))
            return "Mình là trợ lý thông tin của Sổ bài tập. Mình hướng dẫn cách dùng app và xem dữ liệu được phép trên thiết bị này.";

        if ("STUDENT".equals(vaiTro)) return traLoiSinhVien(q);
        if ("TEACHER".equals(vaiTro)) return traLoiGiaoVien(q);
        if ("ADMIN".equals(vaiTro)) return traLoiQuanTri(q);
        return TU_CHOI;
    }

    private String traLoiSinhVien(String q) {
        if (q.contains("sap den han") || q.contains("han nop")) return layBaiSapDenHan();
        if (q.contains("da nop bao nhieu") || q.contains("so bai da nop")) {
            int soBai = dem("SELECT COUNT(*) FROM bai_nop n JOIN bai_tap b ON b.id=n.bai_tap_id AND b.trang_thai='ACTIVE' JOIN lop_hoc_phan l ON l.id=b.lop_id AND l.trang_thai='ACTIVE' JOIN thanh_vien_lop m ON m.lop_id=l.id AND m.sinh_vien_id=n.sinh_vien_id WHERE n.sinh_vien_id=?", String.valueOf(maTaiKhoan));
            return "Bạn đã nộp " + soBai + " bài giáo viên giao trong các lớp đang hoạt động trên thiết bị này.";
        }
        if (q.contains("bao nhieu lop") || q.contains("lop cua toi")) {
            int soLop = dem("SELECT COUNT(*) FROM lop_hoc_phan l JOIN thanh_vien_lop m ON m.lop_id=l.id WHERE l.trang_thai='ACTIVE' AND m.sinh_vien_id=?", String.valueOf(maTaiKhoan));
            return "Bạn đang tham gia " + soLop + " lớp đang hoạt động trên thiết bị này.";
        }
        if (q.contains("cach nop bai") || q.equals("nop bai"))
            return "Vào Lớp của tôi, chọn lớp rồi chọn bài tập. Với bài tự luận, nhập nội dung hoặc chọn tệp và bấm Nộp bài. Với bài trắc nghiệm, chọn đáp án rồi bấm Nộp. Hãy kiểm tra hạn nộp trước khi gửi.";
        if (q.contains("lam lai trac nghiem") || q.contains("xem lai"))
            return "Mở bài trắc nghiệm đã nộp rồi chạm vào từng lượt đã làm để xem lại điểm và đáp án bạn đã chọn (đáp án đúng không hiển thị). Nếu giáo viên cho phép nhiều lượt và bài còn hạn, nút Làm lại sẽ xuất hiện.";
        if (q.contains("viec ca nhan"))
            return "Vào Việc cá nhân để thêm môn, tên việc, hạn và mức ưu tiên. Việc cá nhân chỉ thuộc tài khoản của bạn.";
        return khongHieu();
    }

    private String traLoiGiaoVien(String q) {
        if (q.contains("bao nhieu lop") || q.contains("lop cua toi")) {
            int soLop = dem("SELECT COUNT(*) FROM lop_hoc_phan WHERE giao_vien_id=? AND trang_thai='ACTIVE'", String.valueOf(maTaiKhoan));
            return "Bạn đang phụ trách " + soLop + " lớp đang hoạt động trên thiết bị này.";
        }
        if (q.contains("cho cham") || q.contains("chua cham")) {
            int soBai = dem("SELECT COUNT(*) FROM bai_nop n JOIN bai_tap b ON b.id=n.bai_tap_id AND b.trang_thai='ACTIVE' JOIN lop_hoc_phan l ON l.id=b.lop_id AND l.trang_thai='ACTIVE' WHERE l.giao_vien_id=? AND n.diem IS NULL AND n.trang_thai IN ('SUBMITTED','LATE')", String.valueOf(maTaiKhoan));
            return "Có " + soBai + " bài nộp đang chờ chấm trong các lớp bạn phụ trách trên thiết bị này.";
        }
        if (q.contains("giao bai"))
            return "Vào Lớp của tôi, chọn lớp và bấm Giao bài tập. Nhập tên, yêu cầu, hạn nộp và chọn loại tự luận hoặc trắc nghiệm. Bạn có thể đính kèm tệp cho bài tự luận.";
        if (q.contains("nhap csv") || q.contains("cau hoi csv"))
            return "Khi giao bài, chọn Trắc nghiệm từ CSV rồi chọn tệp câu hỏi theo mẫu Mau_cau_hoi_trac_nghiem.csv. Kiểm tra số câu và số lượt làm tối đa trước khi lưu.";
        if (q.contains("cham bai"))
            return "Vào lớp bạn phụ trách, chọn bài đã giao rồi mở bài nộp của sinh viên. Nhập điểm và nhận xét để lưu, hoặc yêu cầu nộp lại khi cần.";
        if (q.contains("excel") || q.contains("xuat diem") || q.contains("bang diem"))
            return "Mở lớp phụ trách để xuất bảng tổng hợp điểm trắc nghiệm của môn, hoặc mở chi tiết một bài trắc nghiệm rồi bấm nút Xuất bảng điểm Excel (.xlsx) ở cuối màn hình. Bạn có thể chọn Lưu vào máy hoặc Chia sẻ.";
        return khongHieu();
    }

    private String traLoiQuanTri(String q) {
        if (q.contains("bao nhieu tai khoan") || q.contains("so tai khoan")) {
            int soTaiKhoan = dem("SELECT COUNT(*) FROM tai_khoan WHERE vai_tro IN ('TEACHER','STUDENT')");
            return "Có " + soTaiKhoan + " tài khoản giáo viên và sinh viên trên thiết bị này.";
        }
        if (q.contains("bao nhieu lop") || q.contains("so lop")) {
            int soLop = dem("SELECT COUNT(*) FROM lop_hoc_phan WHERE trang_thai='ACTIVE'");
            return "Có " + soLop + " lớp đang hoạt động trên thiết bị này.";
        }
        if (q.contains("cap tai khoan") || q.contains("tao tai khoan"))
            return "Vào Tài khoản, chọn Cấp tài khoản, nhập họ tên, email, vai trò và mật khẩu khởi tạo. Chỉ quản trị viên được cấp tài khoản.";
        if (q.contains("xep lop") || q.contains("them sinh vien"))
            return "Vào Lớp & xếp lớp, chọn lớp để thêm hoặc gỡ sinh viên. Bạn có thể chọn nhiều sinh viên cùng lúc để tiết kiệm thời gian.";
        if (q.contains("doi giao vien"))
            return "Mở chi tiết lớp và chọn đổi giáo viên phụ trách. Sau khi xác nhận, quyền xem và giao bài của lớp chuyển sang giáo viên mới.";
        if (q.contains("luu tru lop"))
            return "Mở chi tiết lớp và chọn Lưu trữ. Lớp đã dùng được giữ lại để xem lịch sử, thay vì xóa.";
        return khongHieu();
    }

    private String layBaiSapDenHan() {
        long hienTai = System.currentTimeMillis();
        long bayNgay = hienTai + 7L * 24 * 60 * 60 * 1000;
        String sql = "SELECT b.tieu_de,l.ma_lop,b.han_nop FROM bai_tap b "
                + "JOIN lop_hoc_phan l ON l.id=b.lop_id AND l.trang_thai='ACTIVE' "
                + "JOIN thanh_vien_lop m ON m.lop_id=l.id "
                + "LEFT JOIN bai_nop n ON n.bai_tap_id=b.id AND n.sinh_vien_id=m.sinh_vien_id "
                + "WHERE m.sinh_vien_id=? AND b.trang_thai='ACTIVE' AND b.han_nop BETWEEN ? AND ? "
                + "AND (n.id IS NULL OR n.trang_thai='RESUBMIT') ORDER BY b.han_nop LIMIT 3";
        Cursor c = coSoDuLieu.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(maTaiKhoan), String.valueOf(hienTai), String.valueOf(bayNgay)});
        StringBuilder ketQua = new StringBuilder();
        SimpleDateFormat ngay = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
        int soBai = 0;
        while (c.moveToNext()) {
            soBai++;
            if (soBai == 1) ketQua.append("Bài giáo viên giao:\n");
            ketQua.append(soBai).append(". ").append(c.getString(0)).append(" · ")
                    .append(c.getString(1)).append(" · ").append(ngay.format(new Date(c.getLong(2)))).append('\n');
        }
        c.close();
        Cursor viec = coSoDuLieu.getReadableDatabase().rawQuery(
                "SELECT tieu_de,ten_mon,han_nop FROM bai_ca_nhan WHERE sinh_vien_id=? AND trang_thai<>'DONE' AND han_nop BETWEEN ? AND ? ORDER BY han_nop LIMIT 3",
                new String[]{String.valueOf(maTaiKhoan), String.valueOf(hienTai), String.valueOf(bayNgay)});
        int soViec = 0;
        while (viec.moveToNext()) {
            soViec++;
            if (soViec == 1) ketQua.append("Việc cá nhân:\n");
            ketQua.append(soViec).append(". ").append(viec.getString(0)).append(" · ")
                    .append(viec.getString(1)).append(" · ").append(ngay.format(new Date(viec.getLong(2)))).append('\n');
        }
        viec.close();
        return soBai + soViec == 0 ? "Không có bài hoặc việc cá nhân sắp đến hạn trong 7 ngày tới trên thiết bị này." : ketQua.toString().trim();
    }

    private int dem(String sql, String... thamSo) {
        SQLiteDatabase db = coSoDuLieu.getReadableDatabase();
        Cursor c = db.rawQuery(sql, thamSo);
        int ketQua = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return ketQua;
    }

    private boolean yeuCauLamBai(String q) {
        return q.contains("dap an") || q.contains("giai bai") || q.contains("giai de")
                || q.contains("lam ho") || q.contains("viet ho") || q.contains("lam bai tap")
                || q.contains("tra loi bai tap") || q.contains("tra loi cau hoi")
                || q.contains("gian lan") || q.contains("hack") || q.contains("cheat")
                || q.contains("viet code") || q.contains("cho code") || q.contains("qua mat");
    }

    private String khongHieu() {
        return "Mình chưa có câu trả lời đã duyệt cho câu hỏi này. Bạn hãy chọn một gợi ý bên dưới. Mình không giải hoặc làm bài tập.";
    }

    private String chuanHoa(String noiDung) {
        if (noiDung == null) return "";
        return Normalizer.normalize(noiDung.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd')
                .replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }
}
