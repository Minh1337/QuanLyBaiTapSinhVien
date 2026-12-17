package com.example.quanlybaitapsinhvien;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Tạo dữ liệu mẫu và tệp đính kèm demo cho ứng dụng. */
public class DemoDataSeeder {
    private static final String TAG = "DemoDataSeeder";

    public static void khoiTaoDuLieuDemoNeuChuaCo(Context context, SQLiteDatabase db) {
        if (context == null || db == null) return;
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.BANG_TAI_KHOAN + " WHERE vai_tro='TEACHER'", null);
        boolean teacherExists = c.moveToFirst() && c.getInt(0) > 0;
        c.close();

        if (teacherExists) return; // Đã có dữ liệu giáo viên

        Log.d(TAG, "Đang khởi tạo dữ liệu mẫu và tệp đính kèm demo...");
        db.beginTransaction();
        try {
            long now = System.currentTimeMillis();
            long oneDay = 24 * 60 * 60 * 1000L;

            // 1. Tạo tệp đính kèm demo trong bộ nhớ trong ứng dụng
            String uriDeBai1 = taoTepDemo(context, "De_bai_Huong_dan_Lap_trinh_Android.txt",
                    "HƯỚNG DẪN BÀI TẬP 1: ỨNG DỤNG LẬP TRÌNH DI ĐỘNG\n\n" +
                    "1. Yêu cầu chung:\n" +
                    "- Xây dựng ứng dụng quản lý bài tập bằng Java/XML trên Android Studio.\n" +
                    "- Sử dụng SQLiteOpenHelper để quản lý dữ liệu cục bộ.\n" +
                    "- Áp dụng ConstraintLayout và Material Design cho các giao diện.\n\n" +
                    "2. Các chức năng bắt buộc:\n" +
                    "- Phân quyền tài khoản (Quản trị viên, Giáo viên, Sinh viên).\n" +
                    "- Giáo viên tạo bài tập và chấm bài.\n" +
                    "- Sinh viên nộp bài và xem kết quả.");

            String uriBaiNop1 = taoTepDemo(context, "Bai_nop_Demo_LeMinhCuong.txt",
                    "BÀI NỘP BÀI TẬP 1 - SINH VIÊN LÊ MINH CƯỜNG (SV001)\n\n" +
                    "Kính gửi thầy Nguyễn Văn An,\n\n" +
                    "Em xin gửi báo cáo và mã nguồn bài tập 1 môn Lập trình Thiết bị Di động:\n" +
                    "- Đã tạo cấu trúc CSDL SQLite gồm các bảng: tai_khoan, lop_hoc_phan, bai_tap, bai_nop.\n" +
                    "- Đã thiết kế giao diện theo phong cách Material Design.\n" +
                    "- Đã test thử nghiệm thành công chức năng chấm điểm và làm bài trắc nghiệm.\n\n" +
                    "Em xin cảm ơn thầy!");

            String uriTaiLieuCSDL = taoTepDemo(context, "Tai_lieu_Co_so_du_lieu_SQLite.txt",
                    "TÀI LIỆU HƯỚNG DẪN TỐI ƯU TRUY VẤN SQLITE\n\n" +
                    "1. Sử dụng INDEX cho các trường thường xuyên tìm kiếm (giao_vien_id, sinh_vien_id, lop_id).\n" +
                    "2. Sử dụng Transaction (beginTransaction / setTransactionSuccessful) cho các thao tác chèn nhiều bản ghi.\n" +
                    "3. Ràng buộc FOREIGN KEY với ON DELETE CASCADE để tự động xóa dữ liệu liên quan.");

            // 2. Tạo tài khoản Giáo viên & Sinh viên
            long idGv1 = chenTaiKhoan(db, "gv.nguyen@gmail.com", "123456", "TEACHER", "TS. Nguyễn Văn An", "GV001");
            long idGv2 = chenTaiKhoan(db, "gv.tran@gmail.com", "123456", "TEACHER", "ThS. Trần Thị Bích", "GV002");

            long idSv1 = chenTaiKhoan(db, "sv.le@gmail.com", "123456", "STUDENT", "Lê Minh Cường", "SV001");
            long idSv2 = chenTaiKhoan(db, "sv.pham@gmail.com", "123456", "STUDENT", "Phạm Quốc Dung", "SV002");
            long idSv3 = chenTaiKhoan(db, "sv.hoang@gmail.com", "123456", "STUDENT", "Hoàng Anh Tuấn", "SV003");

            // 3. Tạo Lớp học phần
            long idLop1 = chenLopHocPhan(db, "INT1412_01", "Lập trình Thiết bị Di động", "Học kỳ 1", "2025-2026", idGv1, now);
            long idLop2 = chenLopHocPhan(db, "INT1306_02", "Cơ sở dữ liệu Nâng cao", "Học kỳ 1", "2025-2026", idGv2, now);
            if (idGv1 <= 0 || idGv2 <= 0 || idSv1 <= 0 || idSv2 <= 0 || idSv3 <= 0 || idLop1 <= 0 || idLop2 <= 0) {
                Log.w(TAG, "Bỏ qua chèn dữ liệu demo chi tiết vì không lấy được mã bản ghi hợp lệ.");
                return;
            }

            // 4. Thêm Sinh viên vào lớp
            themSinhVienVaoLop(db, idLop1, idSv1, now);
            themSinhVienVaoLop(db, idLop1, idSv2, now);
            themSinhVienVaoLop(db, idLop1, idSv3, now);

            themSinhVienVaoLop(db, idLop2, idSv1, now);
            themSinhVienVaoLop(db, idLop2, idSv2, now);
            themSinhVienVaoLop(db, idLop2, idSv3, now);

            // 5. Tạo Bài tập Tự luận 1 (Lớp Di động)
            long idBaiTap1 = chenBaiTap(db, idLop1, "Bài tập 1: Xây dựng ứng dụng SQLite Quản lý Sinh viên",
                    "Sinh viên xây dựng ứng dụng Android sử dụng SQLiteOpenHelper, RecyclerView và ConstraintLayout. Đính kèm tệp hướng dẫn bên dưới.",
                    uriDeBai1, "De_bai_Huong_dan_Lap_trinh_Android.txt", "TU_LUAN", 1, now + 7 * oneDay, idGv1, now);

            // 6. Nộp bài & Chấm bài 1
            // SV Lê Minh Cường nộp bài và được chấm 9.5
            long idBaiNop1 = chenBaiNop(db, idBaiTap1, idSv1,
                    "Em đã hoàn thành ứng dụng quản lý bài tập với SQLite. Em có đính kèm file chi tiết bài làm.",
                    uriBaiNop1, "Bai_nop_Demo_LeMinhCuong.txt", now - 2 * oneDay, "GRADED", 9.5,
                    "Bài làm rất xuất sắc, cấu trúc code rõ ràng và giao diện đẹp.", now - oneDay);

            // SV Phạm Quốc Dung nộp bài nhưng cần nộp lại
            chenBaiNop(db, idBaiTap1, idSv2,
                    "Em nộp báo cáo tiến độ bài tập 1 môn Lập trình Di động.",
                    "", "", now - oneDay, "RESUBMIT", null,
                    "Em cần bổ sung xử lý ràng buộc khóa ngoại và đính kèm file hướng dẫn.", now);

            // 7. Tạo Bài tập Trắc nghiệm (Lớp Di động)
            long idBaiTap2 = chenBaiTap(db, idLop1, "Bài kiểm tra 15 phút: Kiến thức cơ bản Android & Activity",
                    "Bài kiểm tra trắc nghiệm 5 câu hỏi đánh giá kiến thức vòng đời Activity, Intent và SQLite.",
                    "", "", "TRAC_NGHIEM", 3, now + 3 * oneDay, idGv1, now);

            // Thêm 5 câu hỏi trắc nghiệm
            long q1 = chenCauHoi(db, idBaiTap2, "Phương thức vòng đời nào được gọi đầu tiên khi Activity được khởi tạo?",
                    "onCreate()", "onStart()", "onResume()", "onPause()", 0, 1);
            long q2 = chenCauHoi(db, idBaiTap2, "Lớp nào được dùng làm trợ thủ tạo và quản lý CSDL SQLite trong Android?",
                    "SQLiteManager", "SQLiteOpenHelper", "DatabaseAdapter", "RoomHelper", 1, 2);
            long q3 = chenCauHoi(db, idBaiTap2, "Thành phần nào được dùng để chuyển đổi giữa các Activity hoặc gửi thông điệp?",
                    "BroadcastReceiver", "ContentProvider", "Intent", "Service", 2, 3);
            long q4 = chenCauHoi(db, idBaiTap2, "Để lưu trữ dữ liệu cấu hình nhỏ dạng key-value, phương thức nào tối ưu nhất?",
                    "SQLite Database", "SharedPreferences", "Internal Storage File", "External Storage File", 1, 4);
            long q5 = chenCauHoi(db, idBaiTap2, "Layout nào giúp thiết kế giao diện phẳng và căn chỉnh các phần tử theo mối tương quan?",
                    "LinearLayout", "FrameLayout", "ConstraintLayout", "TableLayout", 2, 5);

            // SV Lê Minh Cường làm bài trắc nghiệm (lần 1 -> 10.0 điểm)
            long idLanLam1 = chenLanLamTracNghiem(db, idBaiTap2, idSv1, 1, now - oneDay, 10.0);
            chenDapAnLanLam(db, idLanLam1, q1, 0);
            chenDapAnLanLam(db, idLanLam1, q2, 1);
            chenDapAnLanLam(db, idLanLam1, q3, 2);
            chenDapAnLanLam(db, idLanLam1, q4, 1);
            chenDapAnLanLam(db, idLanLam1, q5, 2);

            // Cập nhật bài nộp trắc nghiệm của SV1
            long idNopTn1 = chenBaiNop(db, idBaiTap2, idSv1, "", "", "", now - oneDay, "GRADED", 10.0, "Điểm được chấm tự động theo đáp án trắc nghiệm.", now - oneDay);
            chenDapAnTracNghiem(db, idNopTn1, q1, 0);
            chenDapAnTracNghiem(db, idNopTn1, q2, 1);
            chenDapAnTracNghiem(db, idNopTn1, q3, 2);
            chenDapAnTracNghiem(db, idNopTn1, q4, 1);
            chenDapAnTracNghiem(db, idNopTn1, q5, 2);

            // SV Hoàng Anh Tuấn làm bài trắc nghiệm (lần 1 -> 8.0 điểm)
            long idLanLam2 = chenLanLamTracNghiem(db, idBaiTap2, idSv3, 1, now - 12 * 60 * 60 * 1000L, 8.0);
            chenDapAnLanLam(db, idLanLam2, q1, 0);
            chenDapAnLanLam(db, idLanLam2, q2, 1);
            chenDapAnLanLam(db, idLanLam2, q3, 2);
            chenDapAnLanLam(db, idLanLam2, q4, 0); // Chọn sai
            chenDapAnLanLam(db, idLanLam2, q5, 2);

            long idNopTn2 = chenBaiNop(db, idBaiTap2, idSv3, "", "", "", now - 12 * 60 * 60 * 1000L, "GRADED", 8.0, "Điểm được chấm tự động theo đáp án trắc nghiệm.", now - 12 * 60 * 60 * 1000L);
            chenDapAnTracNghiem(db, idNopTn2, q1, 0);
            chenDapAnTracNghiem(db, idNopTn2, q2, 1);
            chenDapAnTracNghiem(db, idNopTn2, q3, 2);
            chenDapAnTracNghiem(db, idNopTn2, q4, 0);
            chenDapAnTracNghiem(db, idNopTn2, q5, 2);

            // 8. Tạo Bài tập Tự luận 2 (Lớp Cơ sở dữ liệu)
            chenBaiTap(db, idLop2, "Bài tập 1: Thiết kế và tối ưu hóa truy vấn SQLite",
                    "Viết các câu lệnh SQL tạo bảng, chỉ mục (INDEX), JOIN bảng và tối ưu câu lệnh SELECT. Đính kèm tài liệu tham khảo.",
                    uriTaiLieuCSDL, "Tai_lieu_Co_so_du_lieu_SQLite.txt", "TU_LUAN", 1, now + 5 * oneDay, idGv2, now);

            // 9. Tạo Việc cá nhân cho Sinh viên Lê Minh Cường (SV001)
            chenViecCaNhan(db, idSv1, "Lập trình Di động", "Viết báo cáo đồ án môn học", "Hoàn thiện phần kết luận và tài liệu tham khảo", now + 4 * oneDay, "Cao", "DONE", now - 3 * oneDay);
            chenViecCaNhan(db, idSv1, "Cơ sở dữ liệu", "Ôn tập thi giữa kỳ SQL", "Xem lại các bài tập về Index, Transaction và Trigger", now + 2 * oneDay, "Cao", "TODO", now - oneDay);
            chenViecCaNhan(db, idSv1, "Kỹ năng mềm", "Chuẩn bị Slide thuyết trình nhóm", "Phân công nội dung thuyết trình cho từng thành viên", now + 6 * oneDay, "Vừa", "TODO", now);

            db.setTransactionSuccessful();
            Log.d(TAG, "Khởi tạo dữ liệu mẫu và tệp đính kèm demo hoàn tất thành công.");
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo dữ liệu mẫu demo: " + e.getMessage(), e);
        } finally {
            db.endTransaction();
        }
    }

    private static String taoTepDemo(Context context, String tenTep, String noiDung) {
        try {
            File tep = new File(context.getFilesDir(), tenTep);
            try (FileOutputStream fos = new FileOutputStream(tep)) {
                fos.write(noiDung.getBytes(StandardCharsets.UTF_8));
            }
            return FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", tep).toString();
        } catch (Exception e) {
            Log.e(TAG, "Lỗi tạo tệp demo " + tenTep + ": " + e.getMessage());
            return "";
        }
    }

    private static long chenTaiKhoan(SQLiteDatabase db, String email, String matKhau, String vaiTro, String hoTen, String maSo) {
        String emailChuan = email.trim().toLowerCase(Locale.ROOT);
        ContentValues v = new ContentValues();
        v.put("email", emailChuan);
        v.put("mat_khau", matKhau);
        v.put("vai_tro", vaiTro);
        v.put("trang_thai", 1);
        v.put("ho_ten", hoTen);
        v.put("ma_so", maSo);
        long id = db.insertWithOnConflict(DatabaseHelper.BANG_TAI_KHOAN, null, v, SQLiteDatabase.CONFLICT_IGNORE);
        if (id != -1) return id;
        Cursor c = db.rawQuery("SELECT id FROM " + DatabaseHelper.BANG_TAI_KHOAN + " WHERE LOWER(email)=?", new String[]{emailChuan});
        long tonTai = c.moveToFirst() ? c.getLong(0) : -1;
        c.close();
        return tonTai;
    }

    private static long chenLopHocPhan(SQLiteDatabase db, String maLop, String tenHocPhan, String hocKy, String namHoc, long giaoVienId, long taoLuc) {
        if (giaoVienId <= 0) return -1;
        ContentValues v = new ContentValues();
        v.put("ma_lop", maLop);
        v.put("ten_hoc_phan", tenHocPhan);
        v.put("hoc_ky", hocKy);
        v.put("nam_hoc", namHoc);
        v.put("giao_vien_id", giaoVienId);
        v.put("trang_thai", "ACTIVE");
        v.put("tao_luc", taoLuc);
        long id = db.insertWithOnConflict(DatabaseHelper.BANG_LOP_HOC_PHAN, null, v, SQLiteDatabase.CONFLICT_IGNORE);
        if (id != -1) return id;
        Cursor c = db.rawQuery("SELECT id FROM " + DatabaseHelper.BANG_LOP_HOC_PHAN + " WHERE ma_lop=?", new String[]{maLop});
        long tonTai = c.moveToFirst() ? c.getLong(0) : -1;
        c.close();
        return tonTai;
    }

    private static void themSinhVienVaoLop(SQLiteDatabase db, long lopId, long sinhVienId, long thamGiaLuc) {
        ContentValues v = new ContentValues();
        v.put("lop_id", lopId);
        v.put("sinh_vien_id", sinhVienId);
        v.put("tham_gia_luc", thamGiaLuc);
        db.insertWithOnConflict(DatabaseHelper.BANG_THANH_VIEN_LOP, null, v, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private static long chenBaiTap(SQLiteDatabase db, long lopId, String tieuDe, String yeuCau, String tepUri, String tepTen, String loaiBai, int soLanLam, long hanNop, long nguoiTaoId, long taoLuc) {
        ContentValues v = new ContentValues();
        v.put("lop_id", lopId);
        v.put("tieu_de", tieuDe);
        v.put("yeu_cau", yeuCau);
        v.put("tep_uri", tepUri);
        v.put("tep_ten", tepTen);
        v.put("loai_bai", loaiBai);
        v.put("so_lan_lam", soLanLam);
        v.put("han_nop", hanNop);
        v.put("nguoi_tao_id", nguoiTaoId);
        v.put("tao_luc", taoLuc);
        v.put("cap_nhat_luc", taoLuc);
        v.put("trang_thai", "ACTIVE");
        return db.insert(DatabaseHelper.BANG_BAI_TAP, null, v);
    }

    private static long chenBaiNop(SQLiteDatabase db, long baiTapId, long sinhVienId, String noiDung, String tepUri, String tepTen, long nopLuc, String trangThai, Double diem, String nhanXet, long danhGiaLuc) {
        ContentValues v = new ContentValues();
        v.put("bai_tap_id", baiTapId);
        v.put("sinh_vien_id", sinhVienId);
        v.put("noi_dung", noiDung);
        v.put("tep_uri", tepUri);
        v.put("tep_ten", tepTen);
        v.put("nop_luc", nopLuc);
        v.put("trang_thai", trangThai);
        if (diem != null) v.put("diem", diem); else v.putNull("diem");
        v.put("nhan_xet", nhanXet);
        v.put("danh_gia_luc", danhGiaLuc);
        return db.insertWithOnConflict(DatabaseHelper.BANG_BAI_NOP, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private static long chenCauHoi(SQLiteDatabase db, long baiTapId, String noiDung, String a, String b, String c, String d, int dapAnDung, int thuTu) {
        ContentValues v = new ContentValues();
        v.put("bai_tap_id", baiTapId);
        v.put("noi_dung", noiDung);
        v.put("lua_chon_a", a);
        v.put("lua_chon_b", b);
        v.put("lua_chon_c", c);
        v.put("lua_chon_d", d);
        v.put("dap_an_dung", dapAnDung);
        v.put("thu_tu", thuTu);
        return db.insert(DatabaseHelper.BANG_CAU_HOI_TRAC_NGHIEM, null, v);
    }

    private static long chenLanLamTracNghiem(SQLiteDatabase db, long baiTapId, long sinhVienId, int lanThu, long nopLuc, double diem) {
        ContentValues v = new ContentValues();
        v.put("bai_tap_id", baiTapId);
        v.put("sinh_vien_id", sinhVienId);
        v.put("lan_thu", lanThu);
        v.put("nop_luc", nopLuc);
        v.put("diem", diem);
        return db.insertWithOnConflict(DatabaseHelper.BANG_LAN_LAM_TRAC_NGHIEM, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private static void chenDapAnLanLam(SQLiteDatabase db, long lanLamId, long cauHoiId, int dapAnChon) {
        ContentValues v = new ContentValues();
        v.put("lan_lam_id", lanLamId);
        v.put("cau_hoi_id", cauHoiId);
        v.put("dap_an_chon", dapAnChon);
        db.insertWithOnConflict(DatabaseHelper.BANG_DAP_AN_LAN_LAM, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private static void chenDapAnTracNghiem(SQLiteDatabase db, long baiNopId, long cauHoiId, int dapAnChon) {
        ContentValues v = new ContentValues();
        v.put("bai_nop_id", baiNopId);
        v.put("cau_hoi_id", cauHoiId);
        v.put("dap_an_chon", dapAnChon);
        db.insertWithOnConflict(DatabaseHelper.BANG_DAP_AN_TRAC_NGHIEM, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private static void chenViecCaNhan(SQLiteDatabase db, long sinhVienId, String tenMon, String tieuDe, String ghiChu, long hanNop, String uuTien, String trangThai, long taoLuc) {
        ContentValues v = new ContentValues();
        v.put("sinh_vien_id", sinhVienId);
        v.put("ten_mon", tenMon);
        v.put("tieu_de", tieuDe);
        v.put("ghi_chu", ghiChu);
        v.put("han_nop", hanNop);
        v.put("uu_tien", uuTien);
        v.put("trang_thai", trangThai);
        v.put("tao_luc", taoLuc);
        db.insert(DatabaseHelper.BANG_VIEC_CA_NHAN, null, v);
    }
}
