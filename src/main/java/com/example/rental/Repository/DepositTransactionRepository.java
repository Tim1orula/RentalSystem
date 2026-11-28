package com.example.rental.repository;

import com.example.rental.entity.DepositTransaction;
import com.example.rental.entity.DepositTransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface DepositTransactionRepository
        extends JpaRepository<DepositTransaction, Long> {

    List<DepositTransaction>
    findByDepositIdOrderByTransactionDateDesc(Long depositId);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM DepositTransaction t
        WHERE t.deposit.id = :depositId
          AND t.transactionType = :type
        """)
    BigDecimal sumByDepositAndType(
            @Param("depositId") Long depositId,
            @Param("type") DepositTransactionType type
    );
        }