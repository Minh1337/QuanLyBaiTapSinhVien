package com.example.quanlybaitapsinhvien;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Lưu tài khoản, lớp học phần, bài tập và bài nộp bằng SQLite. */
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TEN_CSDL = "QuanLyHocTap.db";
    private static final int PHIEN_BAN_CSDL = 6;

    public static final String BANG_TAI_KHOAN = "tai_khoan";
    public static final String BANG_LOP_HOC_PHAN = "lop_hoc_phan";
    public static final String BANG_THANH_VIEN_LOP = "thanh_vien_lop";
    public static final String BANG_BAI_TAP = "bai_tap";
    public static final String BANG_BAI_NOP = "bai_nop";
    public static final String BANG_VIEC_CA_NHAN = "bai_ca_nhan";
    public static final String BANG_CAU_HOI_TRAC_NGHIEM = "cau_hoi_trac_nghiem";
    public static final String BANG_DAP_AN_TRAC_NGHIEM = "dap_an_trac_nghiem";
    public static final String BANG_LAN_LAM_TRAC_NGHIEM = "lan_lam_trac_nghiem";
    public static final String BANG_DAP_AN_LAN_LAM = "dap_an_lan_lam";
    public static final String BANG_MA_KHOI_PHUC = "ma_khoi_phuc";

    private final Context boiCanh;

    public DatabaseHelper(Context boiCanh) {
        super(boiCanh, TEN_CSDL, null, PHIEN_BAN_CSDL);
        this.boiCanh = boiCanh;
    }

    @Override public void onConfigure(SQLiteDatabase coSoDuLieu) {
        super.onConfigure(coSoDuLieu);
        coSoDuLieu.setForeignKeyConstraintsEnabled(true);
    }

    @Override public void onOpen(SQLiteDatabase coSoDuLieu) {
        super.onOpen(coSoDuLieu);
        if (!coSoDuLieu.isReadOnly()) {
            DemoDataSeeder.khoiTaoDuLieuDemoNeuChuaCo(boiCanh, coSoDuLieu);
        }
    }

    @Override public void onCreate(SQLiteDatabase coSoDuLieu) {
        coSoDuLieu.execSQL("CREATE TABLE " + BANG_TAI_KHOAN + " (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT UNIQUE NOT NULL, mat_khau TEXT NOT NULL, vai_tro TEXT NOT NULL, trang_thai INTEGER NOT NULL DEFAULT 1, ho_ten TEXT NOT NULL DEFAULT '', ma_so TEXT NOT NULL DEFAULT '')");
        taoCacBangDuLieu(coSoDuLieu);
        taoQuanTriVienMacDinh(coSoDuLieu);
        DemoDataSeeder.khoiTaoDuLieuDemoNeuChuaCo(boiCanh, coSoDuLieu);
    }

    @Override public void onUpgrade(SQLiteDatabase coSoDuLieu, int phienBanCu, int phienBanMoi) {
        // Thêm cấu trúc còn thiếu và giữ nguyên các bảng dữ liệu cũ.
        if (bangTonTai(coSoDuLieu, BANG_TAI_KHOAN)) {
            themCotNeuChuaCo(coSoDuLieu, BANG_TAI_KHOAN, "ho_ten", "TEXT NOT NULL DEFAULT ''");
            themCotNeuChuaCo(coSoDuLieu, BANG_TAI_KHOAN, "ma_so", "TEXT NOT NULL DEFAULT ''");
        }
        if (bangTonTai(coSoDuLieu, BANG_BAI_TAP)) {
            themCotNeuChuaCo(coSoDuLieu, BANG_BAI_TAP, "tep_uri", "TEXT NOT NULL DEFAULT ''");
            themCotNeuChuaCo(coSoDuLieu, BANG_BAI_TAP, "tep_ten", "TEXT NOT NULL DEFAULT ''");
            themCotNeuChuaCo(coSoDuLieu, BANG_BAI_TAP, "loai_bai", "TEXT NOT NULL DEFAULT 'TU_LUAN'");
            themCotNeuChuaCo(coSoDuLieu, BANG_BAI_TAP, "so_lan_lam", "INTEGER NOT NULL DEFAULT 1");
        }
        taoCacBangDuLieu(coSoDuLieu);
        taoQuanTriVienMacDinh(coSoDuLieu);
        if (phienBanCu < 5) chuyenBaiTracNghiemCuSangLichSu(coSoDuLieu);
    }

    private void taoCacBangDuLieu(SQLiteDatabase coSoDuLieu) {
        coSoDuLieu.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_account_code ON " + BANG_TAI_KHOAN + "(ma_so) WHERE ma_so <> ''");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_LOP_HOC_PHAN + " (id INTEGER PRIMARY KEY AUTOINCREMENT, ma_lop TEXT NOT NULL UNIQUE, ten_hoc_phan TEXT NOT NULL, hoc_ky TEXT NOT NULL DEFAULT '', nam_hoc TEXT NOT NULL DEFAULT '', giao_vien_id INTEGER NOT NULL, trang_thai TEXT NOT NULL DEFAULT 'ACTIVE', tao_luc INTEGER NOT NULL, luu_tru_luc INTEGER, FOREIGN KEY(giao_vien_id) REFERENCES " + BANG_TAI_KHOAN + "(id))");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_THANH_VIEN_LOP + " (id INTEGER PRIMARY KEY AUTOINCREMENT, lop_id INTEGER NOT NULL, sinh_vien_id INTEGER NOT NULL, tham_gia_luc INTEGER NOT NULL, UNIQUE(lop_id, sinh_vien_id), FOREIGN KEY(lop_id) REFERENCES " + BANG_LOP_HOC_PHAN + "(id) ON DELETE CASCADE, FOREIGN KEY(sinh_vien_id) REFERENCES " + BANG_TAI_KHOAN + "(id))");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_BAI_TAP + " (id INTEGER PRIMARY KEY AUTOINCREMENT, lop_id INTEGER NOT NULL, tieu_de TEXT NOT NULL, yeu_cau TEXT NOT NULL, tep_uri TEXT NOT NULL DEFAULT '', tep_ten TEXT NOT NULL DEFAULT '', loai_bai TEXT NOT NULL DEFAULT 'TU_LUAN', so_lan_lam INTEGER NOT NULL DEFAULT 1, han_nop INTEGER NOT NULL, nguoi_tao_id INTEGER NOT NULL, tao_luc INTEGER NOT NULL, cap_nhat_luc INTEGER NOT NULL, trang_thai TEXT NOT NULL DEFAULT 'ACTIVE', FOREIGN KEY(lop_id) REFERENCES " + BANG_LOP_HOC_PHAN + "(id), FOREIGN KEY(nguoi_tao_id) REFERENCES " + BANG_TAI_KHOAN + "(id))");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_BAI_NOP + " (id INTEGER PRIMARY KEY AUTOINCREMENT, bai_tap_id INTEGER NOT NULL, sinh_vien_id INTEGER NOT NULL, noi_dung TEXT NOT NULL DEFAULT '', tep_uri TEXT NOT NULL DEFAULT '', tep_ten TEXT NOT NULL DEFAULT '', nop_luc INTEGER NOT NULL, trang_thai TEXT NOT NULL DEFAULT 'SUBMITTED', diem REAL, nhan_xet TEXT NOT NULL DEFAULT '', danh_gia_luc INTEGER, UNIQUE(bai_tap_id, sinh_vien_id), FOREIGN KEY(bai_tap_id) REFERENCES " + BANG_BAI_TAP + "(id), FOREIGN KEY(sinh_vien_id) REFERENCES " + BANG_TAI_KHOAN + "(id))");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_CAU_HOI_TRAC_NGHIEM + " (id INTEGER PRIMARY KEY AUTOINCREMENT, bai_tap_id INTEGER NOT NULL, noi_dung TEXT NOT NULL, lua_chon_a TEXT NOT NULL, lua_chon_b TEXT NOT NULL, lua_chon_c TEXT NOT NULL, lua_chon_d TEXT NOT NULL, dap_an_dung INTEGER NOT NULL, thu_tu INTEGER NOT NULL, FOREIGN KEY(bai_tap_id) REFERENCES " + BANG_BAI_TAP + "(id) ON DELETE CASCADE)");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_DAP_AN_TRAC_NGHIEM + " (id INTEGER PRIMARY KEY AUTOINCREMENT, bai_nop_id INTEGER NOT NULL, cau_hoi_id INTEGER NOT NULL, dap_an_chon INTEGER NOT NULL, UNIQUE(bai_nop_id, cau_hoi_id), FOREIGN KEY(bai_nop_id) REFERENCES " + BANG_BAI_NOP + "(id) ON DELETE CASCADE, FOREIGN KEY(cau_hoi_id) REFERENCES " + BANG_CAU_HOI_TRAC_NGHIEM + "(id) ON DELETE CASCADE)");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_LAN_LAM_TRAC_NGHIEM + " (id INTEGER PRIMARY KEY AUTOINCREMENT, bai_tap_id INTEGER NOT NULL, sinh_vien_id INTEGER NOT NULL, lan_thu INTEGER NOT NULL, nop_luc INTEGER NOT NULL, diem REAL NOT NULL, UNIQUE(bai_tap_id, sinh_vien_id, lan_thu), FOREIGN KEY(bai_tap_id) REFERENCES " + BANG_BAI_TAP + "(id) ON DELETE CASCADE, FOREIGN KEY(sinh_vien_id) REFERENCES " + BANG_TAI_KHOAN + "(id))");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_DAP_AN_LAN_LAM + " (id INTEGER PRIMARY KEY AUTOINCREMENT, lan_lam_id INTEGER NOT NULL, cau_hoi_id INTEGER NOT NULL, dap_an_chon INTEGER NOT NULL, UNIQUE(lan_lam_id, cau_hoi_id), FOREIGN KEY(lan_lam_id) REFERENCES " + BANG_LAN_LAM_TRAC_NGHIEM + "(id) ON DELETE CASCADE, FOREIGN KEY(cau_hoi_id) REFERENCES " + BANG_CAU_HOI_TRAC_NGHIEM + "(id))");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_MA_KHOI_PHUC + " (tai_khoan_id INTEGER PRIMARY KEY, ma_xac_nhan TEXT NOT NULL, het_han INTEGER NOT NULL, so_lan_sai INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(tai_khoan_id) REFERENCES " + BANG_TAI_KHOAN + "(id) ON DELETE CASCADE)");
        coSoDuLieu.execSQL("CREATE TABLE IF NOT EXISTS " + BANG_VIEC_CA_NHAN + " (id INTEGER PRIMARY KEY AUTOINCREMENT, sinh_vien_id INTEGER NOT NULL, ten_mon TEXT NOT NULL DEFAULT '', tieu_de TEXT NOT NULL, ghi_chu TEXT NOT NULL DEFAULT '', han_nop INTEGER NOT NULL, uu_tien TEXT NOT NULL DEFAULT 'Vừa', trang_thai TEXT NOT NULL DEFAULT 'TODO', tao_luc INTEGER NOT NULL, FOREIGN KEY(sinh_vien_id) REFERENCES " + BANG_TAI_KHOAN + "(id))");
        coSoDuLieu.execSQL("CREATE INDEX IF NOT EXISTS idx_class_teacher ON " + BANG_LOP_HOC_PHAN + "(giao_vien_id, trang_thai)");
        coSoDuLieu.execSQL("CREATE INDEX IF NOT EXISTS idx_member_student ON " + BANG_THANH_VIEN_LOP + "(sinh_vien_id)");
        coSoDuLieu.execSQL("CREATE INDEX IF NOT EXISTS idx_assignment_class ON " + BANG_BAI_TAP + "(lop_id, trang_thai, han_nop)");
        coSoDuLieu.execSQL("CREATE INDEX IF NOT EXISTS idx_submission_student ON " + BANG_BAI_NOP + "(sinh_vien_id, bai_tap_id)");
        coSoDuLieu.execSQL("CREATE INDEX IF NOT EXISTS idx_personal_student ON " + BANG_VIEC_CA_NHAN + "(sinh_vien_id, han_nop)");
    }

    private boolean bangTonTai(SQLiteDatabase coSoDuLieu, String tenBang) {
        Cursor c = coSoDuLieu.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", new String[]{tenBang});
        boolean tonTai = c.moveToFirst();
        c.close();
        return tonTai;
    }
    private void themCotNeuChuaCo(SQLiteDatabase coSoDuLieu, String table, String column, String definition) {
        Cursor c = coSoDuLieu.rawQuery("PRAGMA table_info(" + table + ")", null);
        boolean exists = false;
        while (c.moveToNext()) if (column.equalsIgnoreCase(c.getString(c.getColumnIndexOrThrow("name")))) exists = true;
        c.close();
        if (!exists) coSoDuLieu.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
    }

    private void chuyenBaiTracNghiemCuSangLichSu(SQLiteDatabase coSoDuLieu) {
        coSoDuLieu.execSQL("INSERT OR IGNORE INTO " + BANG_LAN_LAM_TRAC_NGHIEM + " (bai_tap_id,sinh_vien_id,lan_thu,nop_luc,diem) "
                + "SELECT b.id,n.sinh_vien_id,1,n.nop_luc,COALESCE(n.diem,0) FROM " + BANG_BAI_NOP + " n JOIN " + BANG_BAI_TAP + " b ON b.id=n.bai_tap_id WHERE b.loai_bai='TRAC_NGHIEM'");
        coSoDuLieu.execSQL("INSERT OR IGNORE INTO " + BANG_DAP_AN_LAN_LAM + " (lan_lam_id,cau_hoi_id,dap_an_chon) "
                + "SELECT h.id,d.cau_hoi_id,d.dap_an_chon FROM " + BANG_DAP_AN_TRAC_NGHIEM + " d JOIN " + BANG_BAI_NOP + " n ON n.id=d.bai_nop_id JOIN " + BANG_LAN_LAM_TRAC_NGHIEM + " h ON h.bai_tap_id=n.bai_tap_id AND h.sinh_vien_id=n.sinh_vien_id AND h.lan_thu=1");
    }

    private void taoQuanTriVienMacDinh(SQLiteDatabase coSoDuLieu) {
        Cursor c = coSoDuLieu.rawQuery("SELECT id FROM " + BANG_TAI_KHOAN + " WHERE LOWER(email)=?", new String[]{"admin@gmail.com"});
        boolean exists = c.moveToFirst(); c.close();
        if (!exists) {
            ContentValues v = new ContentValues();
            v.put("email", "admin@gmail.com"); v.put("mat_khau", "admin123");
            v.put("vai_tro", "ADMIN"); v.put("trang_thai", 1); v.put("ho_ten", "Quản trị viên");
            v.put("ma_so", "ADMIN001");
            coSoDuLieu.insert(BANG_TAI_KHOAN, null, v);
        }
    }

    public boolean taoTaiKhoanBangQuanTri(int maTaiKhoanThucHien, String email, String matKhau, String vaiTro, String hoTen, String maSo) {
        if (!laQuanTriVien(maTaiKhoanThucHien) || (!"TEACHER".equals(vaiTro) && !"STUDENT".equals(vaiTro))) return false;
        ContentValues v = new ContentValues(); v.put("email", email.trim().toLowerCase(Locale.ROOT)); v.put("mat_khau", matKhau.trim());
        v.put("vai_tro", vaiTro); v.put("trang_thai", 1); v.put("ho_ten", hoTen.trim()); v.put("ma_so", maSo.trim().toUpperCase(Locale.ROOT));
        return getWritableDatabase().insert(BANG_TAI_KHOAN, null, v) != -1;
    }

    public boolean doiTrangThaiTaiKhoan(int maTaiKhoanThucHien, int maTaiKhoanDich, boolean dangHoatDong) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!laQuanTriVien(coSoDuLieu, maTaiKhoanThucHien) || maTaiKhoanThucHien == maTaiKhoanDich && !dangHoatDong) return false;
        Cursor c = coSoDuLieu.rawQuery("SELECT vai_tro FROM " + BANG_TAI_KHOAN + " WHERE id=?", new String[]{String.valueOf(maTaiKhoanDich)});
        if (!c.moveToFirst()) { c.close(); return false; }
        String vaiTro = c.getString(0); c.close();
        if ("ADMIN".equals(vaiTro) && !dangHoatDong) {
            c = coSoDuLieu.rawQuery("SELECT COUNT(*) FROM " + BANG_TAI_KHOAN + " WHERE vai_tro='ADMIN' AND trang_thai=1", null);
            boolean lastAdmin = c.moveToFirst() && c.getInt(0) <= 1; c.close();
            if (lastAdmin) return false;
        }
        ContentValues v = new ContentValues(); v.put("trang_thai", dangHoatDong ? 1 : 0);
        return coSoDuLieu.update(BANG_TAI_KHOAN, v, "id=?", new String[]{String.valueOf(maTaiKhoanDich)}) > 0;
    }

    public boolean datLaiMatKhau(int maTaiKhoanThucHien, int maTaiKhoanDich, String matKhau) {
        if (!laQuanTriVien(maTaiKhoanThucHien)) return false;
        ContentValues v = new ContentValues(); v.put("mat_khau", matKhau.trim());
        return getWritableDatabase().update(BANG_TAI_KHOAN, v, "id=? AND vai_tro<>'ADMIN'", new String[]{String.valueOf(maTaiKhoanDich)}) > 0;
    }

    public boolean taoMaKhoiPhuc(String email, String maXacNhan) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        Cursor c = coSoDuLieu.rawQuery("SELECT id FROM " + BANG_TAI_KHOAN + " WHERE LOWER(email)=? AND vai_tro IN ('TEACHER','STUDENT') AND trang_thai=1", new String[]{email.trim().toLowerCase(Locale.ROOT)});
        if (!c.moveToFirst()) { c.close(); return false; }
        int maTaiKhoan = c.getInt(0); c.close();
        ContentValues giaTri = new ContentValues(); giaTri.put("tai_khoan_id", maTaiKhoan);
        giaTri.put("ma_xac_nhan", maXacNhan); giaTri.put("het_han", System.currentTimeMillis() + 10 * 60 * 1000L);
        giaTri.put("so_lan_sai", 0);
        return coSoDuLieu.insertWithOnConflict(BANG_MA_KHOI_PHUC, null, giaTri, SQLiteDatabase.CONFLICT_REPLACE) != -1;
    }

    public void xoaMaKhoiPhuc(String email, String maXacNhan) {
        getWritableDatabase().delete(BANG_MA_KHOI_PHUC,
                "tai_khoan_id IN (SELECT id FROM " + BANG_TAI_KHOAN + " WHERE LOWER(email)=?) AND ma_xac_nhan=?",
                new String[]{email.trim().toLowerCase(Locale.ROOT), maXacNhan});
    }

    public boolean datLaiMatKhauBangMa(String email, String maXacNhan, String matKhauMoi) {
        if (matKhauMoi == null || matKhauMoi.trim().length() < 6) return false;
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        coSoDuLieu.beginTransaction();
        try {
            Cursor c = coSoDuLieu.rawQuery("SELECT m.tai_khoan_id,m.ma_xac_nhan,m.het_han,m.so_lan_sai FROM " + BANG_MA_KHOI_PHUC + " m JOIN " + BANG_TAI_KHOAN + " t ON t.id=m.tai_khoan_id WHERE LOWER(t.email)=? AND t.vai_tro IN ('TEACHER','STUDENT') AND t.trang_thai=1", new String[]{email.trim().toLowerCase(Locale.ROOT)});
            if (!c.moveToFirst()) { c.close(); return false; }
            int maTaiKhoan = c.getInt(0), soLanSai = c.getInt(3);
            String maDaLuu = c.getString(1); long hetHan = c.getLong(2); c.close();
            if (System.currentTimeMillis() > hetHan || soLanSai >= 5) {
                coSoDuLieu.delete(BANG_MA_KHOI_PHUC, "tai_khoan_id=?", new String[]{String.valueOf(maTaiKhoan)});
                coSoDuLieu.setTransactionSuccessful(); return false;
            }
            if (!maDaLuu.equals(maXacNhan)) {
                ContentValues sai = new ContentValues(); sai.put("so_lan_sai", soLanSai + 1);
                coSoDuLieu.update(BANG_MA_KHOI_PHUC, sai, "tai_khoan_id=?", new String[]{String.valueOf(maTaiKhoan)});
                coSoDuLieu.setTransactionSuccessful(); return false;
            }
            ContentValues moi = new ContentValues(); moi.put("mat_khau", matKhauMoi.trim());
            boolean daDoi = coSoDuLieu.update(BANG_TAI_KHOAN, moi, "id=?", new String[]{String.valueOf(maTaiKhoan)}) == 1;
            if (daDoi) coSoDuLieu.delete(BANG_MA_KHOI_PHUC, "tai_khoan_id=?", new String[]{String.valueOf(maTaiKhoan)});
            coSoDuLieu.setTransactionSuccessful(); return daDoi;
        } finally { coSoDuLieu.endTransaction(); }
    }

    public boolean taoLop(int maTaiKhoanThucHien, String maSo, String tenMon, String hocKy, String namHoc, int maGiaoVien) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!laQuanTriVien(coSoDuLieu, maTaiKhoanThucHien) || !laTaiKhoanHoatDong(coSoDuLieu, maGiaoVien, "TEACHER")) return false;
        ContentValues v = new ContentValues(); v.put("ma_lop", maSo.trim().toUpperCase(Locale.ROOT)); v.put("ten_hoc_phan", tenMon.trim());
        v.put("hoc_ky", hocKy.trim()); v.put("nam_hoc", namHoc.trim()); v.put("giao_vien_id", maGiaoVien);
        v.put("tao_luc", System.currentTimeMillis());
        return coSoDuLieu.insert(BANG_LOP_HOC_PHAN, null, v) != -1;
    }

    public boolean doiGiaoVien(int maTaiKhoanThucHien, int maLop, int maGiaoVien) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!laQuanTriVien(coSoDuLieu, maTaiKhoanThucHien) || !laTaiKhoanHoatDong(coSoDuLieu, maGiaoVien, "TEACHER")) return false;
        ContentValues v = new ContentValues(); v.put("giao_vien_id", maGiaoVien);
        return coSoDuLieu.update(BANG_LOP_HOC_PHAN, v, "id=? AND trang_thai='ACTIVE'", new String[]{String.valueOf(maLop)}) > 0;
    }

    public boolean themSinhVienVaoLop(int maTaiKhoanThucHien, int maLop, int maSinhVien) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!laQuanTriVien(coSoDuLieu, maTaiKhoanThucHien) || !laTaiKhoanHoatDong(coSoDuLieu, maSinhVien, "STUDENT") || !lopDangHoatDong(coSoDuLieu, maLop)) return false;
        ContentValues v = new ContentValues(); v.put("lop_id", maLop); v.put("sinh_vien_id", maSinhVien); v.put("tham_gia_luc", System.currentTimeMillis());
        return coSoDuLieu.insert(BANG_THANH_VIEN_LOP, null, v) != -1;
    }

    public int themNhieuSinhVienVaoLop(int maTaiKhoanThucHien, int maLop, ArrayList<Integer> danhSachSinhVien) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!laQuanTriVien(coSoDuLieu, maTaiKhoanThucHien) || !lopDangHoatDong(coSoDuLieu, maLop)) return 0;
        int soSinhVienDaThem = 0;
        coSoDuLieu.beginTransaction();
        try {
            for (Integer maSinhVien : danhSachSinhVien) {
                if (maSinhVien == null || !laTaiKhoanHoatDong(coSoDuLieu, maSinhVien, "STUDENT")) continue;
                ContentValues v = new ContentValues();
                v.put("lop_id", maLop); v.put("sinh_vien_id", maSinhVien); v.put("tham_gia_luc", System.currentTimeMillis());
                if (coSoDuLieu.insertWithOnConflict(BANG_THANH_VIEN_LOP, null, v, SQLiteDatabase.CONFLICT_IGNORE) != -1) soSinhVienDaThem++;
            }
            coSoDuLieu.setTransactionSuccessful();
        } finally { coSoDuLieu.endTransaction(); }
        return soSinhVienDaThem;
    }

    public boolean xoaSinhVienKhoiLop(int maTaiKhoanThucHien, int maLop, int maSinhVien) {
        if (!laQuanTriVien(maTaiKhoanThucHien) || !lopDangHoatDong(getReadableDatabase(), maLop)) return false;
        return getWritableDatabase().delete(BANG_THANH_VIEN_LOP, "lop_id=? AND sinh_vien_id=?", new String[]{String.valueOf(maLop), String.valueOf(maSinhVien)}) > 0;
    }

    public boolean luuTruLop(int maTaiKhoanThucHien, int maLop) {
        if (!laQuanTriVien(maTaiKhoanThucHien)) return false;
        ContentValues v = new ContentValues(); v.put("trang_thai", "ARCHIVED"); v.put("luu_tru_luc", System.currentTimeMillis());
        return getWritableDatabase().update(BANG_LOP_HOC_PHAN, v, "id=? AND trang_thai='ACTIVE'", new String[]{String.valueOf(maLop)}) > 0;
    }

    public boolean taoBaiTap(int maGiaoVien, int maLop, String tieuDe, String yeuCau, String tepUri, String tepTen, long hanNop) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!giaoVienPhuTrachLop(coSoDuLieu, maGiaoVien, maLop)) return false;
        ContentValues v = new ContentValues(); v.put("lop_id", maLop); v.put("tieu_de", tieuDe.trim());
        v.put("yeu_cau", yeuCau.trim()); v.put("tep_uri", tepUri); v.put("tep_ten", tepTen); v.put("loai_bai", "TU_LUAN"); v.put("han_nop", hanNop); v.put("nguoi_tao_id", maGiaoVien);
        v.put("tao_luc", System.currentTimeMillis()); v.put("cap_nhat_luc", System.currentTimeMillis());
        return coSoDuLieu.insert(BANG_BAI_TAP, null, v) != -1;
    }

    public boolean taoBaiTracNghiem(int maGiaoVien, int maLop, String tieuDe, String yeuCau,
                                    long hanNop, int soLanToiDa, ArrayList<CauHoiTracNghiem> danhSachCauHoi) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!giaoVienPhuTrachLop(coSoDuLieu, maGiaoVien, maLop) || soLanToiDa < 1 || soLanToiDa > 20 || !danhSachCauHoiHopLe(danhSachCauHoi)) return false;
        long bayTapId = -1;
        coSoDuLieu.beginTransaction();
        try {
            ContentValues baiTap = new ContentValues();
            baiTap.put("lop_id", maLop); baiTap.put("tieu_de", tieuDe.trim()); baiTap.put("yeu_cau", yeuCau.trim());
            baiTap.put("tep_uri", ""); baiTap.put("tep_ten", ""); baiTap.put("loai_bai", "TRAC_NGHIEM");
            baiTap.put("so_lan_lam", soLanToiDa);
            baiTap.put("han_nop", hanNop); baiTap.put("nguoi_tao_id", maGiaoVien);
            baiTap.put("tao_luc", System.currentTimeMillis()); baiTap.put("cap_nhat_luc", System.currentTimeMillis());
            bayTapId = coSoDuLieu.insert(BANG_BAI_TAP, null, baiTap);
            if (bayTapId == -1 || !chenDanhSachCauHoi(coSoDuLieu, (int) bayTapId, danhSachCauHoi)) return false;
            coSoDuLieu.setTransactionSuccessful();
        } catch (Exception e) {
            return false;
        } finally {
            coSoDuLieu.endTransaction();
        }
        return true;
    }

    public boolean suaBaiTracNghiem(int maGiaoVien, int maBaiTap, String tieuDe, String yeuCau,
                                    long hanNop, int soLanToiDa, ArrayList<CauHoiTracNghiem> danhSachCauHoi) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!giaoVienPhuTrachBaiTap(coSoDuLieu, maGiaoVien, maBaiTap) || soLanToiDa < 1 || soLanToiDa > 20 || !danhSachCauHoiHopLe(danhSachCauHoi)) return false;
        Cursor daNop = coSoDuLieu.rawQuery("SELECT id FROM " + BANG_BAI_NOP + " WHERE bai_tap_id=? LIMIT 1", new String[]{String.valueOf(maBaiTap)});
        boolean coBaiNop = daNop.moveToFirst(); daNop.close();
        if (coBaiNop) return false;
        coSoDuLieu.beginTransaction();
        try {
            ContentValues baiTap = new ContentValues(); baiTap.put("tieu_de", tieuDe.trim()); baiTap.put("yeu_cau", yeuCau.trim());
            baiTap.put("han_nop", hanNop); baiTap.put("so_lan_lam", soLanToiDa); baiTap.put("cap_nhat_luc", System.currentTimeMillis());
            if (coSoDuLieu.update(BANG_BAI_TAP, baiTap, "id=? AND loai_bai='TRAC_NGHIEM' AND trang_thai='ACTIVE'", new String[]{String.valueOf(maBaiTap)}) == 0) return false;
            coSoDuLieu.delete(BANG_CAU_HOI_TRAC_NGHIEM, "bai_tap_id=?", new String[]{String.valueOf(maBaiTap)});
            if (!chenDanhSachCauHoi(coSoDuLieu, maBaiTap, danhSachCauHoi)) return false;
            coSoDuLieu.setTransactionSuccessful();
        } catch (Exception e) {
            return false;
        } finally {
            coSoDuLieu.endTransaction();
        }
        return true;
    }

    public boolean capNhatSoLanLamTracNghiem(int maGiaoVien, int maBaiTap, int soLanToiDa) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (soLanToiDa < 1 || soLanToiDa > 20 || !giaoVienPhuTrachBaiTap(coSoDuLieu, maGiaoVien, maBaiTap)) return false;
        ContentValues giaTri = new ContentValues(); giaTri.put("so_lan_lam", soLanToiDa);
        return coSoDuLieu.update(BANG_BAI_TAP, giaTri, "id=? AND loai_bai='TRAC_NGHIEM' AND trang_thai='ACTIVE'", new String[]{String.valueOf(maBaiTap)}) > 0;
    }

    private boolean danhSachCauHoiHopLe(ArrayList<CauHoiTracNghiem> danhSachCauHoi) {
        if (danhSachCauHoi == null || danhSachCauHoi.isEmpty()) return false;
        for (CauHoiTracNghiem cauHoi : danhSachCauHoi) {
            if (cauHoi == null || cauHoi.layNoiDung().trim().isEmpty() || cauHoi.layDapAnDung() < 0 || cauHoi.layDapAnDung() > 3) return false;
            for (String luaChon : cauHoi.layLuaChon()) if (luaChon == null || luaChon.trim().isEmpty()) return false;
        }
        return true;
    }

    private boolean chenDanhSachCauHoi(SQLiteDatabase coSoDuLieu, int maBaiTap, ArrayList<CauHoiTracNghiem> danhSachCauHoi) {
        for (int i = 0; i < danhSachCauHoi.size(); i++) {
            CauHoiTracNghiem cauHoi = danhSachCauHoi.get(i);
            String[] luaChon = cauHoi.layLuaChon();
            ContentValues giaTri = new ContentValues(); giaTri.put("bai_tap_id", maBaiTap); giaTri.put("noi_dung", cauHoi.layNoiDung().trim());
            giaTri.put("lua_chon_a", luaChon[0].trim()); giaTri.put("lua_chon_b", luaChon[1].trim());
            giaTri.put("lua_chon_c", luaChon[2].trim()); giaTri.put("lua_chon_d", luaChon[3].trim());
            giaTri.put("dap_an_dung", cauHoi.layDapAnDung()); giaTri.put("thu_tu", i + 1);
            if (coSoDuLieu.insert(BANG_CAU_HOI_TRAC_NGHIEM, null, giaTri) == -1) return false;
        }
        return true;
    }

    public int demCauHoiTracNghiem(int maTaiKhoan, int maBaiTap) {
        ArrayList<CauHoiTracNghiem> cauHoi = layCauHoiTracNghiem(maTaiKhoan, maBaiTap);
        return cauHoi.size();
    }

    public int demSoLuotDaLam(int maSinhVien, int maBaiTap) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + BANG_LAN_LAM_TRAC_NGHIEM + " h JOIN " + BANG_BAI_TAP + " b ON b.id=h.bai_tap_id JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=b.lop_id JOIN " + BANG_THANH_VIEN_LOP + " m ON m.lop_id=l.id AND m.sinh_vien_id=h.sinh_vien_id JOIN " + BANG_TAI_KHOAN + " u ON u.id=h.sinh_vien_id AND u.vai_tro='STUDENT' AND u.trang_thai=1 WHERE h.bai_tap_id=? AND h.sinh_vien_id=? AND b.loai_bai='TRAC_NGHIEM' AND b.trang_thai='ACTIVE' AND l.trang_thai='ACTIVE'", new String[]{String.valueOf(maBaiTap), String.valueOf(maSinhVien)});
        int soLan = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return soLan;
    }

    /** Thông tin một lượt làm bài trắc nghiệm đã nộp của sinh viên. */
    public static final class LanLamTracNghiem {
        public final int id;
        public final int lanThu;
        public final long nopLuc;
        public final double diem;

        public LanLamTracNghiem(int id, int lanThu, long nopLuc, double diem) {
            this.id = id;
            this.lanThu = lanThu;
            this.nopLuc = nopLuc;
            this.diem = diem;
        }
    }

    /** Một câu hỏi cùng phương án sinh viên đã chọn trong một lượt làm (không chứa đáp án đúng). */
    public static final class ChiTietDapAnDaChon {
        public final int thuTu;
        public final String noiDung;
        public final String[] luaChon;
        public final int dapAnChon;

        public ChiTietDapAnDaChon(int thuTu, String noiDung, String a, String b, String c, String d, int dapAnChon) {
            this.thuTu = thuTu;
            this.noiDung = noiDung == null ? "" : noiDung;
            this.luaChon = new String[]{
                    a == null ? "" : a,
                    b == null ? "" : b,
                    c == null ? "" : c,
                    d == null ? "" : d
            };
            this.dapAnChon = dapAnChon;
        }
    }

    public ArrayList<LanLamTracNghiem> layLichSuLamTracNghiem(int maSinhVien, int maBaiTap) {
        ArrayList<LanLamTracNghiem> ketQua = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT h.id, h.lan_thu, h.nop_luc, h.diem " +
                        "FROM " + BANG_LAN_LAM_TRAC_NGHIEM + " h " +
                        "JOIN " + BANG_BAI_TAP + " b ON b.id=h.bai_tap_id " +
                        "JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=b.lop_id " +
                        "JOIN " + BANG_THANH_VIEN_LOP + " m ON m.lop_id=l.id AND m.sinh_vien_id=h.sinh_vien_id " +
                        "JOIN " + BANG_TAI_KHOAN + " u ON u.id=h.sinh_vien_id AND u.vai_tro='STUDENT' AND u.trang_thai=1 " +
                        "WHERE h.bai_tap_id=? AND h.sinh_vien_id=? AND b.loai_bai='TRAC_NGHIEM' AND b.trang_thai='ACTIVE' AND l.trang_thai='ACTIVE' " +
                        "ORDER BY h.lan_thu ASC",
                new String[]{String.valueOf(maBaiTap), String.valueOf(maSinhVien)});
        while (c.moveToNext()) {
            ketQua.add(new LanLamTracNghiem(c.getInt(0), c.getInt(1), c.getLong(2), c.getDouble(3)));
        }
        c.close();
        return ketQua;
    }

    public ArrayList<ChiTietDapAnDaChon> layDapAnDaChonCuaLanLam(int maSinhVien, int maLanLam) {
        ArrayList<ChiTietDapAnDaChon> ketQua = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT q.thu_tu, q.noi_dung, q.lua_chon_a, q.lua_chon_b, q.lua_chon_c, q.lua_chon_d, d.dap_an_chon " +
                        "FROM " + BANG_DAP_AN_LAN_LAM + " d " +
                        "JOIN " + BANG_LAN_LAM_TRAC_NGHIEM + " h ON h.id=d.lan_lam_id " +
                        "JOIN " + BANG_CAU_HOI_TRAC_NGHIEM + " q ON q.id=d.cau_hoi_id " +
                        "JOIN " + BANG_BAI_TAP + " b ON b.id=h.bai_tap_id " +
                        "JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=b.lop_id " +
                        "JOIN " + BANG_THANH_VIEN_LOP + " m ON m.lop_id=l.id AND m.sinh_vien_id=h.sinh_vien_id " +
                        "JOIN " + BANG_TAI_KHOAN + " u ON u.id=h.sinh_vien_id AND u.vai_tro='STUDENT' AND u.trang_thai=1 " +
                        "WHERE h.id=? AND h.sinh_vien_id=? AND b.loai_bai='TRAC_NGHIEM' AND b.trang_thai='ACTIVE' AND l.trang_thai='ACTIVE' " +
                        "ORDER BY q.thu_tu ASC",
                new String[]{String.valueOf(maLanLam), String.valueOf(maSinhVien)});
        while (c.moveToNext()) {
            ketQua.add(new ChiTietDapAnDaChon(
                    c.getInt(0), c.getString(1), c.getString(2), c.getString(3),
                    c.getString(4), c.getString(5), c.getInt(6)));
        }
        c.close();
        return ketQua;
    }

    public ArrayList<CauHoiTracNghiem> layCauHoiTracNghiem(int maTaiKhoan, int maBaiTap) {
        ArrayList<CauHoiTracNghiem> danhSachCauHoi = new ArrayList<>();
        SQLiteDatabase coSoDuLieu = getReadableDatabase();
        Cursor taiKhoan = coSoDuLieu.rawQuery("SELECT vai_tro FROM " + BANG_TAI_KHOAN + " WHERE id=? AND trang_thai=1", new String[]{String.valueOf(maTaiKhoan)});
        if (!taiKhoan.moveToFirst()) { taiKhoan.close(); return danhSachCauHoi; }
        String vaiTro = taiKhoan.getString(0); taiKhoan.close();
        String sql;
        if ("TEACHER".equals(vaiTro)) {
            sql = "SELECT q.id,q.thu_tu,q.noi_dung,q.lua_chon_a,q.lua_chon_b,q.lua_chon_c,q.lua_chon_d,q.dap_an_dung FROM " + BANG_CAU_HOI_TRAC_NGHIEM + " q JOIN " + BANG_BAI_TAP + " b ON b.id=q.bai_tap_id JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=b.lop_id WHERE b.id=? AND b.loai_bai='TRAC_NGHIEM' AND l.giao_vien_id=? AND l.trang_thai='ACTIVE' AND b.trang_thai='ACTIVE' ORDER BY q.thu_tu";
        } else if ("STUDENT".equals(vaiTro)) {
            sql = "SELECT q.id,q.thu_tu,q.noi_dung,q.lua_chon_a,q.lua_chon_b,q.lua_chon_c,q.lua_chon_d,q.dap_an_dung FROM " + BANG_CAU_HOI_TRAC_NGHIEM + " q JOIN " + BANG_BAI_TAP + " b ON b.id=q.bai_tap_id JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=b.lop_id JOIN " + BANG_THANH_VIEN_LOP + " m ON m.lop_id=l.id WHERE b.id=? AND b.loai_bai='TRAC_NGHIEM' AND m.sinh_vien_id=? AND l.trang_thai='ACTIVE' AND b.trang_thai='ACTIVE' ORDER BY q.thu_tu";
        } else return danhSachCauHoi;
        Cursor c = coSoDuLieu.rawQuery(sql, new String[]{String.valueOf(maBaiTap), String.valueOf(maTaiKhoan)});
        while (c.moveToNext()) danhSachCauHoi.add(new CauHoiTracNghiem(c.getInt(0), c.getInt(1), c.getString(2), c.getString(3), c.getString(4), c.getString(5), c.getString(6), c.getInt(7)));
        c.close();
        return danhSachCauHoi;
    }

    public boolean nopBaiTracNghiem(int maSinhVien, int maBaiTap, ArrayList<Integer> dapAnDaChon) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!laTaiKhoanHoatDong(coSoDuLieu, maSinhVien, "STUDENT") || dapAnDaChon == null || dapAnDaChon.isEmpty()) return false;
        coSoDuLieu.beginTransaction();
        try {
            Cursor baiTap = coSoDuLieu.rawQuery("SELECT b.han_nop,b.so_lan_lam,n.id,n.trang_thai FROM " + BANG_BAI_TAP + " b JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=b.lop_id AND l.trang_thai='ACTIVE' JOIN " + BANG_THANH_VIEN_LOP + " m ON m.lop_id=l.id JOIN " + BANG_TAI_KHOAN + " u ON u.id=m.sinh_vien_id AND u.vai_tro='STUDENT' AND u.trang_thai=1 LEFT JOIN " + BANG_BAI_NOP + " n ON n.bai_tap_id=b.id AND n.sinh_vien_id=m.sinh_vien_id WHERE b.id=? AND m.sinh_vien_id=? AND b.loai_bai='TRAC_NGHIEM' AND b.trang_thai='ACTIVE'", new String[]{String.valueOf(maBaiTap), String.valueOf(maSinhVien)});
            if (!baiTap.moveToFirst()) { baiTap.close(); return false; }
            long hanNop = baiTap.getLong(0); int soLanToiDa = baiTap.getInt(1); boolean daNop = !baiTap.isNull(2);
            baiTap.close();
            Cursor demLuot = coSoDuLieu.rawQuery("SELECT COUNT(*) FROM " + BANG_LAN_LAM_TRAC_NGHIEM + " WHERE bai_tap_id=? AND sinh_vien_id=?", new String[]{String.valueOf(maBaiTap), String.valueOf(maSinhVien)});
            int soLuotDaLam = demLuot.moveToFirst() ? demLuot.getInt(0) : 0; demLuot.close();
            long hienTai = System.currentTimeMillis();
            boolean duocNop = soLuotDaLam < soLanToiDa && (!daNop || hienTai < hanNop);
            if (!duocNop) return false;

            Cursor cauHoi = coSoDuLieu.rawQuery("SELECT id,dap_an_dung FROM " + BANG_CAU_HOI_TRAC_NGHIEM + " WHERE bai_tap_id=? ORDER BY thu_tu", new String[]{String.valueOf(maBaiTap)});
            ArrayList<Integer> maCauHoi = new ArrayList<>(); ArrayList<Integer> dapAnDung = new ArrayList<>();
            while (cauHoi.moveToNext()) { maCauHoi.add(cauHoi.getInt(0)); dapAnDung.add(cauHoi.getInt(1)); }
            cauHoi.close();
            if (maCauHoi.isEmpty() || maCauHoi.size() != dapAnDaChon.size()) return false;
            int soCauDung = 0;
            for (int i = 0; i < dapAnDaChon.size(); i++) {
                Integer luaChon = dapAnDaChon.get(i);
                if (luaChon == null || luaChon < 0 || luaChon > 3) return false;
                if (luaChon.equals(dapAnDung.get(i))) soCauDung++;
            }
            double diem = Math.round(soCauDung * 1000.0 / maCauHoi.size()) / 100.0;
            int lanThu = soLuotDaLam + 1;
            ContentValues lanLam = new ContentValues(); lanLam.put("bai_tap_id", maBaiTap); lanLam.put("sinh_vien_id", maSinhVien);
            lanLam.put("lan_thu", lanThu); lanLam.put("nop_luc", hienTai); lanLam.put("diem", diem);
            long lanLamId = coSoDuLieu.insert(BANG_LAN_LAM_TRAC_NGHIEM, null, lanLam);
            if (lanLamId == -1) return false;
            for (int i = 0; i < maCauHoi.size(); i++) {
                ContentValues dapAnCu = new ContentValues(); dapAnCu.put("lan_lam_id", lanLamId);
                dapAnCu.put("cau_hoi_id", maCauHoi.get(i)); dapAnCu.put("dap_an_chon", dapAnDaChon.get(i));
                if (coSoDuLieu.insert(BANG_DAP_AN_LAN_LAM, null, dapAnCu) == -1) return false;
            }
            ContentValues baiNop = new ContentValues(); baiNop.put("bai_tap_id", maBaiTap); baiNop.put("sinh_vien_id", maSinhVien);
            baiNop.put("noi_dung", ""); baiNop.put("tep_uri", ""); baiNop.put("tep_ten", ""); baiNop.put("nop_luc", hienTai);
            baiNop.put("trang_thai", hienTai > hanNop ? "LATE" : "GRADED"); baiNop.put("diem", diem);
            baiNop.put("nhan_xet", "Điểm được chấm tự động theo đáp án trắc nghiệm."); baiNop.put("danh_gia_luc", hienTai);
            long baiNopId = coSoDuLieu.insertWithOnConflict(BANG_BAI_NOP, null, baiNop, SQLiteDatabase.CONFLICT_REPLACE);
            if (baiNopId == -1) return false;
            for (int i = 0; i < maCauHoi.size(); i++) {
                ContentValues dapAn = new ContentValues(); dapAn.put("bai_nop_id", baiNopId); dapAn.put("cau_hoi_id", maCauHoi.get(i)); dapAn.put("dap_an_chon", dapAnDaChon.get(i));
                if (coSoDuLieu.insert(BANG_DAP_AN_TRAC_NGHIEM, null, dapAn) == -1) return false;
            }
            coSoDuLieu.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            coSoDuLieu.endTransaction();
        }
    }

    public boolean suaBaiTap(int maGiaoVien, int maBaiTap, String tieuDe, String yeuCau, String tepUri, String tepTen, long hanNop) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!giaoVienPhuTrachBaiTap(coSoDuLieu, maGiaoVien, maBaiTap)) return false;
        ContentValues v = new ContentValues(); v.put("tieu_de", tieuDe.trim()); v.put("yeu_cau", yeuCau.trim());
        v.put("tep_uri", tepUri); v.put("tep_ten", tepTen);
        v.put("han_nop", hanNop); v.put("cap_nhat_luc", System.currentTimeMillis());
        return coSoDuLieu.update(BANG_BAI_TAP, v, "id=? AND trang_thai='ACTIVE'", new String[]{String.valueOf(maBaiTap)}) > 0;
    }

    public boolean thuHoiBaiTap(int maGiaoVien, int maBaiTap) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!giaoVienPhuTrachBaiTap(coSoDuLieu, maGiaoVien, maBaiTap)) return false;
        ContentValues v = new ContentValues(); v.put("trang_thai", "WITHDRAWN"); v.put("cap_nhat_luc", System.currentTimeMillis());
        return coSoDuLieu.update(BANG_BAI_TAP, v, "id=?", new String[]{String.valueOf(maBaiTap)}) > 0;
    }

    public boolean nopBai(int maSinhVien, int maBaiTap, String cauTraLoi, String uriTep, String tenTep) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        Cursor c = coSoDuLieu.rawQuery("SELECT a.han_nop,s.trang_thai,a.loai_bai FROM " + BANG_BAI_TAP + " a JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=a.lop_id AND l.trang_thai='ACTIVE' JOIN " + BANG_THANH_VIEN_LOP + " m ON m.lop_id=a.lop_id JOIN " + BANG_TAI_KHOAN + " u ON u.id=m.sinh_vien_id AND u.vai_tro='STUDENT' AND u.trang_thai=1 LEFT JOIN " + BANG_BAI_NOP + " s ON s.bai_tap_id=a.id AND s.sinh_vien_id=m.sinh_vien_id WHERE a.id=? AND m.sinh_vien_id=? AND a.trang_thai='ACTIVE'", new String[]{String.valueOf(maBaiTap), String.valueOf(maSinhVien)});
        if (!c.moveToFirst()) { c.close(); return false; }
        long due = c.getLong(0); String trangThaiCu = c.getString(1), loaiBai = c.getString(2); c.close();
        if (!"TU_LUAN".equals(loaiBai)) return false;
        long now = System.currentTimeMillis();
        boolean duocNop = trangThaiCu == null || "RESUBMIT".equals(trangThaiCu)
                || now < due && ("SUBMITTED".equals(trangThaiCu) || "LATE".equals(trangThaiCu) || "GRADED".equals(trangThaiCu));
        if (!duocNop || cauTraLoi.trim().isEmpty() && uriTep.isEmpty()) return false;
        ContentValues v = new ContentValues(); v.put("bai_tap_id", maBaiTap); v.put("sinh_vien_id", maSinhVien);
        v.put("noi_dung", cauTraLoi); v.put("tep_uri", uriTep); v.put("tep_ten", tenTep); v.put("nop_luc", now);
        v.put("trang_thai", now > due ? "LATE" : "SUBMITTED"); v.putNull("diem"); v.put("nhan_xet", ""); v.putNull("danh_gia_luc");
        return coSoDuLieu.insertWithOnConflict(BANG_BAI_NOP, null, v, SQLiteDatabase.CONFLICT_REPLACE) != -1;
    }

    public boolean danhGiaBaiNop(int maGiaoVien, int maBaiNop, double diem, String nhanXet, boolean yeuCauNopLai) {
        SQLiteDatabase coSoDuLieu = getWritableDatabase();
        if (!laTaiKhoanHoatDong(coSoDuLieu, maGiaoVien, "TEACHER")) return false;
        if (!yeuCauNopLai && (Double.isNaN(diem) || Double.isInfinite(diem) || diem < 0 || diem > 10)) return false;
        Cursor c = coSoDuLieu.rawQuery("SELECT s.id FROM " + BANG_BAI_NOP + " s JOIN " + BANG_BAI_TAP + " a ON a.id=s.bai_tap_id AND a.trang_thai='ACTIVE' AND a.loai_bai='TU_LUAN' JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=a.lop_id AND l.trang_thai='ACTIVE' WHERE s.id=? AND l.giao_vien_id=?", new String[]{String.valueOf(maBaiNop), String.valueOf(maGiaoVien)});
        boolean allowed = c.moveToFirst(); c.close(); if (!allowed) return false;
        ContentValues v = new ContentValues(); v.put("trang_thai", yeuCauNopLai ? "RESUBMIT" : "GRADED"); v.put("nhan_xet", nhanXet);
        if (yeuCauNopLai) v.putNull("diem"); else v.put("diem", diem);
        v.put("danh_gia_luc", System.currentTimeMillis());
        return coSoDuLieu.update(BANG_BAI_NOP, v, "id=?", new String[]{String.valueOf(maBaiNop)}) > 0;
    }

    public long taoViecCaNhan(int maSinhVien, String tenMon, String tieuDe, String note, long due, String mucUuTien) {
        if (!laTaiKhoanHoatDong(getReadableDatabase(), maSinhVien, "STUDENT")) return -1;
        ContentValues v = new ContentValues(); v.put("sinh_vien_id", maSinhVien); v.put("ten_mon", tenMon); v.put("tieu_de", tieuDe);
        v.put("ghi_chu", note); v.put("han_nop", due); v.put("uu_tien", mucUuTien); v.put("tao_luc", System.currentTimeMillis());
        return getWritableDatabase().insert(BANG_VIEC_CA_NHAN, null, v);
    }

    public boolean suaViecCaNhan(int maSinhVien, int maViecCaNhan, String tenMon, String tieuDe, String note, long due, String mucUuTien, String trangThai) {
        if (!laTaiKhoanHoatDong(getReadableDatabase(), maSinhVien, "STUDENT")) return false;
        ContentValues v = new ContentValues(); v.put("ten_mon", tenMon); v.put("tieu_de", tieuDe); v.put("ghi_chu", note);
        v.put("han_nop", due); v.put("uu_tien", mucUuTien); v.put("trang_thai", trangThai);
        return getWritableDatabase().update(BANG_VIEC_CA_NHAN, v, "id=? AND sinh_vien_id=?", new String[]{String.valueOf(maViecCaNhan), String.valueOf(maSinhVien)}) > 0;
    }

    public boolean xoaViecCaNhan(int maSinhVien, int maViecCaNhan) {
        if (!laTaiKhoanHoatDong(getReadableDatabase(), maSinhVien, "STUDENT")) return false;
        return getWritableDatabase().delete(BANG_VIEC_CA_NHAN, "id=? AND sinh_vien_id=?", new String[]{String.valueOf(maViecCaNhan), String.valueOf(maSinhVien)}) > 0;
    }

    public TaiKhoan kiemTraDangNhap(String email, String matKhau) {
        Cursor c = getReadableDatabase().rawQuery("SELECT id,email,mat_khau,vai_tro,trang_thai FROM " + BANG_TAI_KHOAN + " WHERE LOWER(email)=? AND mat_khau=?", new String[]{email.trim().toLowerCase(Locale.ROOT), matKhau.trim()});
        TaiKhoan account = docTaiKhoan(c); c.close(); return account;
    }

    public TaiKhoan layTaiKhoanTheoId(int id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT id,email,mat_khau,vai_tro,trang_thai FROM " + BANG_TAI_KHOAN + " WHERE id=?", new String[]{String.valueOf(id)});
        TaiKhoan account = docTaiKhoan(c); c.close(); return account;
    }

    private TaiKhoan docTaiKhoan(Cursor c) {
        TaiKhoan a = null;
        if (c.moveToFirst()) a = new TaiKhoan(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getInt(4));
        return a;
    }

    public Cursor layDanhSachTaiKhoan() { return getReadableDatabase().rawQuery("SELECT id,email,vai_tro,trang_thai,ho_ten,ma_so FROM " + BANG_TAI_KHOAN + " ORDER BY vai_tro,ho_ten,email", null); }
    public Cursor layGiaoVienHoatDong() { return getReadableDatabase().rawQuery("SELECT id,ho_ten,email FROM " + BANG_TAI_KHOAN + " WHERE vai_tro='TEACHER' AND trang_thai=1 ORDER BY ho_ten,email", null); }
    public Cursor laySinhVienHoatDong() { return getReadableDatabase().rawQuery("SELECT id,ho_ten,email,ma_so FROM " + BANG_TAI_KHOAN + " WHERE vai_tro='STUDENT' AND trang_thai=1 ORDER BY ho_ten,email", null); }

    /** Gói dữ liệu bảng điểm của một bài tập trắc nghiệm để xuất Excel. */
    public static final class DuLieuXuatBaiTracNghiem {
        public final String maLop, tenHocPhan, tieuDeBai;
        public final int soLuotToiDa;
        public final ArrayList<XuatExcelDiem.DongDiemBai> danhSach;

        public DuLieuXuatBaiTracNghiem(String maLop, String tenHocPhan, String tieuDeBai,
                                       int soLuotToiDa, ArrayList<XuatExcelDiem.DongDiemBai> danhSach) {
            this.maLop = maLop;
            this.tenHocPhan = tenHocPhan;
            this.tieuDeBai = tieuDeBai;
            this.soLuotToiDa = soLuotToiDa;
            this.danhSach = danhSach;
        }
    }

    /** Gói dữ liệu tổng hợp điểm các bài trắc nghiệm trong một lớp/môn học để xuất Excel. */
    public static final class DuLieuXuatMonTracNghiem {
        public final String maLop, tenHocPhan;
        public final ArrayList<String> tenCacBai;
        public final ArrayList<XuatExcelDiem.DongDiemMon> danhSach;

        public DuLieuXuatMonTracNghiem(String maLop, String tenHocPhan, ArrayList<String> tenCacBai,
                                       ArrayList<XuatExcelDiem.DongDiemMon> danhSach) {
            this.maLop = maLop;
            this.tenHocPhan = tenHocPhan;
            this.tenCacBai = tenCacBai;
            this.danhSach = danhSach;
        }
    }

    public DuLieuXuatBaiTracNghiem layDuLieuXuatDiemBaiTracNghiem(int maGiaoVien, int maBaiTap, boolean chiSinhVienDaLam) {
        SQLiteDatabase db = getReadableDatabase();
        if (!laTaiKhoanHoatDong(db, maGiaoVien, "TEACHER")) return null;
        Cursor b = db.rawQuery(
                "SELECT b.lop_id, l.ma_lop, l.ten_hoc_phan, b.tieu_de, b.so_lan_lam " +
                        "FROM " + BANG_BAI_TAP + " b " +
                        "JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=b.lop_id " +
                        "WHERE b.id=? AND l.giao_vien_id=? AND l.trang_thai='ACTIVE' AND b.trang_thai='ACTIVE' AND b.loai_bai='TRAC_NGHIEM'",
                new String[]{String.valueOf(maBaiTap), String.valueOf(maGiaoVien)});
        if (!b.moveToFirst()) {
            b.close();
            return null;
        }
        int maLop = b.getInt(0);
        String maLopStr = b.getString(1);
        String tenHocPhan = b.getString(2);
        String tieuDeBai = b.getString(3);
        int soLuotToiDa = Math.max(1, b.getInt(4));
        b.close();

        SimpleDateFormat dinhDangGio = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        ArrayList<XuatExcelDiem.DongDiemBai> danhSach = new ArrayList<>();
        Cursor c = db.rawQuery(
                "SELECT a.ma_so, a.ho_ten, a.email, s.id, s.trang_thai, s.diem, s.nop_luc, " +
                        "(SELECT COUNT(*) FROM " + BANG_LAN_LAM_TRAC_NGHIEM + " h WHERE h.bai_tap_id=? AND h.sinh_vien_id=m.sinh_vien_id), " +
                        "(SELECT MAX(h.diem) FROM " + BANG_LAN_LAM_TRAC_NGHIEM + " h WHERE h.bai_tap_id=? AND h.sinh_vien_id=m.sinh_vien_id) " +
                        "FROM " + BANG_THANH_VIEN_LOP + " m " +
                        "JOIN " + BANG_TAI_KHOAN + " a ON a.id=m.sinh_vien_id " +
                        "LEFT JOIN " + BANG_BAI_NOP + " s ON s.sinh_vien_id=m.sinh_vien_id AND s.bai_tap_id=? " +
                        "WHERE m.lop_id=? ORDER BY a.ho_ten, a.email",
                new String[]{String.valueOf(maBaiTap), String.valueOf(maBaiTap), String.valueOf(maBaiTap), String.valueOf(maLop)});
        while (c.moveToNext()) {
            boolean daNop = !c.isNull(3);
            if (chiSinhVienDaLam && !daNop) continue;
            String maSo = c.isNull(0) ? "" : c.getString(0);
            String hoTen = c.isNull(1) ? "" : c.getString(1);
            String email = c.isNull(2) ? "" : c.getString(2);
            if (hoTen.trim().isEmpty()) hoTen = email;
            String trangThaiRaw = c.isNull(4) ? null : c.getString(4);
            String trangThai = !daNop ? "Chưa làm"
                    : ("LATE".equals(trangThaiRaw) ? "Nộp trễ" : "Đã hoàn thành");
            Double diemHienTai = c.isNull(5) ? null : Double.valueOf(c.getDouble(5));
            String thoiGianNop = (!daNop || c.isNull(6)) ? "" : dinhDangGio.format(new Date(c.getLong(6)));
            int soLuotDaLam = c.isNull(7) ? 0 : c.getInt(7);
            if (daNop && soLuotDaLam == 0) soLuotDaLam = 1;
            Double diemCaoNhat = c.isNull(8) ? diemHienTai : Double.valueOf(c.getDouble(8));
            danhSach.add(new XuatExcelDiem.DongDiemBai(
                    maSo, hoTen, email, trangThai, soLuotDaLam, soLuotToiDa, diemHienTai, diemCaoNhat, thoiGianNop));
        }
        c.close();
        return new DuLieuXuatBaiTracNghiem(maLopStr, tenHocPhan, tieuDeBai, soLuotToiDa, danhSach);
    }

    public DuLieuXuatMonTracNghiem layDuLieuXuatDiemMonTracNghiem(int maGiaoVien, int maLop, boolean chiSinhVienDaLam) {
        SQLiteDatabase db = getReadableDatabase();
        if (!giaoVienPhuTrachLop(db, maGiaoVien, maLop)) return null;
        Cursor lop = db.rawQuery(
                "SELECT ma_lop, ten_hoc_phan FROM " + BANG_LOP_HOC_PHAN + " WHERE id=? AND giao_vien_id=? AND trang_thai='ACTIVE'",
                new String[]{String.valueOf(maLop), String.valueOf(maGiaoVien)});
        if (!lop.moveToFirst()) {
            lop.close();
            return null;
        }
        String maLopStr = lop.getString(0);
        String tenHocPhan = lop.getString(1);
        lop.close();

        ArrayList<Integer> idCacBai = new ArrayList<>();
        ArrayList<String> tenCacBai = new ArrayList<>();
        Cursor bai = db.rawQuery(
                "SELECT id, tieu_de FROM " + BANG_BAI_TAP + " WHERE lop_id=? AND trang_thai='ACTIVE' AND loai_bai='TRAC_NGHIEM' ORDER BY tao_luc, id",
                new String[]{String.valueOf(maLop)});
        while (bai.moveToNext()) {
            idCacBai.add(bai.getInt(0));
            tenCacBai.add(bai.getString(1));
        }
        bai.close();

        Map<String, Double> bangDiem = new HashMap<>();
        Cursor nop = db.rawQuery(
                "SELECT s.sinh_vien_id, s.bai_tap_id, s.diem " +
                        "FROM " + BANG_BAI_NOP + " s " +
                        "JOIN " + BANG_BAI_TAP + " b ON b.id=s.bai_tap_id " +
                        "WHERE b.lop_id=? AND b.trang_thai='ACTIVE' AND b.loai_bai='TRAC_NGHIEM' AND s.diem IS NOT NULL",
                new String[]{String.valueOf(maLop)});
        while (nop.moveToNext()) {
            bangDiem.put(nop.getInt(0) + ":" + nop.getInt(1), nop.getDouble(2));
        }
        nop.close();

        ArrayList<XuatExcelDiem.DongDiemMon> danhSach = new ArrayList<>();
        Cursor sv = db.rawQuery(
                "SELECT a.id, a.ma_so, a.ho_ten, a.email " +
                        "FROM " + BANG_THANH_VIEN_LOP + " m " +
                        "JOIN " + BANG_TAI_KHOAN + " a ON a.id=m.sinh_vien_id " +
                        "WHERE m.lop_id=? ORDER BY a.ho_ten, a.email",
                new String[]{String.valueOf(maLop)});
        while (sv.moveToNext()) {
            int svId = sv.getInt(0);
            String maSo = sv.isNull(1) ? "" : sv.getString(1);
            String hoTen = sv.isNull(2) ? "" : sv.getString(2);
            String email = sv.isNull(3) ? "" : sv.getString(3);
            if (hoTen.trim().isEmpty()) hoTen = email;

            ArrayList<Double> diemTheoBai = new ArrayList<>();
            int soBaiDaLam = 0;
            double tong = 0.0;
            for (Integer baiId : idCacBai) {
                Double diem = bangDiem.get(svId + ":" + baiId);
                diemTheoBai.add(diem);
                if (diem != null) {
                    soBaiDaLam++;
                    tong += diem;
                }
            }
            if (chiSinhVienDaLam && soBaiDaLam == 0) continue;
            Double diemTb = soBaiDaLam > 0 ? Double.valueOf(Math.round((tong / soBaiDaLam) * 100.0) / 100.0) : null;
            danhSach.add(new XuatExcelDiem.DongDiemMon(maSo, hoTen, email, diemTheoBai, soBaiDaLam, diemTb));
        }
        sv.close();
        return new DuLieuXuatMonTracNghiem(maLopStr, tenHocPhan, tenCacBai, danhSach);
    }

    private boolean laQuanTriVien(int id) { return laQuanTriVien(getReadableDatabase(), id); }
    private boolean laQuanTriVien(SQLiteDatabase coSoDuLieu, int id) { return laTaiKhoanHoatDong(coSoDuLieu, id, "ADMIN"); }
    private boolean laTaiKhoanHoatDong(SQLiteDatabase coSoDuLieu, int id, String vaiTro) {
        Cursor c = coSoDuLieu.rawQuery("SELECT id FROM " + BANG_TAI_KHOAN + " WHERE id=? AND vai_tro=? AND trang_thai=1", new String[]{String.valueOf(id), vaiTro});
        boolean ok = c.moveToFirst(); c.close(); return ok;
    }
    private boolean lopDangHoatDong(SQLiteDatabase coSoDuLieu, int maLop) {
        Cursor c = coSoDuLieu.rawQuery("SELECT id FROM " + BANG_LOP_HOC_PHAN + " WHERE id=? AND trang_thai='ACTIVE'", new String[]{String.valueOf(maLop)});
        boolean ok = c.moveToFirst(); c.close(); return ok;
    }
    private boolean giaoVienPhuTrachLop(SQLiteDatabase coSoDuLieu, int maGiaoVien, int maLop) {
        if (!laTaiKhoanHoatDong(coSoDuLieu, maGiaoVien, "TEACHER")) return false;
        Cursor c = coSoDuLieu.rawQuery("SELECT id FROM " + BANG_LOP_HOC_PHAN + " WHERE id=? AND giao_vien_id=? AND trang_thai='ACTIVE'", new String[]{String.valueOf(maLop), String.valueOf(maGiaoVien)});
        boolean ok = c.moveToFirst(); c.close(); return ok;
    }
    private boolean giaoVienPhuTrachBaiTap(SQLiteDatabase coSoDuLieu, int maGiaoVien, int maBaiTap) {
        if (!laTaiKhoanHoatDong(coSoDuLieu, maGiaoVien, "TEACHER")) return false;
        Cursor c = coSoDuLieu.rawQuery("SELECT a.id FROM " + BANG_BAI_TAP + " a JOIN " + BANG_LOP_HOC_PHAN + " l ON l.id=a.lop_id WHERE a.id=? AND l.giao_vien_id=? AND l.trang_thai='ACTIVE'", new String[]{String.valueOf(maBaiTap), String.valueOf(maGiaoVien)});
        boolean ok = c.moveToFirst(); c.close(); return ok;
    }
}
