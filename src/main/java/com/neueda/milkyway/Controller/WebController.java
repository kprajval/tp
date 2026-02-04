package com.neueda.milkyway.Controller;

import com.neueda.milkyway.Entities.*;
import com.neueda.milkyway.Repository.*;
import com.neueda.milkyway.Service.TradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class WebController {

    @Autowired private UserRepository userRepository;
    @Autowired private HoldingRepository holdingRepository;
    @Autowired private WatchlistRepository watchlistRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private TradeService tradeService;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/login")
    public String login() {
        return "Login";
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        User user = getCurrentUser();
        model.addAttribute("cashBalance", user.getCashBalance());
        model.addAttribute("holdings", holdingRepository.findByUserId(user.getId()));
        return "Dashboard";
    }

    @GetMapping("/performance")
    public String performance(Model model) {
        User user = getCurrentUser();
        
        // Simplified data for JS
        List<Map<String, Object>> holdingsData = holdingRepository.findByUserId(user.getId()).stream()
            .map(h -> {
                Map<String, Object> map = new HashMap<>();
                map.put("stockSymbol", h.getStockSymbol());
                map.put("quantity", h.getQuantity());
                map.put("costBasis", h.getCostBasis());
                return map;
            })
            .collect(Collectors.toList());
        
        // Add sample data if empty
        if (holdingsData.isEmpty()) {
            Map<String, Object> sample = new HashMap<>();
            sample.put("stockSymbol", "AAPL");
            sample.put("quantity", 10);
            sample.put("costBasis", BigDecimal.valueOf(1500.00));
            holdingsData.add(sample);
        }
        
        List<String> watchlistSymbols = watchlistRepository.findByUserId(user.getId()).stream()
            .map(Watchlist::getStockSymbol)
            .collect(Collectors.toList());
        
        // Add sample if empty
        if (watchlistSymbols.isEmpty()) {
            watchlistSymbols.add("TSLA");
            watchlistSymbols.add("NVDA");
        }
        
        List<Map<String, Object>> transactionsData = transactionRepository.findByUserIdOrderByTransactionDateDesc(user.getId()).stream()
            .map(t -> {
                Map<String, Object> map = new HashMap<>();
                map.put("transactionDate", t.getTransactionDate().toString());
                map.put("stockSymbol", t.getStockSymbol());
                map.put("transactionType", t.getTransactionType().toString());
                map.put("quantity", t.getQuantity());
                map.put("pricePerShare", t.getPricePerShare());
                map.put("totalAmount", t.getTotalAmount());
                return map;
            })
            .collect(Collectors.toList());
        
        // Add sample if empty
        if (transactionsData.isEmpty()) {
            Map<String, Object> sample = new HashMap<>();
            sample.put("transactionDate", LocalDateTime.now().toString());
            sample.put("stockSymbol", "AAPL");
            sample.put("transactionType", "BUY");
            sample.put("quantity", 10);
            sample.put("pricePerShare", BigDecimal.valueOf(150.00));
            sample.put("totalAmount", BigDecimal.valueOf(1500.00));
            transactionsData.add(sample);
        }
        
        model.addAttribute("holdingsData", holdingsData);
        model.addAttribute("watchlistSymbols", watchlistSymbols);
        model.addAttribute("transactionsData", transactionsData);
        return "Performance";
    }

    @GetMapping("/market")
    public String marketLookup() { return "MarketLookup"; }
}