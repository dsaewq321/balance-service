package com.example.balanceservice.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "balances")
@Data
@NoArgsConstructor
public class Balance {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false, unique = true)
    private String userId;

    //DECIMAL(15, 4) ：最大千亿、精度小数点4位
    @Column(name = "current_balance", nullable = false, precision = 15, scale = 4)
    private BigDecimal currentBalance = BigDecimal.ZERO;
    
    @Version
    @Column(name = "version")
    private Long version;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "balance", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Transaction> transactions = new ArrayList<>();
    
    public Balance(String userId) {
        this.userId = userId;
        this.currentBalance = BigDecimal.ZERO;
    }
    
    public Balance(String userId, BigDecimal initialBalance) {
        this.userId = userId;
        this.currentBalance = initialBalance;
    }
}