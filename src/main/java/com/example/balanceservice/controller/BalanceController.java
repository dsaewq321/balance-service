package com.example.balanceservice.controller;

import com.example.balanceservice.dto.BalanceResponse;
import com.example.balanceservice.dto.TransactionRequest;
import com.example.balanceservice.dto.TransactionResponse;
import com.example.balanceservice.model.Transaction;
import com.example.balanceservice.service.BalanceService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/balances")
@AllArgsConstructor
public class BalanceController {

    private final BalanceService balanceService;


    /**
     * issue transactions
     *
     * @param request
     * @return
     */
    @PostMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> transactions(
            @Valid @RequestBody TransactionRequest request) {
        List<TransactionResponse> responses = balanceService.transactions(request);
        boolean hasFailures = responses.stream().anyMatch(r -> "FAILED".equals(r.getStatus()));
        HttpStatus status = hasFailures ? HttpStatus.MULTI_STATUS : HttpStatus.OK;
        return new ResponseEntity<>(responses, status);
    }


    /**
     * get balance by userId
     *
     * @param userId
     * @return
     */
    @GetMapping("/{userId}")
    public ResponseEntity<BalanceResponse> getUserBalance(@PathVariable String userId) {
        BigDecimal balance = balanceService.getUserBalance(userId);
        BalanceResponse response = new BalanceResponse(userId,balance,LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    /**
     * get TransactionsHistory by userId
     *
     * @param userId
     * @return
     */
    @GetMapping("/transactionsHistory/{userId}")
    public ResponseEntity<List<Transaction>> getUserTransactionsHistory(@PathVariable String userId) {
        List<Transaction> transactions = balanceService.getUserTransactionsHistory(userId);
        return ResponseEntity.ok(transactions);
    }


}