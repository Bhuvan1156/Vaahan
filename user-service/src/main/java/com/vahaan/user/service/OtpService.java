package com.vahaan.user.service;

import com.vahaan.user.entity.OtpSession;
import com.vahaan.user.repository.OtpSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {
    
    private final OtpSessionRepository otpSessionRepository;
    
    @Value("${otp.expiry.seconds:300}")
    private Long otpExpirySeconds;
    
    @Value("${otp.length:6}")
    private Integer otpLength;
    
    /**
     * Generate and send OTP to user's mobile number
     * In production, this should integrate with SMS gateway (e.g., Twilio, AWS SNS)
     */
    @Transactional
    public String generateAndSendOtp(String aadhaarNumber, String mobileNumber) {
        // Generate 6-digit OTP
        String otp = generateOtp();
        
        // Create OTP session
        OtpSession otpSession = OtpSession.builder()
                .aadhaarNumber(aadhaarNumber)
                .mobileNumber(mobileNumber)
                .otp(otp)
                .expiresAt(LocalDateTime.now().plusSeconds(otpExpirySeconds))
                .isVerified(false)
                .build();
        
        otpSessionRepository.save(otpSession);
        
        // TODO: Integrate with SMS gateway to send OTP
        // For now, we'll log it (in production, remove this log)
        log.info("OTP generated for Aadhaar: {} - Mobile: {} - OTP: {}", 
                maskAadhaar(aadhaarNumber), maskMobile(mobileNumber), otp);
        
        // In production, call SMS service here:
        // smsService.sendOtp(mobileNumber, otp);
        
        return otp;
    }
    
    /**
     * Verify OTP for given Aadhaar number
     */
    @Transactional
    public boolean verifyOtp(String aadhaarNumber, String otp) {
        Optional<OtpSession> otpSessionOpt = otpSessionRepository
                .findByAadhaarNumberAndOtpAndIsVerifiedFalse(aadhaarNumber, otp);
        
        if (otpSessionOpt.isEmpty()) {
            return false;
        }
        
        OtpSession otpSession = otpSessionOpt.get();
        
        // Check if OTP is expired
        if (otpSession.isExpired()) {
            log.warn("OTP expired for Aadhaar: {}", maskAadhaar(aadhaarNumber));
            return false;
        }
        
        // Mark as verified
        otpSessionRepository.markAsVerified(aadhaarNumber, otp);
        otpSession.setIsVerified(true);
        otpSessionRepository.save(otpSession);
        
        return true;
    }
    
    private String generateOtp() {
        Random random = new Random();
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }
    
    private String maskAadhaar(String aadhaar) {
        if (aadhaar == null || aadhaar.length() < 4) {
            return "****";
        }
        return "****" + aadhaar.substring(aadhaar.length() - 4);
    }
    
    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 4) {
            return "****";
        }
        return "******" + mobile.substring(mobile.length() - 4);
    }
    
    public String getMaskedMobile(String mobileNumber) {
        return maskMobile(mobileNumber);
    }
}

