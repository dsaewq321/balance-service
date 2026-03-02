package com.example.balanceservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private String transactionId;
    private String userId;
    private BigDecimal amount;
    private BigDecimal endingBalance;
    private String status;
    private String errorMsg;
    private LocalDateTime timestamp;
}