package com.vahaan.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleSelectionRequestDTO {
    
    @NotNull(message = "Vehicle ID is required")
    private UUID vehicleId;
    
    @NotBlank(message = "Target state code is required")
    private String targetStateCode; // State to which vehicle will be transferred
}

