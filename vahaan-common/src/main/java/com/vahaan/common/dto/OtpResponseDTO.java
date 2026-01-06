package com.vahaan.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpResponseDTO {
    private String message;
    private String mobileNumber; // Masked mobile number (e.g., ******1234)
    private Long otpExpirySeconds;
}

