package service;

import dto.*;
import entity.*;
import exception.BusinessException;
import repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class PasswordResetService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int OTP_UPPER_BOUND = 1_000_000;
    private static final String OTP_FORMAT = "%06d";

    private final UserRepository userRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final OtpEmailService otpEmailService;
    private final PasswordEncoder passwordEncoder;
    private final long expiryMinutes;

    public PasswordResetService(UserRepository userRepository,
                                PasswordResetOtpRepository otpRepository,
                                OtpEmailService otpEmailService,
                                PasswordEncoder passwordEncoder,
                                @Value("${otp.expiry-minutes:10}") long expiryMinutes) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.otpEmailService = otpEmailService;
        this.passwordEncoder = passwordEncoder;
        this.expiryMinutes = expiryMinutes;
    }

    @Transactional
    public OtpResponse requestOtp(ForgotPasswordRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "No account found with this email"));
        if (!user.isActive()) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Account is deactivated");
        }
        otpRepository.deleteByEmail(normalizedEmail);
        String generatedOtp = generateSixDigitOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(expiryMinutes);
        otpRepository.save(new PasswordResetOtp(normalizedEmail, generatedOtp, expiresAt));
        otpEmailService.sendOtp(normalizedEmail, generatedOtp, expiryMinutes);
        return new OtpResponse(
                "OTP sent to " + normalizedEmail + " (valid for " + expiryMinutes + " minutes). Check your inbox.",
                false
        );
    }

    @Transactional
    public OtpResponse verifyOtp(VerifyOtpRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        PasswordResetOtp otpRecord = findActiveOtpRecord(normalizedEmail);
        if (!otpRecord.getOtpCode().equals(request.otp().trim())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid OTP code");
        }
        otpRecord.markVerified();
        return new OtpResponse("OTP verified successfully. You may now set a new password.", true);
    }

    @Transactional
    public OtpResponse resetPassword(ResetPasswordRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        PasswordResetOtp otpRecord = findActiveOtpRecord(normalizedEmail);
        if (!otpRecord.getOtpCode().equals(request.otp().trim()) || !otpRecord.isVerified()) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "OTP must be verified first");
        }
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found"));
        user.changePassword(passwordEncoder.encode(request.newPassword()));
        otpRecord.markUsed();
        return new OtpResponse("Password changed successfully. You can now log in.", true);
    }

    private PasswordResetOtp findActiveOtpRecord(String normalizedEmail) {
        PasswordResetOtp otpRecord = otpRepository.findTopByEmailOrderByCreatedAtDesc(normalizedEmail)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "No OTP requested for this email"));
        if (otpRecord.isUsed()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "This OTP has already been used");
        }
        if (otpRecord.isExpired()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "OTP has expired. Please request a new one.");
        }
        return otpRecord;
    }

    private String generateSixDigitOtp() {
        return String.format(OTP_FORMAT, SECURE_RANDOM.nextInt(OTP_UPPER_BOUND));
    }
}
