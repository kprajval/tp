package com.neueda.milkyway.Controller;

import com.neueda.milkyway.Entities.User;
import com.neueda.milkyway.Repository.UserRepository;
import com.neueda.milkyway.Service.TradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/trade")
public class TradeRestController {

    @Autowired
    private TradeService tradeService;
    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @PostMapping("/buy")
    public Map<String, Object> buyStock(@RequestBody Map<String, Object> payload) {
        try {
            String symbol = (String) payload.get("symbol");
            int quantity = (Integer) payload.get("quantity");
            tradeService.buyStock(getCurrentUser().getId(), symbol, quantity);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    @PostMapping("/sell")
    public Map<String, Object> sellStock(@RequestBody Map<String, Object> payload) {
        try {
            String symbol = (String) payload.get("symbol");
            int quantity = (Integer) payload.get("quantity");
            tradeService.sellStock(getCurrentUser().getId(), symbol, quantity);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    @PostMapping("/watchlist/add")
    public Map<String, Object> addToWatchlist(@RequestBody Map<String, Object> payload) {
        try {
            String symbol = (String) payload.get("symbol");
            tradeService.addToWatchlist(getCurrentUser().getId(), symbol);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    @PostMapping("/watchlist/remove")
    public Map<String, Object> removeFromWatchlist(@RequestBody Map<String, Object> payload) {
        try {
            String symbol = (String) payload.get("symbol");
            tradeService.removeFromWatchlist(getCurrentUser().getId(), symbol);
            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }
}