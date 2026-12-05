package service;

import exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class OtpEmailService {
    private static final Logger log = LoggerFactory.getLogger(OtpEmailService.class);

    private final JavaMailSender mailSender;
    private final String username;
    private final String password;
    private final String from;

    public OtpEmailService(@Autowired(required = false) JavaMailSender mailSender,
                           @Value("${spring.mail.username:}") String username,
                           @Value("${spring.mail.password:}") String password,
                           @Value("${mail.from:}") String from) {
        this.mailSender = mailSender;
        this.username = username;
        this.password = password;
        this.from = (from != null && !from.isBlank()) ? from : username;
    }

    public void sendOtp(String toEmail, String otpCode, long expiryMinutes) {
        if (mailSender == null || username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE,
                    "SMTP email is not configured. Set MAIL_USERNAME and MAIL_PASSWORD in .env and restart Docker.");
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(toEmail);
            msg.setSubject("PlayVault - Password Reset OTP");
            msg.setText("Your PlayVault password reset OTP code is: " + otpCode
                    + "\n\nThis code is valid for " + expiryMinutes + " minutes. If you did not request this, please ignore this email.");
            mailSender.send(msg);
            log.info("[OTP-EMAIL] Sent real password reset OTP to {}", toEmail);
        } catch (Exception e) {
            log.error("[OTP-EMAIL] Failed to send email to {}: {}", toEmail, e.getMessage());
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Failed to send OTP email: " + e.getMessage());
        }
    }
}
