package com.vahaan.treasury.service;

import com.vahaan.common.dto.GstCalculationRequestDTO;
import com.vahaan.common.dto.GstCalculationResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * GST Calculation Service implementing September 2023 GST Reform 2.0 rules
 * 
 * Rules:
 * - 2W < 350cc or Car <4m & 1200cc (petrol) → 18% GST
 * - SUV/Luxury vehicles → 40% GST
 * - EV (Electric Vehicles) → 5% GST
 * - Standard vehicles → 28% GST (default)
 */
@Service
@Slf4j
public class GstCalculationService {

    // GST Rates as per September 2023 GST Reform 2.0
    private static final double GST_RATE_STANDARD = 28.0; // Standard rate
    private static final double GST_RATE_REDUCED = 18.0; // Reduced rate for small vehicles
    private static final double GST_RATE_LUXURY = 40.0; // Luxury/SUV rate
    private static final double GST_RATE_EV = 5.0; // Electric Vehicle rate

    // Thresholds
    private static final double TWO_WHEELER_CC_THRESHOLD = 350.0; // cc
    private static final double CAR_LENGTH_THRESHOLD = 4.0; // meters
    private static final double CAR_CC_THRESHOLD = 1200.0; // cc
    private static final double SUV_LENGTH_THRESHOLD = 4.0; // meters (typically >4m for SUV)
    private static final double SUV_CC_THRESHOLD = 1500.0; // cc (typically >1500cc for SUV)

    // Additional charges (can be configured)
    private static final double REGISTRATION_CHARGES_PERCENT = 1.0; // 1% of ex-showroom
    private static final double INSURANCE_CHARGES_PERCENT = 2.5; // 2.5% of ex-showroom
    private static final double HANDLING_CHARGES_FIXED = 5000.0; // Fixed handling charges

    /**
     * Calculates GST and on-road taxable value based on September 2023 GST Reform 2.0 rules
     * 
     * @param request GST calculation request with vehicle details
     * @return GST calculation response with breakdown
     */
    public GstCalculationResponseDTO calculateGst(GstCalculationRequestDTO request) {
        log.info("Calculating GST for vehicle type: {}, engine: {}cc, length: {}m, fuel: {}", 
                request.getVehicleType(), request.getEngineCapacity(), 
                request.getVehicleLength(), request.getFuelType());

        // Determine GST rate based on vehicle characteristics
        double gstRate = determineGstRate(request);
        String gstCategory = determineGstCategory(request, gstRate);

        // Calculate GST amount
        double gstAmount = (request.getExShowroomPrice() * gstRate) / 100.0;

        // Calculate additional charges
        double registrationCharges = (request.getExShowroomPrice() * REGISTRATION_CHARGES_PERCENT) / 100.0;
        double insuranceCharges = (request.getExShowroomPrice() * INSURANCE_CHARGES_PERCENT) / 100.0;
        double handlingCharges = HANDLING_CHARGES_FIXED;

        // Calculate on-road taxable value (used for LTT calculation)
        double onRoadTaxableValue = request.getExShowroomPrice() 
                + gstAmount 
                + registrationCharges 
                + insuranceCharges 
                + handlingCharges;

        // Build calculation breakdown
        String breakdown = buildCalculationBreakdown(
                request.getExShowroomPrice(), gstRate, gstAmount,
                registrationCharges, insuranceCharges, handlingCharges,
                onRoadTaxableValue, gstCategory);

        log.info("GST calculation completed. Rate: {}%, On-road value: ₹{}", gstRate, onRoadTaxableValue);

        return GstCalculationResponseDTO.builder()
                .exShowroomPrice(request.getExShowroomPrice())
                .gstRate(gstRate)
                .gstAmount(gstAmount)
                .registrationCharges(registrationCharges)
                .insuranceCharges(insuranceCharges)
                .handlingCharges(handlingCharges)
                .onRoadTaxableValue(onRoadTaxableValue)
                .gstCategory(gstCategory)
                .calculationBreakdown(breakdown)
                .build();
    }

