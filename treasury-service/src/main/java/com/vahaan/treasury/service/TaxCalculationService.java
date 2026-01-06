package com.vahaan.treasury.service;

import com.vahaan.common.dto.SubscriptionSwitchRequestDTO;
import com.vahaan.common.dto.TaxCalculationRequestDTO;
import com.vahaan.common.dto.TaxResponseDTO;
import com.vahaan.treasury.entity.StateTaxSchedule;
import com.vahaan.treasury.entity.TaxTransaction;
import com.vahaan.treasury.repository.StateTaxScheduleRepository;
import com.vahaan.treasury.repository.TaxTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

@Service
@RequiredArgsConstructor
public class TaxCalculationService {

    private final StateTaxScheduleRepository scheduleRepository;
    private final TaxTransactionRepository transactionRepository;

    public TaxResponseDTO calculateNetTax(TaxCalculationRequestDTO request) {
        String oldState = request.getVehicle().getStateCode();
        String newState = request.getNewStateCode();
        String vehicleType = request.getVehicle().getVehicleType();
        LocalDate regDate = request.getVehicle().getRegDate();
        Double invoiceValue = request.getVehicle().getOriginalInvoiceValue();

        // Calculate on-road taxable value using GST if needed
        // For LTT calculation, we use the on-road taxable value (ex-showroom + GST + charges)
        Double taxableValue = invoiceValue; // Default to invoice value
        
        // Note: To fully integrate GST, you would need engine capacity and vehicle length
        // This can be fetched from VehicleDetails entity if available
        // Example integration:
        // if (hasGstCalculationData) {
        //     taxableValue = gstCalculationService.calculateOnRoadTaxableValue(
        //         invoiceValue, vehicleType, engineCapacity, vehicleLength, fuelType);
        // }
        
        int ageInYears = Period.between(regDate, LocalDate.now()).getYears();

        // 1. Calculate Tax Due in New State
        StateTaxSchedule newSchedule = scheduleRepository
                .findByStateCodeAndVehicleTypeAndAgeMinYearLessThanEqualAndAgeMaxYearGreaterThanEqual(
                        newState, vehicleType, ageInYears, ageInYears)
                .orElseThrow(() -> new RuntimeException("Tax schedule not found for new state"));

        // Use taxable value (on-road value if GST calculated, otherwise invoice value)
        Double taxDue = taxableValue * (newSchedule.getLttPercentage() / 100.0);

        // 2. Calculate Refund from Old State
        StateTaxSchedule oldSchedule = scheduleRepository
                .findByStateCodeAndVehicleTypeAndAgeMinYearLessThanEqualAndAgeMaxYearGreaterThanEqual(
                        oldState, vehicleType, ageInYears, ageInYears)
                .orElseThrow(() -> new RuntimeException("Tax schedule not found for old state"));

        // Simplified Refund: Original LTT minus depreciation
        // Note: For refund calculation, we use the original invoice value at time of purchase
        Double originalLtt = invoiceValue * (oldSchedule.getLttPercentage() / 100.0);
        Double refundOld = originalLtt * (1 - (oldSchedule.getDepreciationRate() * ageInYears / 100.0));
        if (refundOld < 0) refundOld = 0.0;

        Double netTax = taxDue - refundOld;

        // 3. Handle Subscription Engine Logic (Future proofing)
        Double inconvenienceFee = 0.0;
        String taxType = request.getPreferredTaxType();
        if (taxType.startsWith("SUBSCRIPTION")) {
            // Apply subscription multiplier logic here
            // For now, let's say it's a fixed portion of LTT + inconvenience fee
            netTax = calculateSubscriptionTax(netTax, taxType);
            inconvenienceFee = 500.0; // Fixed fee for switching
            netTax += inconvenienceFee;
        }

        TaxTransaction transaction = TaxTransaction.builder()
                .regNumber(request.getVehicle().getRegNumber())
                .taxDue(taxDue)
                .refundOld(refundOld)
                .netTax(netTax)
                .inconvenienceFee(inconvenienceFee)
                .taxType(taxType)
                .status("CALCULATED")
                .transactionDate(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);

        return TaxResponseDTO.builder()
                .regNumber(request.getVehicle().getRegNumber())
                .taxDue(taxDue)
                .refundOld(refundOld)
                .netTax(netTax)
                .inconvenienceFee(inconvenienceFee)
                .taxType(taxType)
                .status("CALCULATED")
                .build();
    }

    public TaxResponseDTO convertToSubscription(SubscriptionSwitchRequestDTO request) {
        // Policy Bridge: Convert LTT to Subscription
        // 1. Fetch last LTT transaction or current vehicle status
        // For simplicity, we assume the user wants to switch their current active plan
        
        Double inconvenienceFee = 750.0; // Higher fee for switching mid-way
        
        TaxTransaction conversionTransaction = TaxTransaction.builder()
                .regNumber(request.getRegNumber())
                .taxType(request.getNewTaxPlan())
                .inconvenienceFee(inconvenienceFee)
                .status("CONVERTED")
                .transactionDate(LocalDateTime.now())
                .build();
        
        transactionRepository.save(conversionTransaction);

        return TaxResponseDTO.builder()
                .regNumber(request.getRegNumber())
                .taxType(request.getNewTaxPlan())
                .inconvenienceFee(inconvenienceFee)
                .status("CONVERTED")
                .build();
    }

    private Double calculateSubscriptionTax(Double fullLtt, String plan) {
        return switch (plan) {
            case "SUBSCRIPTION_6M" -> fullLtt * 0.05; // 5% of LTT
            case "SUBSCRIPTION_1Y" -> fullLtt * 0.09; // 9% of LTT
            case "SUBSCRIPTION_5Y" -> fullLtt * 0.40; // 40% of LTT
            default -> fullLtt;
        };
    }
}

