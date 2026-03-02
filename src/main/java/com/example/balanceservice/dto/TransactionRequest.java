package com.example.balanceservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {
    
    @NotNull(message = "transaction list cannot be null")
    private List<SingleTransaction> transactions;
    
    private boolean checkBalance = true;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SingleTransaction {
        
        @NotBlank(message = "userId is required")
        private String userId;
        
        @NotNull(message = "amount is required")
        private BigDecimal amount;
    }
}