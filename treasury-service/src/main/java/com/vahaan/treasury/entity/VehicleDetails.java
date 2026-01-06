package com.vahaan.treasury.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "vehicle_details", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "vinChassisNumber"),
           @UniqueConstraint(columnNames = "engineNumber")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDetails {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "vin_chassis_number", nullable = false, unique = true, length = 17)
    @NotBlank(message = "VIN/Chassis Number is required")
    @Size(min = 17, max = 17, message = "VIN/Chassis Number must be exactly 17 characters")
    @Pattern(regexp = "^[A-HJ-NPR-Z0-9]{17}$", message = "VIN must contain only valid characters (no I, O, Q)")
    private String vinChassisNumber;
    
    @Column(name = "engine_number", nullable = false, unique = true)
    @NotBlank(message = "Engine Number is required")
    private String engineNumber;
    
    @Column(name = "hsrp_code")
    private String hsrpCode; // High Security Registration Plate code
    
    @Column(name = "manufacture_date")
    private LocalDate manufactureDate; // Derived from 10th digit of VIN
    
    @Enumerated(EnumType.STRING)
    @Column(name = "fuel_type", nullable = false)
    @NotNull(message = "Fuel Type is required")
    private FuelType fuelType;
    
    @Column(name = "unladen_weight", nullable = false)
    @NotNull(message = "Unladen Weight is required")
    @Positive(message = "Unladen Weight must be positive")
    @DecimalMin(value = "0.0", inclusive = false, message = "Unladen Weight must be greater than 0")
    private Double unladenWeight; // in kg
    
    @Column(name = "cubic_capacity", nullable = false)
    @NotNull(message = "Cubic Capacity is required")
    @Positive(message = "Cubic Capacity must be positive")
    @DecimalMin(value = "0.0", inclusive = false, message = "Cubic Capacity must be greater than 0")
    private Double cubicCapacity; // in cc
    
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
}

