package com.vahaan.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDTO {
    private String regNumber;
    private String vin;
    private String stateCode;
    private LocalDate regDate;
    private Double originalInvoiceValue;
    private String vehicleType; // e.g., CAR, TWO_WHEELER
}

