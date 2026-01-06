package com.vahaan.treasury.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StateTaxSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String stateCode;
    private String vehicleType;
    private Integer ageMinYear;
    private Integer ageMaxYear;
    private Double lttPercentage;
    private Double depreciationRate;
}

