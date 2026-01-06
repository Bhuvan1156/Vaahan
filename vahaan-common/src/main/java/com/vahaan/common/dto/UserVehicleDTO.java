package com.vahaan.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserVehicleDTO {
    private UUID vehicleId;
    private String regNumber;
    private String vin;
    private String stateCode;
    private LocalDate regDate;
    private String vehicleType;
    private String make;
    private String model;
    private String ownerName;
}

