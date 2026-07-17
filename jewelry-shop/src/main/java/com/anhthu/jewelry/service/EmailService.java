package com.anhthu.jewelry.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    // Hàm nhận vào Email người nhận, Tiêu đề và Nội dung thư
    public void sendOtpEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);
        message.setSubject("[Anh Thư Jewelry] - Mã Xác Nhận Khôi Phục Mật Khẩu");
        message.setText("Chào bạn,\n\n"
                + "Chúng tôi nhận được yêu cầu khôi phục mật khẩu từ bạn.\n"
                + "Mã OTP xác nhận của bạn là: " + otp + "\n"
                + "Mã này có hiệu lực trong vòng 5 phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.\n\n"
                + "Trân trọng,\n"
                + "Đội ngũ Anh Thư Jewelry.");

        // Tiến hành bắn mail đi
        mailSender.send(message);
    }
}