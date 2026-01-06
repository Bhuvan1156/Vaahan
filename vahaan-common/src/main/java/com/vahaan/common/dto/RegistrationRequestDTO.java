package com.vahaan.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequestDTO {
    
    // Owner Information
    @NotBlank(message = "Owner name is required")
    private String ownerName;
    
    @NotBlank(message = "Address is required")
    private String address;
    
    @NotBlank(message = "Aadhar number is required")
    @Pattern(regexp = "^[0-9]{12}$", message = "Aadhar number must be 12 digits")
    private String aadharNumber;
    
    // Vehicle Details
    @NotNull(message = "Vehicle details are required")
    private VehicleDTO vehicleDetails;
    
    // Additional Information
    private String city;
    private String state;
    private String pincode;
    private String phoneNumber;
    private String email;
}

