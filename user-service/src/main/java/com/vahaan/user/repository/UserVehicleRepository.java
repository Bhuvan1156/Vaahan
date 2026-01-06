package com.vahaan.user.repository;

import com.vahaan.user.entity.User;
import com.vahaan.user.entity.UserVehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserVehicleRepository extends JpaRepository<UserVehicle, UUID> {
    List<UserVehicle> findByUser(User user);
    List<UserVehicle> findByUserId(UUID userId);
    Optional<UserVehicle> findByVehicleRegNumber(String regNumber);
    Optional<UserVehicle> findByVin(String vin);
}

