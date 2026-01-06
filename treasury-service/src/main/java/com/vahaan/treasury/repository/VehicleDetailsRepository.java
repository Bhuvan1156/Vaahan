package com.vahaan.treasury.repository;

import com.vahaan.treasury.entity.VehicleDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface VehicleDetailsRepository extends JpaRepository<VehicleDetails, UUID> {
    Optional<VehicleDetails> findByVinChassisNumber(String vinChassisNumber);
    Optional<VehicleDetails> findByEngineNumber(String engineNumber);
    boolean existsByVinChassisNumber(String vinChassisNumber);
    boolean existsByEngineNumber(String engineNumber);
}

