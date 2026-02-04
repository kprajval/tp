package com.neueda.milkyway.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.math.BigDecimal;
import java.util.Map;

@Service
public class PriceService {
    // Note: In a production app, move this key to application.properties
    private final String FINNHUB_KEY = "d5tpdehr01qtjet0qh10d5tpdehr01qtjet0qh1g";
    private final RestTemplate restTemplate = new RestTemplate();

    public BigDecimal getCurrentPrice(String symbol) {
        String url = "https://finnhub.io/api/v1/quote?symbol=" + symbol + "&token=" + FINNHUB_KEY;
        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("c")) {
                return new BigDecimal(response.get("c").toString());
            }
        } catch (Exception e) {
            System.err.println("Could not fetch price for " + symbol + ": " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }
}