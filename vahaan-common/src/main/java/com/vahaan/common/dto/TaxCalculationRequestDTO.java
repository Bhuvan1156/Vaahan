package com.vahaan.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxCalculationRequestDTO {
    private VehicleDTO vehicle;
    private String newStateCode;
    private String preferredTaxType; // LTT, SUBSCRIPTION_6M, SUBSCRIPTION_1Y, SUBSCRIPTION_5Y
}