    /**
     * Determines GST rate based on September 2023 GST Reform 2.0 rules
     */
    private double determineGstRate(GstCalculationRequestDTO request) {
        String vehicleType = request.getVehicleType() != null ? request.getVehicleType().toUpperCase() : "";
        String fuelType = request.getFuelType() != null ? request.getFuelType().toUpperCase() : "";
        Double engineCapacity = request.getEngineCapacity();
        Double vehicleLength = request.getVehicleLength();

        // Rule 1: EV (Electric Vehicle) → 5% GST
        if ("EV".equals(fuelType) || "EV".equals(vehicleType)) {
            log.debug("Applying EV GST rate: 5%");
            return GST_RATE_EV;
        }

        // Rule 2: Two-wheeler < 350cc → 18% GST
        if ("TWO_WHEELER".equals(vehicleType) || "2W".equals(vehicleType)) {
            if (engineCapacity != null && engineCapacity < TWO_WHEELER_CC_THRESHOLD) {
                log.debug("Applying reduced GST rate for 2W < 350cc: 18%");
                return GST_RATE_REDUCED;
            }
        }

        // Rule 3: Car < 4m & 1200cc (petrol) → 18% GST
        if ("CAR".equals(vehicleType)) {
            boolean isSmallCar = (vehicleLength != null && vehicleLength < CAR_LENGTH_THRESHOLD) &&
                                (engineCapacity != null && engineCapacity < CAR_CC_THRESHOLD);
            boolean isPetrol = "PETROL".equals(fuelType);
            
            if (isSmallCar && isPetrol) {
                log.debug("Applying reduced GST rate for small petrol car: 18%");
                return GST_RATE_REDUCED;
            }
        }

        // Rule 4: SUV/Luxury vehicles → 40% GST
        if ("SUV".equals(vehicleType) || "LUXURY".equals(vehicleType)) {
            log.debug("Applying luxury GST rate: 40%");
            return GST_RATE_LUXURY;
        }

        // Rule 5: Large vehicles (SUV characteristics) → 40% GST
        // SUV typically: length > 4m OR engine > 1500cc
        if (vehicleLength != null && vehicleLength > SUV_LENGTH_THRESHOLD) {
            log.debug("Applying luxury GST rate for large vehicle (length > 4m): 40%");
            return GST_RATE_LUXURY;
        }

        if (engineCapacity != null && engineCapacity > SUV_CC_THRESHOLD) {
            log.debug("Applying luxury GST rate for high capacity vehicle (>1500cc): 40%");
            return GST_RATE_LUXURY;
        }

        // Default: Standard rate 28% GST
        log.debug("Applying standard GST rate: 28%");
        return GST_RATE_STANDARD;
    }

    /**
     * Determines GST category for reporting
     */
    private String determineGstCategory(GstCalculationRequestDTO request, double gstRate) {
        if (gstRate == GST_RATE_EV) {
            return "EV";
        } else if (gstRate == GST_RATE_LUXURY) {
            return "LUXURY";
        } else if (gstRate == GST_RATE_REDUCED) {
            return "REDUCED";
        } else {
            return "STANDARD";
        }
    }

    /**
     * Builds human-readable calculation breakdown
     */
    private String buildCalculationBreakdown(
            double exShowroom, double gstRate, double gstAmount,
            double registration, double insurance, double handling,
            double onRoadValue, String category) {
        
        return String.format(
            "GST Calculation Breakdown (Sept 2023 GST Reform 2.0):\n" +
            "Category: %s\n" +
            "Ex-showroom Price: ₹%.2f\n" +
            "GST Rate: %.1f%%\n" +
            "GST Amount: ₹%.2f\n" +
            "Registration Charges: ₹%.2f\n" +
            "Insurance Charges: ₹%.2f\n" +
            "Handling Charges: ₹%.2f\n" +
            "----------------------------------------\n" +
            "On-Road Taxable Value: ₹%.2f\n" +
            "(This value will be used for State LTT calculation)",
            category, exShowroom, gstRate, gstAmount,
            registration, insurance, handling, onRoadValue
        );
    }

    /**
     * Calculates only the on-road taxable value (for integration with LTT calculation)
     * 
     * @param exShowroomPrice Ex-showroom price
     * @param vehicleType Vehicle type
     * @param engineCapacity Engine capacity in cc
     * @param vehicleLength Vehicle length in meters
     * @param fuelType Fuel type
     * @return On-road taxable value
     */
    public Double calculateOnRoadTaxableValue(
            Double exShowroomPrice, String vehicleType, 
            Double engineCapacity, Double vehicleLength, String fuelType) {
        
        GstCalculationRequestDTO request = GstCalculationRequestDTO.builder()
                .exShowroomPrice(exShowroomPrice)
                .vehicleType(vehicleType)
                .engineCapacity(engineCapacity)
                .vehicleLength(vehicleLength)
                .fuelType(fuelType)
                .build();

        GstCalculationResponseDTO response = calculateGst(request);
        return response.getOnRoadTaxableValue();
    }
}

