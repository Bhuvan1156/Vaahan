package com.vahaan.treasury.controller;

import com.vahaan.common.dto.SubscriptionSwitchRequestDTO;
import com.vahaan.common.dto.TaxCalculationRequestDTO;
import com.vahaan.common.dto.TaxResponseDTO;
import com.vahaan.treasury.service.TaxCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/treasury")
@RequiredArgsConstructor
@Tag(name = "Treasury Service", description = "Tax calculation and subscription management APIs")
public class TreasuryController {

    private final TaxCalculationService taxService;

    @PostMapping("/calculate")
    @Operation(
            summary = "Calculate Net Tax",
            description = "Calculates the net tax for vehicle transfer using the formula: netTax = taxDue(new) - refund(old)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tax calculation successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<TaxResponseDTO> calculateNetTax(@RequestBody TaxCalculationRequestDTO request) {
        return ResponseEntity.ok(taxService.calculateNetTax(request));
    }

    @PostMapping("/convert-to-subscription")
    @Operation(
            summary = "Convert to Subscription",
            description = "Converts lifetime tax to subscription-based tax model (6M, 1Y, 5Y plans)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversion successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<TaxResponseDTO> convertToSubscription(@RequestBody SubscriptionSwitchRequestDTO request) {
        return ResponseEntity.ok(taxService.convertToSubscription(request));
    }
}

