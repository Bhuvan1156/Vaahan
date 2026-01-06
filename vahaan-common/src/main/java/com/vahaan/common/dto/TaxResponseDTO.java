package com.vahaan.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxResponseDTO {
    private String regNumber;
    private Double taxDue;
    private Double refundOld;
    private Double netTax;
    private Double inconvenienceFee;
    private String taxType;
    private String status;
}

