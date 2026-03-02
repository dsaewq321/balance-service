package com.example.balanceservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BalanceResponse {
    private String userId;
    private BigDecimal currentBalance;
    private LocalDateTime lastUpdated;
}