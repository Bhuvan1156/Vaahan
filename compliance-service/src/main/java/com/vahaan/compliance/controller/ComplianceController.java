package com.vahaan.compliance.controller;

import com.vahaan.common.dto.VehicleDTO;
import com.vahaan.compliance.service.VahanIntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final VahanIntegrationService vahanService;

    @GetMapping("/vehicle/{regNumber}")
    public ResponseEntity<VehicleDTO> getVehicleDetails(@PathVariable String regNumber) {
        return ResponseEntity.ok(vahanService.fetchVehicleDetails(regNumber));
    }

    @PostMapping("/transfer/initiate")
    public ResponseEntity<String> initiateTransfer(@RequestParam String regNumber, @RequestParam String targetState) {
        // Lifecycle: NOC applied -> verified -> tax calculated -> paid -> re-registration
        return ResponseEntity.ok("Transfer initiated for " + regNumber + " to " + targetState + ". Current Status: NOC_APPLIED");
    }
}

