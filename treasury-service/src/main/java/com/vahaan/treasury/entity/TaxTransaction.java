package com.vahaan.treasury.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String regNumber;
    private Double taxDue;
    private Double refundOld;
    private Double netTax;
    private Double inconvenienceFee;
    private String taxType;
    private String status;
    private LocalDateTime transactionDate;
}

