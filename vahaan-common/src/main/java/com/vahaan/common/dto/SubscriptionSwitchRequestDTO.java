package com.vahaan.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionSwitchRequestDTO {
    private String regNumber;
    private String newTaxPlan; // SUBSCRIPTION_6M, SUBSCRIPTION_1Y, SUBSCRIPTION_5Y
}

