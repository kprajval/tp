package com.neueda.milkyway.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.neueda.milkyway.Entities.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserIdOrderByTransactionDateDesc(Long userId);
    List<Transaction> findByUserIdAndStockSymbolOrderByTransactionDateDesc(Long userId, String stockSymbol);
}