package com.vahaan.treasury.controller;

import com.vahaan.treasury.entity.VehicleDetails;
import com.vahaan.treasury.service.VehicleDetailsService;
import com.vahaan.treasury.service.VinValidationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/treasury/vehicle-details")
@RequiredArgsConstructor
@Tag(name = "Vehicle Details", description = "Vehicle details management and VIN validation APIs")
public class VehicleDetailsController {

    private final VehicleDetailsService vehicleDetailsService;

    @PostMapping
    @Operation(
            summary = "Create Vehicle Details",
            description = "Creates a new vehicle details record with validation"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Vehicle details created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid vehicle data")
    })
    public ResponseEntity<?> createVehicleDetails(@Valid @RequestBody VehicleDetails vehicleDetails) {
        try {
            VehicleDetails created = vehicleDetailsService.createVehicleDetails(vehicleDetails);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/validate-vin/{vin}")
    @Operation(
            summary = "Validate VIN",
            description = "Validates a Vehicle Identification Number (VIN) format and checks if it exists"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "VIN validation result"),
            @ApiResponse(responseCode = "400", description = "Invalid VIN format")
    })
    public ResponseEntity<VinValidationService.VinValidationResult> validateVin(
            @Parameter(description = "Vehicle Identification Number to validate", required = true)
            @PathVariable String vin) {
        VinValidationService.VinValidationResult result = vehicleDetailsService.validateVin(vin);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/vin/{vinChassisNumber}")
    @Operation(
            summary = "Get Vehicle by VIN",
            description = "Retrieves vehicle details by VIN/Chassis number"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle found"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    public ResponseEntity<VehicleDetails> getByVin(
            @Parameter(description = "VIN or Chassis number", required = true)
            @PathVariable String vinChassisNumber) {
        return vehicleDetailsService.findByVin(vinChassisNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/engine/{engineNumber}")
    @Operation(
            summary = "Get Vehicle by Engine Number",
            description = "Retrieves vehicle details by engine number"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle found"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    public ResponseEntity<VehicleDetails> getByEngineNumber(
            @Parameter(description = "Engine number", required = true)
            @PathVariable String engineNumber) {
        return vehicleDetailsService.findByEngineNumber(engineNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Inner class for error response
    @Data
    private static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }
    }
}

