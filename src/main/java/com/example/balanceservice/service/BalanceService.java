package com.example.balanceservice.service;

import com.example.balanceservice.dto.TransactionRequest;
import com.example.balanceservice.dto.TransactionResponse;
import com.example.balanceservice.model.Balance;
import com.example.balanceservice.model.Transaction;
import com.example.balanceservice.repository.BalanceRepository;
import com.example.balanceservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BalanceService {

    private final BalanceRepository balanceRepository;
    private final TransactionRepository transactionRepository;

    private final Map<String, Object> userLocksMap = new ConcurrentHashMap<>();


    /**
     * 4.In BalanceService, create a function to issue transactions.
     * a.Ensure the function is concurrency-safe.
     * b.Support an option called checkBalance. if it’s true, negative balances are not allowed.
     * c.Support multiple transactions to different users in a single call.
     * d.Every transaction should have a column called endingBalance to record the balance after this transaction.
     */
    @Transactional(rollbackFor = Exception.class)
    public List<TransactionResponse> transactions(TransactionRequest request) {
        String batchId = UUID.randomUUID().toString();
        log.info("Processing batch transaction: {}, size: {}", batchId, request.getTransactions().size());

        List<TransactionResponse> responses = new ArrayList<>();

        // Map<userId, List<TransactionRequest.SingleTransaction>>
        Map<String, List<TransactionRequest.SingleTransaction>> transactionsByUser =
                request.getTransactions().stream()
                        .collect(Collectors.groupingBy(TransactionRequest.SingleTransaction::getUserId));

        // process each user's transactions
        for (Map.Entry<String, List<TransactionRequest.SingleTransaction>> entry :
                transactionsByUser.entrySet()) {
            String userId = entry.getKey();
            List<TransactionRequest.SingleTransaction> userTransactions = entry.getValue();


            TransactionResponse response = processUserTransactions(
                    userId, userTransactions, request.isCheckBalance(), batchId);
            responses.add(response);
        }

        log.info("completed batch transaction: {}, processed {} users", batchId, responses.size());
        return responses;
    }

    /**
     * transactions for single user
     */
    @Transactional
    public TransactionResponse processUserTransactions(
            String userId,
            List<TransactionRequest.SingleTransaction> transactions,
            boolean checkBalance,
            String batchId) {

        // 使用用户锁和同步机制保证单个用户的操作并发安全
        Object userLock = userLocksMap.computeIfAbsent(userId, k -> new Object());
        synchronized (userLock) {
            try {
                // 使用JPA的排他锁保证数据库操作一致性
                Balance balance = balanceRepository.findByUserIdWithLock(userId)
                        .orElseGet(() -> {
                            log.info("create a new balance for user: {}", userId);
                            return balanceRepository.save(new Balance(userId));
                        });

                BigDecimal totalAmount = transactions.stream()
                        .map(TransactionRequest.SingleTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                //b.Support an option called checkBalance. if it’s true, negative balances are not allowed.
                if (checkBalance) {
                    BigDecimal newBalance = balance.getCurrentBalance().add(totalAmount);
                    if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                        String error = String.format(
                                "negative balances are not allowed. user: %s. current: %s, " +
                                        "required: %s",
                                userId, balance.getCurrentBalance(), totalAmount.abs()
                        );
                        log.warn(error);
                        return createErrorResponse(userId, error);
                    }
                }

                //
                BigDecimal runningBalance = balance.getCurrentBalance();
                List<Transaction> savedTransactions = new ArrayList<>();

                for (TransactionRequest.SingleTransaction tx : transactions) {
                    // 统一使用 runningBalance.add 操作 ；如果是扣款，则amount传负数
                    runningBalance = runningBalance.add(tx.getAmount());

                    Transaction transaction = new Transaction();
                    transaction.setUserId(userId);
                    transaction.setAmount(tx.getAmount());
                    transaction.setEndingBalance(runningBalance);
                    transaction.setBalance(balance);
                    transaction.setBatchId(batchId);
                    transaction.setStatus(Transaction.TransactionStatus.SUCCESS);

                    savedTransactions.add(transactionRepository.save(transaction));
                }

                balance.setCurrentBalance(runningBalance);
                balanceRepository.save(balance);

                log.info("successfully processed {} transactions for user {}. new balance is : {}",
                        transactions.size(), userId, runningBalance);

                TransactionResponse response = new TransactionResponse();
                response.setUserId(userId);
                response.setStatus("SUCCESS");
                response.setEndingBalance(runningBalance);
                response.setTimestamp(savedTransactions.get(savedTransactions.size() - 1).getCreatedAt());
                return response;
            } catch (Exception e) {
                log.error("error processing transactions for user {}: {}", userId, e.getMessage(), e);
                return createErrorResponse(userId, e.getMessage());
            } finally {
                userLocksMap.remove(userId);
            }
        }
    }

    /**
     * Get balance with userId
     */
    @Transactional(readOnly = true)
    public BigDecimal getUserBalance(String userId) {
        return balanceRepository.findByUserId(userId)
                .map(Balance::getCurrentBalance)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * Get transaction history with userId
     */
    @Transactional(readOnly = true)
    public List<Transaction> getUserTransactionsHistory(String userId) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }


    private TransactionResponse createErrorResponse(String userId, String errorMsg) {
        TransactionResponse response = new TransactionResponse();
        response.setUserId(userId);
        response.setStatus("FAILED");
        response.setErrorMsg(errorMsg);
        response.setEndingBalance(BigDecimal.ZERO);
        response.setTimestamp(java.time.LocalDateTime.now());
        return response;
    }
}