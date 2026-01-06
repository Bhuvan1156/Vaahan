package com.vahaan.compliance.service;

import com.vahaan.common.dto.VehicleDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class VahanIntegrationService {

    public VehicleDTO fetchVehicleDetails(String regNumber) {
        // Mock Vahan API call
        return VehicleDTO.builder()
                .regNumber(regNumber)
                .vin("VIN1234567890")
                .stateCode("MH")
                .regDate(LocalDate.now().minusYears(5))
                .originalInvoiceValue(1000000.0)
                .vehicleType("CAR")
                .build();
    }
}

