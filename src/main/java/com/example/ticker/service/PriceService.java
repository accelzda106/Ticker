package com.example.ticker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import java.util.Map;

@Service
public class PriceService {

    @Value("${fugle.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public double getCurrentPrice(String symbol) {
        // 如果 API Key 沒有被設定，就回傳一個隨機模擬價
        if (apiKey == null || apiKey.equals("YOUR_FUGLE_API_KEY_HERE") || apiKey.isEmpty()) {
            // 模擬台股 10~1000 之間的價格
            return 10 + (Math.random() * 990); 
        }

        try {
            // Fugle MarketData API endpoint for current quote
            String url = String.format("https://api.fugle.tw/marketdata/v1.0/stock/intraday/quote/%s", symbol);
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-API-KEY", apiKey);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            
            if (response.getBody() != null && response.getBody().containsKey("lastPrice")) {
                // Fugle 回傳的即時成交價欄位通常在 lastPrice 或 close
                return Double.parseDouble(response.getBody().get("lastPrice").toString());
            } else if (response.getBody() != null && response.getBody().containsKey("closePrice")) {
                // 如果沒有成交價，可能回傳平盤價
                return Double.parseDouble(response.getBody().get("closePrice").toString());
            }
            throw new RuntimeException("Invalid response from price API for symbol: " + symbol);
        } catch (Exception e) {
            System.err.println("Error fetching price for " + symbol + ": " + e.getMessage());
            // 如果抓不到，為了不讓程式崩潰，暫時回傳一個模擬價，或者您可以選擇拋出例外
            return 100.0;
        }
    }
}
