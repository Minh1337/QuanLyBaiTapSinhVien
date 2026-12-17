package com.example.quanlybaitapsinhvien;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.security.SecureRandom;

public class QuenMatKhauActivity extends AppCompatActivity {
    private EditText oEmail, oMa, oMatKhauMoi, oNhapLai;
    private Button nutGuiMa, nutDatLai;
    private ProgressBar dangGui;
    private DatabaseHelper coSoDuLieu;
    private final GmailSender guiEmail = new GmailSender();
    private final SecureRandom taoMaNgauNhien = new SecureRandom();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_quen_mat_khau);
        coSoDuLieu = new DatabaseHelper(this);
        oEmail = findViewById(R.id.etEmailKhoiPhuc);
        oMa = findViewById(R.id.etMaXacNhan);
        oMatKhauMoi = findViewById(R.id.etMatKhauMoi);
        oNhapLai = findViewById(R.id.etNhapLaiMatKhau);
        nutGuiMa = findViewById(R.id.btnGuiMa);
        nutDatLai = findViewById(R.id.btnDatLaiMatKhau);
        dangGui = findViewById(R.id.progressGuiEmail);
        findViewById(R.id.btnQuayLaiDangNhap).setOnClickListener(v -> finish());
        nutGuiMa.setOnClickListener(v -> guiMa());
        nutDatLai.setOnClickListener(v -> datLaiMatKhau());
    }

    private void guiMa() {
        String email = oEmail.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { oEmail.setError("Nhập email hợp lệ"); return; }
        if (EmailConfig.APP_PASSWORD.isEmpty()) {
            Toast.makeText(this, "Chức năng gửi email chưa được cấu hình.", Toast.LENGTH_LONG).show();
            return;
        }
        String ma = String.valueOf(100000 + taoMaNgauNhien.nextInt(900000));
        if (!coSoDuLieu.taoMaKhoiPhuc(email, ma)) {
            Toast.makeText(this, "Email chưa được cấp tài khoản hoặc tài khoản đã bị khóa.", Toast.LENGTH_LONG).show();
            return;
        }
        nutGuiMa.setEnabled(false); dangGui.setVisibility(View.VISIBLE);
        guiEmail.guiMa(email, ma, new GmailSender.Callback() {
            @Override public void thanhCong() {
                if (isDestroyed() || isFinishing()) return;
                nutGuiMa.setEnabled(true); dangGui.setVisibility(View.GONE);
                Toast.makeText(QuenMatKhauActivity.this, "Đã gửi mã đến email của bạn.", Toast.LENGTH_LONG).show();
                oMa.requestFocus();
            }
            @Override public void thatBai() {
                if (isDestroyed() || isFinishing()) return;
                coSoDuLieu.xoaMaKhoiPhuc(email, ma);
                nutGuiMa.setEnabled(true); dangGui.setVisibility(View.GONE);
                Toast.makeText(QuenMatKhauActivity.this, "Không gửi được email. Kiểm tra kết nối và cấu hình hộp thư.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void datLaiMatKhau() {
        String email = oEmail.getText().toString().trim();
        String ma = oMa.getText().toString().trim();
        String matKhau = oMatKhauMoi.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { oEmail.setError("Nhập email hợp lệ"); return; }
        if (!ma.matches("[0-9]{6}")) { oMa.setError("Nhập mã 6 chữ số trong email"); return; }
        if (matKhau.length() < 6) { oMatKhauMoi.setError("Mật khẩu cần ít nhất 6 ký tự"); return; }
        if (!matKhau.equals(oNhapLai.getText().toString().trim())) { oNhapLai.setError("Mật khẩu nhập lại chưa khớp"); return; }
        if (coSoDuLieu.datLaiMatKhauBangMa(email, ma, matKhau)) {
            Toast.makeText(this, "Đã đặt lại mật khẩu. Hãy đăng nhập.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Mã không đúng, đã hết hạn hoặc đã dùng quá số lần cho phép.", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onDestroy() {
        guiEmail.dung();
        coSoDuLieu.close();
        super.onDestroy();
    }
}
