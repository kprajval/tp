package com.neueda.milkyway.Service;

import com.neueda.milkyway.Entities.*;
import com.neueda.milkyway.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class TradeService {
    @Autowired private UserRepository userRepository;
    @Autowired private HoldingRepository holdingRepository;
    @Autowired private WatchlistRepository watchlistRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private PriceService priceService;

    @Transactional
    public void buyStock(Long userId, String symbol, int quantity) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        BigDecimal price = priceService.getCurrentPrice(symbol);
        BigDecimal cost = price.multiply(new BigDecimal(quantity));

        if (user.getCashBalance().compareTo(cost) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        user.setCashBalance(user.getCashBalance().subtract(cost));
        userRepository.save(user);

        Holding holding = holdingRepository.findByUserIdAndStockSymbol(userId, symbol)
            .orElse(new Holding());
        holding.setUser(user);
        holding.setStockSymbol(symbol);

        // Initialize for new holdings
        if (holding.getId() == null) {
            holding.setQuantity(0);
            holding.setCostBasis(BigDecimal.ZERO);
        }

        // Calculate new average cost basis
        BigDecimal currentTotalCost = holding.getCostBasis().multiply(new BigDecimal(holding.getQuantity()));
        BigDecimal newTotalCost = currentTotalCost.add(cost);
        int newQuantity = holding.getQuantity() + quantity;
        holding.setQuantity(newQuantity);
        holding.setCostBasis(newTotalCost.divide(new BigDecimal(newQuantity), 4, RoundingMode.HALF_UP));

        holdingRepository.save(holding);

        // Record transaction
        Transaction transaction = new Transaction(user, symbol, Transaction.TransactionType.BUY,
                                                quantity, price, cost);
        transactionRepository.save(transaction);
    }

    @Transactional
    public void sellStock(Long userId, String symbol, int quantity) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Holding holding = holdingRepository.findByUserIdAndStockSymbol(userId, symbol)
            .orElseThrow(() -> new RuntimeException("You don't own this stock"));

        if (holding.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient shares");
        }

        BigDecimal price = priceService.getCurrentPrice(symbol);
        BigDecimal proceeds = price.multiply(new BigDecimal(quantity));

        user.setCashBalance(user.getCashBalance().add(proceeds));
        userRepository.save(user);

        int newQuantity = holding.getQuantity() - quantity;
        if (newQuantity == 0) {
            holdingRepository.delete(holding);
        } else {
            holding.setQuantity(newQuantity);
            holdingRepository.save(holding);
        }

        // Record transaction
        Transaction transaction = new Transaction(user, symbol, Transaction.TransactionType.SELL,
                                                quantity, price, proceeds);
        transactionRepository.save(transaction);
    }

    @Transactional
    public void addToWatchlist(Long userId, String symbol) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        // Check if already in watchlist
        boolean exists = watchlistRepository.findByUserId(userId).stream()
            .anyMatch(w -> w.getStockSymbol().equals(symbol));

        if (!exists) {
            Watchlist watchlist = new Watchlist();
            watchlist.setUser(user);
            watchlist.setStockSymbol(symbol);
            watchlistRepository.save(watchlist);
        }
    }

    @Transactional
    public void removeFromWatchlist(Long userId, String symbol) {
        watchlistRepository.findByUserId(userId).stream()
            .filter(w -> w.getStockSymbol().equals(symbol))
            .findFirst()
            .ifPresent(watchlistRepository::delete);
    }
}