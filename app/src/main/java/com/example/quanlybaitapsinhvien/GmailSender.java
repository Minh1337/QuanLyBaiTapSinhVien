package com.example.quanlybaitapsinhvien;

import android.os.Handler;
import android.os.Looper;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class GmailSender {
    public interface Callback {
        void thanhCong();
        void thatBai();
    }

    private final ExecutorService luongNen = Executors.newSingleThreadExecutor();
    private final Handler luongGiaoDien = new Handler(Looper.getMainLooper());

    public void guiMa(String nguoiNhan, String maXacNhan, Callback callback) {
        luongNen.execute(() -> {
            try {
                Properties cauHinh = new Properties();
                cauHinh.put("mail.smtp.host", EmailConfig.SMTP_HOST);
                cauHinh.put("mail.smtp.port", EmailConfig.SMTP_PORT);
                cauHinh.put("mail.smtp.auth", "true");
                cauHinh.put("mail.smtp.starttls.enable", "true");
                cauHinh.put("mail.smtp.starttls.required", "true");
                cauHinh.put("mail.smtp.connectiontimeout", "15000");
                cauHinh.put("mail.smtp.timeout", "15000");

                Session phien = Session.getInstance(cauHinh, new Authenticator() {
                    @Override protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(EmailConfig.USERNAME, EmailConfig.APP_PASSWORD);
                    }
                });
                MimeMessage thu = new MimeMessage(phien);
                thu.setFrom(new InternetAddress(EmailConfig.USERNAME, EmailConfig.SENDER_NAME, "UTF-8"));
                thu.setRecipients(Message.RecipientType.TO, InternetAddress.parse(nguoiNhan));
                thu.setSubject("Mã đặt lại mật khẩu Sổ bài tập", "UTF-8");
                thu.setContent(taoGiaoDienEmail(maXacNhan), "text/html; charset=UTF-8");
                Transport.send(thu);
                luongGiaoDien.post(callback::thanhCong);
            } catch (Exception e) {
                luongGiaoDien.post(callback::thatBai);
            }
        });
    }

    private String taoGiaoDienEmail(String maXacNhan) {
        return "<html><body style='margin:0;padding:24px;background:#fcf7fa;font-family:Arial,sans-serif;color:#38243d'>"
                + "<table role='presentation' style='max-width:560px;width:100%;margin:auto;border-collapse:collapse;background:#ffffff;border:1px solid #e7d9e8;border-radius:16px'>"
                + "<tr><td style='padding:24px;background:#603374;color:#ffffff;font-size:22px;font-weight:bold'>✦ Sổ bài tập</td></tr>"
                + "<tr><td style='padding:28px'><h2 style='margin:0 0 12px;color:#38243d'>Đặt lại mật khẩu</h2>"
                + "<p style='line-height:1.6;color:#715d72'>Chúng tôi nhận được yêu cầu đặt lại mật khẩu cho tài khoản giáo viên hoặc sinh viên của bạn. Nhập mã dưới đây trong ứng dụng:</p>"
                + "<div style='margin:24px 0;padding:18px;text-align:center;background:#f7dfed;color:#603374;font-size:32px;font-weight:bold;letter-spacing:8px;border-radius:12px'>"
                + maXacNhan + "</div>"
                + "<p style='line-height:1.6;color:#715d72'>Mã có hiệu lực trong 10 phút. Nếu bạn không yêu cầu, hãy bỏ qua email này.</p>"
                + "<p style='margin-top:28px;color:#8d788e;font-size:12px'>Sổ bài tập · Học tập có kế hoạch</p></td></tr></table></body></html>";
    }

    public void dung() { luongNen.shutdown(); }
}
