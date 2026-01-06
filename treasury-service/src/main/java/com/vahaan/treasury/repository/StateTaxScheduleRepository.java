package com.vahaan.treasury.repository;

import com.vahaan.treasury.entity.StateTaxSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StateTaxScheduleRepository extends JpaRepository<StateTaxSchedule, Long> {
    Optional<StateTaxSchedule> findByStateCodeAndVehicleTypeAndAgeMinYearLessThanEqualAndAgeMaxYearGreaterThanEqual(
            String stateCode, String vehicleType, Integer age, Integer age2);
}

