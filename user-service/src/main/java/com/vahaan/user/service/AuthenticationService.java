package com.vahaan.user.service;

import com.vahaan.common.dto.AuthResponseDTO;
import com.vahaan.common.dto.OtpResponseDTO;
import com.vahaan.user.entity.User;
import com.vahaan.user.repository.UserRepository;
import com.vahaan.user.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {
    
    private final AadhaarVerificationService aadhaarVerificationService;
    private final OtpService otpService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    
    /**
     * Send OTP to user's Aadhaar-linked mobile number
     */
    @Transactional
    public OtpResponseDTO sendOtp(String aadhaarNumber) {
        // Verify Aadhaar and get mobile number
        AadhaarVerificationService.AadhaarVerificationResult verificationResult = 
                aadhaarVerificationService.verifyAadhaar(aadhaarNumber);
        
        if (!verificationResult.isValid()) {
            throw new IllegalArgumentException("Invalid Aadhaar number");
        }
        
        String mobileNumber = verificationResult.getMobileNumber();
        
        // Generate and send OTP
        otpService.generateAndSendOtp(aadhaarNumber, mobileNumber);
        
        return OtpResponseDTO.builder()
                .message("OTP sent successfully to your registered mobile number")
                .mobileNumber(otpService.getMaskedMobile(mobileNumber))
                .otpExpirySeconds(300L) // 5 minutes
                .build();
    }
    
    /**
     * Verify OTP and create/login user, return JWT token
     */
    @Transactional
    public AuthResponseDTO verifyOtpAndLogin(String aadhaarNumber, String otp) {
        // Verify OTP
        boolean isOtpValid = otpService.verifyOtp(aadhaarNumber, otp);
        
        if (!isOtpValid) {
            throw new IllegalArgumentException("Invalid or expired OTP");
        }
        
        // Get or create user
        User user = getOrCreateUser(aadhaarNumber);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(aadhaarNumber, user.getId().toString());
        
        // Build response
        AuthResponseDTO.UserInfoDTO userInfo = AuthResponseDTO.UserInfoDTO.builder()
                .aadhaarNumber(maskAadhaar(aadhaarNumber))
                .mobileNumber(otpService.getMaskedMobile(user.getMobileNumber()))
                .fullName(user.getFullName())
                .build();
        
        return AuthResponseDTO.builder()
                .token(token)
                .message("Login successful")
                .userInfo(userInfo)
                .build();
    }
    
    /**
     * Get existing user or create new user from Aadhaar details
     */
    private User getOrCreateUser(String aadhaarNumber) {
        Optional<User> userOpt = userRepository.findByAadhaarNumber(aadhaarNumber);
        
        if (userOpt.isPresent()) {
            return userOpt.get();
        }
        
        // Fetch user details from Aadhaar verification
        AadhaarVerificationService.AadhaarVerificationResult verificationResult = 
                aadhaarVerificationService.verifyAadhaar(aadhaarNumber);
        
        // Create new user
        User newUser = User.builder()
                .aadhaarNumber(aadhaarNumber)
                .mobileNumber(verificationResult.getMobileNumber())
                .fullName(verificationResult.getFullName())
                .dateOfBirth(verificationResult.getDateOfBirth())
                .address(verificationResult.getAddress())
                .build();
        
        return userRepository.save(newUser);
    }
    
    private String maskAadhaar(String aadhaar) {
        if (aadhaar == null || aadhaar.length() < 4) {
            return "****";
        }
        return "****" + aadhaar.substring(aadhaar.length() - 4);
    }
}

