package com.sample.loginPage.service;

import com.sample.loginPage.OtpRepository;
import com.sample.loginPage.UserRepository;
import com.sample.loginPage.model.IdentifierType;
import com.sample.loginPage.model.Otp;
import com.sample.loginPage.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
@Service
public class OtpService {

    private final OtpRepository otpRepository;
    private final EmailService emailService;
    private final SmsService smsService;
    private final UserRepository userRepository;

    private static final int OTP_LENGTH = 6;
    private static final int OTP_TTL_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;
    private static final int BLOCK_MINUTES = 10;

    public OtpService(OtpRepository otpRepository,
                      EmailService emailService,
                      SmsService smsService,
                      UserRepository userRepository) {
        this.otpRepository = otpRepository;
        this.emailService = emailService;
        this.smsService = smsService;
        this.userRepository = userRepository;
    }

    @Transactional
    public void generateAndSendOtp(String identifier, IdentifierType type) {

        String code = generateNumericOtp(OTP_LENGTH);
        Instant expiresAt = Instant.now().plus(OTP_TTL_MINUTES, ChronoUnit.MINUTES);

        Optional<Otp> existing = otpRepository.findByIdentifier(identifier);
        Otp otp = existing.orElseGet(Otp::new);

        otp.setIdentifier(identifier);
        otp.setCode(code);
        otp.setExpiresAt(expiresAt);
        otp.setUsed(false);
        otp.setAttempts(0);             // reset attempts on new OTP
        otp.setBlockedUntil(null);      // unblock if previously blocked

        otpRepository.save(otp);

        userRepository.findByIdentifier(identifier).orElseGet(() -> {
            User u = new User();
            u.setIdentifier(identifier);
            if (type == IdentifierType.EMAIL) u.setEmail(identifier);
            else u.setPhone(identifier);
            u.setVerified(false);
            return userRepository.save(u);
        });

        String msg = "Your OTP is: " + code + " (valid for 5 minutes)";

        if (type == IdentifierType.EMAIL) {
            emailService.sendEmail(identifier, "Your OTP Code", msg);
        } else {
            smsService.sendSms(identifier, msg);
        }
    }

    @Transactional
    public String verifyOtp(String identifier, String code) {

        Optional<Otp> maybe = otpRepository.findByIdentifier(identifier);
        if (maybe.isEmpty()) return "No OTP exists";

        Otp otp = maybe.get();

        if (otp.getBlockedUntil() != null && Instant.now().isBefore(otp.getBlockedUntil())) {
            return "Too many attempts. Try again after: " + otp.getBlockedUntil();
        }

        // EXPIRED
        if (Instant.now().isAfter(otp.getExpiresAt())) {
            return "OTP expired";
        }

        // CORRECT OTP
        if (otp.getCode().equals(code)) {
            otp.setUsed(true);
            otp.setAttempts(0);
            otpRepository.save(otp);

            userRepository.findByIdentifier(identifier).ifPresent(u -> {
                u.setVerified(true);
                userRepository.save(u);
            });

            return "OTP verified successfully";
        }

        // INVALID OTP
        int attempts = otp.getAttempts() + 1;
        otp.setAttempts(attempts);

        // BLOCK USER AFTER 3 FAILED ATTEMPTS
        if (attempts >= MAX_ATTEMPTS) {
            Instant blockedUntil = Instant.now().plus(BLOCK_MINUTES, ChronoUnit.MINUTES);
            otp.setBlockedUntil(blockedUntil);
            otpRepository.save(otp);
            return "Maximum attempts reached. User blocked for " + BLOCK_MINUTES + " minutes.";
        }

        otpRepository.save(otp);
        return "Invalid OTP. Attempts left: " + (MAX_ATTEMPTS - attempts);
    }

    private String generateNumericOtp(int length) {
        int max = (int) Math.pow(10, length);
        int value = ThreadLocalRandom.current().nextInt(max);
        return String.format("%0" + length + "d", value);
    }
}
