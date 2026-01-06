package com.vahaan.treasury.controller;

import com.vahaan.common.dto.GstCalculationRequestDTO;
import com.vahaan.common.dto.GstCalculationResponseDTO;
import com.vahaan.treasury.service.GstCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/treasury/gst")
@RequiredArgsConstructor
@Tag(name = "GST Calculation", description = "GST calculation and on-road value computation APIs")
public class GstCalculationController {

    private final GstCalculationService gstCalculationService;

    @PostMapping("/calculate")
    @Operation(
            summary = "Calculate GST",
            description = "Calculates GST amount and total price including GST for a vehicle"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "GST calculation successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<GstCalculationResponseDTO> calculateGst(
            @Valid @RequestBody GstCalculationRequestDTO request) {
        GstCalculationResponseDTO response = gstCalculationService.calculateGst(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/on-road-value")
    @Operation(
            summary = "Get On-Road Taxable Value",
            description = "Calculates the on-road taxable value based on ex-showroom price and vehicle specifications"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "On-road value calculated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid parameters")
    })
    public ResponseEntity<Double> getOnRoadTaxableValue(
            @Parameter(description = "Ex-showroom price of the vehicle", required = true)
            @RequestParam Double exShowroomPrice,
            @Parameter(description = "Type of vehicle (CAR, BIKE, etc.)", required = true)
            @RequestParam String vehicleType,
            @Parameter(description = "Engine capacity in CC")
            @RequestParam(required = false) Double engineCapacity,
            @Parameter(description = "Vehicle length in meters")
            @RequestParam(required = false) Double vehicleLength,
            @Parameter(description = "Fuel type (PETROL, DIESEL, ELECTRIC, etc.)")
            @RequestParam(required = false) String fuelType) {
        
        Double onRoadValue = gstCalculationService.calculateOnRoadTaxableValue(
                exShowroomPrice, vehicleType, engineCapacity, vehicleLength, fuelType);
        return ResponseEntity.ok(onRoadValue);
    }
}

