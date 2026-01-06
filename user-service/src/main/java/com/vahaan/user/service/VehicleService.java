package com.vahaan.user.service;

import com.vahaan.common.dto.UserVehicleDTO;
import com.vahaan.user.entity.User;
import com.vahaan.user.entity.UserVehicle;
import com.vahaan.user.repository.UserRepository;
import com.vahaan.user.repository.UserVehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service to fetch vehicles registered under a user's Aadhaar
 * In production, this should integrate with Vahan/Sarathi API to fetch real vehicle data
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleService {
    
    private final UserRepository userRepository;
    private final UserVehicleRepository userVehicleRepository;
    
    /**
     * Fetch all vehicles registered under user's Aadhaar
     * This should integrate with Vahan API to fetch real-time data
     */
    @Transactional(readOnly = true)
    public List<UserVehicleDTO> getUserVehicles(String aadhaarNumber) {
        Optional<User> userOpt = userRepository.findByAadhaarNumber(aadhaarNumber);
        
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        
        User user = userOpt.get();
        
        // Fetch vehicles from database
        List<UserVehicle> vehicles = userVehicleRepository.findByUser(user);
        
        // TODO: If no vehicles in DB, fetch from Vahan API
        // if (vehicles.isEmpty()) {
        //     vehicles = fetchVehiclesFromVahanAPI(aadhaarNumber);
        // }
        
        return vehicles.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get vehicle details by vehicle ID
     */
    @Transactional(readOnly = true)
    public Optional<UserVehicleDTO> getVehicleById(UUID vehicleId) {
        return userVehicleRepository.findById(vehicleId)
                .map(this::convertToDTO);
    }
    
    /**
     * Select a vehicle for transfer (this will be used to start the transfer process)
     */
    @Transactional
    public UserVehicleDTO selectVehicleForTransfer(UUID userId, UUID vehicleId, String targetStateCode) {
        Optional<UserVehicle> vehicleOpt = userVehicleRepository.findById(vehicleId);
        
        if (vehicleOpt.isEmpty()) {
            throw new IllegalArgumentException("Vehicle not found");
        }
        
        UserVehicle vehicle = vehicleOpt.get();
        
        // Verify that the vehicle belongs to the user
        if (!vehicle.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Vehicle does not belong to this user");
        }
        
        // TODO: Initialize transfer process
        // This will trigger the backend workflow:
        // 1. Fetch complete vehicle details
        // 2. Calculate tax
        // 3. Generate NOC
        // etc.
        
        log.info("Vehicle {} selected for transfer from {} to {}", 
                vehicle.getVehicleRegNumber(), vehicle.getStateCode(), targetStateCode);
        
        return convertToDTO(vehicle);
    }
    
    /**
     * Fetch vehicles from Vahan API (to be implemented)
     * This should call the compliance-service or directly call Vahan API
     * TODO: Integrate with compliance-service or Vahan API
     */
    @SuppressWarnings("unused")
    private List<UserVehicle> fetchVehiclesFromVahanAPI(String aadhaarNumber) {
        // TODO: Integrate with compliance-service or Vahan API
        // Example:
        // complianceServiceClient.getVehiclesByAadhaar(aadhaarNumber)
        return List.of();
    }
    
    private UserVehicleDTO convertToDTO(UserVehicle vehicle) {
        return UserVehicleDTO.builder()
                .vehicleId(vehicle.getId())
                .regNumber(vehicle.getVehicleRegNumber())
                .vin(vehicle.getVin())
                .stateCode(vehicle.getStateCode())
                .regDate(vehicle.getRegDate() != null ? 
                        vehicle.getRegDate().toLocalDate() : null)
                .vehicleType(vehicle.getVehicleType())
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .ownerName(vehicle.getOwnerName())
                .build();
    }
}

