package com.vahaan.common.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GstCalculationRequestDTO {
    @NotNull(message = "Ex-showroom price is required")
    @Positive(message = "Ex-showroom price must be positive")
    @DecimalMin(value = "0.0", inclusive = false, message = "Ex-showroom price must be greater than 0")
    private Double exShowroomPrice; // Ex-showroom price in INR
    
    private Double engineCapacity; // Engine capacity in cc (optional)
    
    private Double vehicleLength; // Vehicle length in meters (optional)
    
    @NotBlank(message = "Vehicle type is required")
    private String vehicleType; // CAR, TWO_WHEELER, SUV, EV
    
    private String fuelType; // PETROL, DIESEL, EV, CNG (optional, defaults to PETROL)
}

