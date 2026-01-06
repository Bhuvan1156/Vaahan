package com.vahaan.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_vehicles", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "vehicle_reg_number"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserVehicle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "vehicle_reg_number", nullable = false)
    private String vehicleRegNumber;
    
    @Column(name = "vin", nullable = false)
    private String vin;
    
    @Column(name = "state_code", nullable = false, length = 2)
    private String stateCode;
    
    @Column(name = "reg_date")
    private LocalDateTime regDate;
    
    @Column(name = "vehicle_type")
    private String vehicleType; // CAR, TWO_WHEELER, etc.
    
    @Column(name = "make")
    private String make;
    
    @Column(name = "model")
    private String model;
    
    @Column(name = "owner_name")
    private String ownerName;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

