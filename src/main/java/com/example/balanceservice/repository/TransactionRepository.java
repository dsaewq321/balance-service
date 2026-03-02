package com.example.balanceservice.repository;

import com.example.balanceservice.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserIdOrderByCreatedAtDesc(String userId);

    Page<Transaction> findByUserId(String userId, Pageable pageable);

    List<Transaction> findByBatchId(String batchId);

    List<Transaction> findByUserIdAndCreatedAtBetween(String userId,
                                                      LocalDateTime start,
                                                      LocalDateTime end);
}