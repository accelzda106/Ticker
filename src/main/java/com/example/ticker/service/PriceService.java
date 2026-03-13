package com.example.ticker.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class PriceService {

    // 這裡填入您申請的 API Key (範例使用 Finnhub)
    private final String API_KEY = "YOUR_FREE_API_KEY"; 
    private final RestTemplate restTemplate = new RestTemplate();

    public double getCurrentPrice(String symbol) {
        // 為了讓您現在就能跑，我先寫一個邏輯：
        // 如果有 API Key 就去抓真實資料，沒有就回傳一個隨機模擬價
        if (API_KEY.equals("YOUR_FREE_API_KEY")) {
            return 500 + (Math.random() * 100); // 模擬 500~600 之間的價格
        }

        try {
            String url = String.format("https://finnhub.io/api/v1/quote?symbol=%s&token=%s", symbol, API_KEY);
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            // Finnhub 的回傳欄位 "c" 代表 Current Price
            return Double.parseDouble(response.get("c").toString());
        } catch (Exception e) {
            return 0.0;
        }
    }
}
