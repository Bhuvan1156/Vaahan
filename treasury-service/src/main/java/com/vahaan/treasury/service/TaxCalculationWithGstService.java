package com.vahaan.treasury.service;

import com.vahaan.common.dto.TaxCalculationRequestDTO;
import com.vahaan.common.dto.TaxResponseDTO;
import com.vahaan.treasury.entity.StateTaxSchedule;
import com.vahaan.treasury.entity.TaxTransaction;
import com.vahaan.treasury.entity.VehicleDetails;
import com.vahaan.treasury.repository.StateTaxScheduleRepository;
import com.vahaan.treasury.repository.TaxTransactionRepository;
import com.vahaan.treasury.repository.VehicleDetailsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/**
 * Enhanced Tax Calculation Service that integrates GST calculation
 * Uses on-road taxable value (ex-showroom + GST + charges) for LTT calculation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TaxCalculationWithGstService {

    private final StateTaxScheduleRepository scheduleRepository;
    private final TaxTransactionRepository transactionRepository;
    private final GstCalculationService gstCalculationService;
    private final VehicleDetailsRepository vehicleDetailsRepository;

    /**
     * Calculates net tax using GST-calculated on-road taxable value
     * 
     * @param request Tax calculation request
     * @param exShowroomPrice Ex-showroom price (if different from invoice value)
     * @param engineCapacity Engine capacity in cc (optional, can be fetched from VehicleDetails)
     * @param vehicleLength Vehicle length in meters (optional)
     * @return Tax response with calculated values
     */
    public TaxResponseDTO calculateNetTaxWithGst(
            TaxCalculationRequestDTO request,
            Double exShowroomPrice,
            Double engineCapacity,
            Double vehicleLength) {
        
        String oldState = request.getVehicle().getStateCode();
        String newState = request.getNewStateCode();
        String vehicleType = request.getVehicle().getVehicleType();
        LocalDate regDate = request.getVehicle().getRegDate();
        Double invoiceValue = request.getVehicle().getOriginalInvoiceValue();

        // Use ex-showroom price if provided, otherwise use invoice value
        Double basePrice = exShowroomPrice != null ? exShowroomPrice : invoiceValue;

        // Try to fetch vehicle details for engine capacity and length if not provided
        VehicleDetails vehicleDetails = null;
        if (request.getVehicle().getRegNumber() != null) {
            vehicleDetails = vehicleDetailsRepository.findByVinChassisNumber(
                    request.getVehicle().getRegNumber()).orElse(null);
        }

        // Use vehicle details if available
        if (vehicleDetails != null) {
            if (engineCapacity == null) {
                engineCapacity = vehicleDetails.getCubicCapacity();
            }
            // Note: Vehicle length is not stored in VehicleDetails, would need to be added
        }

        // Calculate on-road taxable value using GST
        String fuelType = vehicleDetails != null ? 
                vehicleDetails.getFuelType().name() : "PETROL"; // Default to PETROL
        
        Double onRoadTaxableValue = gstCalculationService.calculateOnRoadTaxableValue(
                basePrice, vehicleType, engineCapacity, vehicleLength, fuelType);

        log.info("On-road taxable value calculated: ₹{} (base: ₹{})", 
                onRoadTaxableValue, basePrice);

        int ageInYears = Period.between(regDate, LocalDate.now()).getYears();

        // 1. Calculate Tax Due in New State using on-road taxable value
        StateTaxSchedule newSchedule = scheduleRepository
                .findByStateCodeAndVehicleTypeAndAgeMinYearLessThanEqualAndAgeMaxYearGreaterThanEqual(
                        newState, vehicleType, ageInYears, ageInYears)
                .orElseThrow(() -> new RuntimeException("Tax schedule not found for new state"));

        Double taxDue = onRoadTaxableValue * (newSchedule.getLttPercentage() / 100.0);

        // 2. Calculate Refund from Old State
        StateTaxSchedule oldSchedule = scheduleRepository
                .findByStateCodeAndVehicleTypeAndAgeMinYearLessThanEqualAndAgeMaxYearGreaterThanEqual(
                        oldState, vehicleType, ageInYears, ageInYears)
                .orElseThrow(() -> new RuntimeException("Tax schedule not found for old state"));

        // Refund calculation uses original invoice value (at time of purchase)
        Double originalLtt = invoiceValue * (oldSchedule.getLttPercentage() / 100.0);
        Double refundOld = originalLtt * (1 - (oldSchedule.getDepreciationRate() * ageInYears / 100.0));
        if (refundOld < 0) refundOld = 0.0;

        Double netTax = taxDue - refundOld;

        // 3. Handle Subscription Engine Logic
        Double inconvenienceFee = 0.0;
        String taxType = request.getPreferredTaxType();
        if (taxType != null && taxType.startsWith("SUBSCRIPTION")) {
            netTax = calculateSubscriptionTax(netTax, taxType);
            inconvenienceFee = 500.0;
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

    private Double calculateSubscriptionTax(Double fullLtt, String plan) {
        return switch (plan) {
            case "SUBSCRIPTION_6M" -> fullLtt * 0.05;
            case "SUBSCRIPTION_1Y" -> fullLtt * 0.09;
            case "SUBSCRIPTION_5Y" -> fullLtt * 0.40;
            default -> fullLtt;
        };
    }
}

