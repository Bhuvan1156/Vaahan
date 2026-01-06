package com.vahaan.treasury.service;

import com.vahaan.treasury.entity.VehicleDetails;
import com.vahaan.treasury.repository.VehicleDetailsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleDetailsService {

    private final VehicleDetailsRepository vehicleDetailsRepository;
    private final VinValidationService vinValidationService;

    /**
     * Creates and validates VehicleDetails entity
     * 
     * @param vehicleDetails VehicleDetails to create
     * @return Created VehicleDetails with validated VIN and manufacture date
     * @throws IllegalArgumentException if VIN validation fails
     */
    @Transactional
    public VehicleDetails createVehicleDetails(VehicleDetails vehicleDetails) {
        // Validate VIN structure
        VinValidationService.VinValidationResult validationResult = 
            vinValidationService.validateVin(vehicleDetails.getVinChassisNumber());

        if (!validationResult.isValid()) {
            throw new IllegalArgumentException("Invalid VIN: " + validationResult.getErrorMessage());
        }

        // Check for duplicate VIN
        if (vehicleDetailsRepository.existsByVinChassisNumber(vehicleDetails.getVinChassisNumber())) {
            throw new IllegalArgumentException("VIN already exists: " + vehicleDetails.getVinChassisNumber());
        }

        // Check for duplicate engine number
        if (vehicleDetailsRepository.existsByEngineNumber(vehicleDetails.getEngineNumber())) {
            throw new IllegalArgumentException("Engine number already exists: " + vehicleDetails.getEngineNumber());
        }

        // Set manufacture date from VIN validation result
        if (validationResult.getManufactureDate() != null) {
            vehicleDetails.setManufactureDate(validationResult.getManufactureDate());
            log.info("Manufacture date derived from VIN: {} for vehicle: {}", 
                    validationResult.getManufactureDate(), vehicleDetails.getVinChassisNumber());
        }

        VehicleDetails saved = vehicleDetailsRepository.save(vehicleDetails);
        log.info("VehicleDetails created successfully with ID: {}", saved.getId());
        
        return saved;
    }

    /**
     * Validates VIN and returns validation result
     * 
     * @param vin VIN to validate
     * @return VinValidationResult
     */
    public VinValidationService.VinValidationResult validateVin(String vin) {
        return vinValidationService.validateVin(vin);
    }

    /**
     * Finds VehicleDetails by VIN
     * 
     * @param vinChassisNumber VIN to search
     * @return Optional VehicleDetails
     */
    public java.util.Optional<VehicleDetails> findByVin(String vinChassisNumber) {
        return vehicleDetailsRepository.findByVinChassisNumber(vinChassisNumber);
    }

    /**
     * Finds VehicleDetails by Engine Number
     * 
     * @param engineNumber Engine number to search
     * @return Optional VehicleDetails
     */
    public java.util.Optional<VehicleDetails> findByEngineNumber(String engineNumber) {
        return vehicleDetailsRepository.findByEngineNumber(engineNumber);
    }
}

