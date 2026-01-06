package com.vahaan.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GstCalculationResponseDTO {
    private Double exShowroomPrice;
    private Double gstRate; // GST rate percentage
    private Double gstAmount; // GST amount
    private Double registrationCharges; // RTO registration charges
    private Double insuranceCharges; // Third-party insurance
    private Double handlingCharges; // Dealer handling charges
    private Double onRoadTaxableValue; // Final taxable value for LTT calculation
    private String gstCategory; // Category applied (STANDARD, LUXURY, EV)
    private String calculationBreakdown; // Human-readable breakdown
}

