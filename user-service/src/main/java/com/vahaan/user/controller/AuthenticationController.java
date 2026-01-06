package com.vahaan.user.controller;

import com.vahaan.common.dto.AadhaarLoginRequestDTO;
import com.vahaan.common.dto.AuthResponseDTO;
import com.vahaan.common.dto.OtpResponseDTO;
import com.vahaan.common.dto.OtpVerificationRequestDTO;
import com.vahaan.user.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Aadhaar-based authentication and OTP verification APIs")
public class AuthenticationController {
    
    private final AuthenticationService authenticationService;
    
    @PostMapping("/send-otp")
    @Operation(
            summary = "Send OTP",
            description = "Sends OTP to the mobile number linked with the provided Aadhaar card. " +
                    "The OTP will be sent to the registered mobile number in the Aadhaar database."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OTP sent successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid Aadhaar number")
    })
    public ResponseEntity<OtpResponseDTO> sendOtp(@Valid @RequestBody AadhaarLoginRequestDTO request) {
        OtpResponseDTO response = authenticationService.sendOtp(request.getAadhaarNumber());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/verify-otp")
    @Operation(
            summary = "Verify OTP and Login",
            description = "Verifies the OTP sent to user's mobile number. " +
                    "If OTP is valid, creates/updates user session and returns JWT token for authentication."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OTP verified successfully, user logged in"),
            @ApiResponse(responseCode = "400", description = "Invalid or expired OTP"),
            @ApiResponse(responseCode = "401", description = "Authentication failed")
    })
    public ResponseEntity<AuthResponseDTO> verifyOtpAndLogin(@Valid @RequestBody OtpVerificationRequestDTO request) {
        AuthResponseDTO response = authenticationService.verifyOtpAndLogin(
                request.getAadhaarNumber(), 
                request.getOtp()
        );
        return ResponseEntity.ok(response);
    }
}

