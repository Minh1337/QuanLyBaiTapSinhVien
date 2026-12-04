package com.example.quanlybaitapsinhvien;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class TroLyActivity extends AppCompatActivity {
    private DatabaseHelper coSoDuLieu;
    private TroLyFaq troLy;
    private LinearLayout danhSachTinNhan;
    private ScrollView cuonTinNhan;
    private EditText oCauHoi;
    private final ArrayList<String> noiDung = new ArrayList<>();
    private final ArrayList<Integer> nguoiGui = new ArrayList<>();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        coSoDuLieu = new DatabaseHelper(this);
        SessionManager phien = new SessionManager(this);
        TaiKhoan taiKhoan = phien.daDangNhap() ? coSoDuLieu.layTaiKhoanTheoId(phien.layUserId()) : null;
        if (taiKhoan == null || taiKhoan.getTrangThai() != 1 ||
                !("ADMIN".equals(taiKhoan.getVaiTro()) || "TEACHER".equals(taiKhoan.getVaiTro()) || "STUDENT".equals(taiKhoan.getVaiTro()))) {
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_tro_ly);
        troLy = new TroLyFaq(coSoDuLieu, taiKhoan.getId(), taiKhoan.getVaiTro());
        danhSachTinNhan = findViewById(R.id.danhSachTinNhan);
        cuonTinNhan = findViewById(R.id.cuonTinNhan);
        oCauHoi = findViewById(R.id.oCauHoiTroLy);
        findViewById(R.id.nutQuayLaiTroLy).setOnClickListener(v -> finish());
        findViewById(R.id.nutGuiCauHoi).setOnClickListener(v -> guiCauHoi(oCauHoi.getText().toString()));
        oCauHoi.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEND) return false;
            guiCauHoi(oCauHoi.getText().toString());
            return true;
        });

        String tenVaiTro = "ADMIN".equals(taiKhoan.getVaiTro()) ? "quản trị viên" :
                "TEACHER".equals(taiKhoan.getVaiTro()) ? "giáo viên" : "sinh viên";
        ((TextView) findViewById(R.id.nhanPhamViTroLy)).setText(
                "Thông tin dành cho " + tenVaiTro + " · Dữ liệu lớp và bài tập chỉ có trên thiết bị này");
        LinearLayout goiY = findViewById(R.id.goiYCauHoi);
        for (String cauHoi : troLy.layCauHoiGoiY()) {
            TextView nut = new TextView(this);
            nut.setText(cauHoi);
            nut.setTextColor(getColor(R.color.blue_primary));
            nut.setTextSize(12);
            nut.setGravity(Gravity.CENTER);
            nut.setPadding(dp(12), dp(9), dp(12), dp(9));
            nut.setBackgroundResource(R.drawable.bg_chatbot_chip);
            nut.setClickable(true);
            nut.setFocusable(true);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.setMarginEnd(dp(8));
            goiY.addView(nut, p);
            nut.setOnClickListener(v -> guiCauHoi(cauHoi));
        }

        if (state != null && state.getStringArrayList("noi_dung") != null) {
            ArrayList<String> cu = state.getStringArrayList("noi_dung");
            ArrayList<Integer> ben = state.getIntegerArrayList("nguoi_gui");
            if (ben != null && cu.size() == ben.size()) {
                for (int i = 0; i < cu.size(); i++) themTinNhan(cu.get(i), ben.get(i) == 1);
            }
        }
        if (noiDung.isEmpty()) themTinNhan("Xin chào! Mình giúp bạn tìm thông tin và cách sử dụng Sổ bài tập. Hãy chọn một câu hỏi gợi ý hoặc nhập câu hỏi của bạn.", false);
    }

    private void guiCauHoi(String cauHoi) {
        String noiDungHoi = cauHoi.trim();
        if (noiDungHoi.isEmpty()) { oCauHoi.setError("Hãy nhập câu hỏi"); return; }
        oCauHoi.setText("");
        themTinNhan(noiDungHoi, true);
        themTinNhan(troLy.traLoi(noiDungHoi), false);
    }

    private void themTinNhan(String tinNhan, boolean cuaNguoiDung) {
        noiDung.add(tinNhan);
        nguoiGui.add(cuaNguoiDung ? 1 : 0);
        TextView bongBong = new TextView(this);
        bongBong.setText(tinNhan);
        bongBong.setTextSize(14);
        bongBong.setTextColor(getColor(cuaNguoiDung ? R.color.white : R.color.text_primary));
        bongBong.setBackgroundResource(cuaNguoiDung ? R.drawable.bg_chatbot_user : R.drawable.bg_chatbot_reply);
        bongBong.setPadding(dp(14), dp(11), dp(14), dp(11));
        bongBong.setMaxWidth((int) (getResources().getDisplayMetrics().widthPixels * 0.82f));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.gravity = cuaNguoiDung ? Gravity.END : Gravity.START;
        p.bottomMargin = dp(10);
        danhSachTinNhan.addView(bongBong, p);
        cuonTinNhan.post(() -> cuonTinNhan.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private int dp(int giaTri) {
        return Math.round(giaTri * getResources().getDisplayMetrics().density);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putStringArrayList("noi_dung", noiDung);
        state.putIntegerArrayList("nguoi_gui", nguoiGui);
        super.onSaveInstanceState(state);
    }

    @Override protected void onDestroy() {
        coSoDuLieu.close();
        super.onDestroy();
    }
}
