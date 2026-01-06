package com.vahaan.user.controller;

import com.vahaan.common.dto.UserVehicleDTO;
import com.vahaan.common.dto.VehicleDTO;
import com.vahaan.common.dto.VehicleSelectionRequestDTO;
import com.vahaan.user.service.DocumentService;
import com.vahaan.user.service.VehicleService;
import com.vahaan.user.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User vehicle management and document generation APIs")
public class UserController {

    private final DocumentService documentService;
    private final VehicleService vehicleService;
    private final JwtUtil jwtUtil;

    @GetMapping("/vehicles")
    @Operation(
            summary = "Get User Vehicles",
            description = "Fetches all vehicles registered under the authenticated user's Aadhaar number. " +
                    "This will fetch vehicles from the database and/or Vahan API."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicles fetched successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing token"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<UserVehicleDTO>> getUserVehicles(
            @Parameter(description = "JWT token in Authorization header", required = true)
            @RequestHeader("Authorization") String authHeader) {
        
        String token = extractToken(authHeader);
        String aadhaarNumber = jwtUtil.extractAadhaarNumber(token);
        
        List<UserVehicleDTO> vehicles = vehicleService.getUserVehicles(aadhaarNumber);
        return ResponseEntity.ok(vehicles);
    }

    @PostMapping("/vehicles/select")
    @Operation(
            summary = "Select Vehicle for Transfer",
            description = "Selects a vehicle for inter-state transfer. " +
                    "This initiates the backend process: fetches vehicle details, calculates tax, and starts the transfer workflow."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle selected successfully, transfer process initiated"),
            @ApiResponse(responseCode = "400", description = "Invalid request or vehicle does not belong to user"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing token"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserVehicleDTO> selectVehicleForTransfer(
            @Parameter(description = "JWT token in Authorization header", required = true)
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody VehicleSelectionRequestDTO request) {
        
        String token = extractToken(authHeader);
        String userId = jwtUtil.extractUserId(token);
        
        UserVehicleDTO vehicle = vehicleService.selectVehicleForTransfer(
                UUID.fromString(userId),
                request.getVehicleId(),
                request.getTargetStateCode()
        );
        return ResponseEntity.ok(vehicle);
    }

    @PostMapping("/documents/form16")
    @Operation(
            summary = "Generate Form 16",
            description = "Generates RTO Form 16 PDF document for the specified vehicle"
    )
    public ResponseEntity<byte[]> generateForm16(@RequestBody VehicleDTO vehicle, @RequestParam String ownerName) {
        byte[] pdf = documentService.generateRtoForm16(vehicle, ownerName);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=form16.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
    
    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        throw new IllegalArgumentException("Invalid authorization header");
    }
}

