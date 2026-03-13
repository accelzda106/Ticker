package com.example.ticker.service;

import com.example.ticker.model.PortfolioItem;
import com.example.ticker.model.User;
import com.example.ticker.repository.PortfolioItemRepository;
import com.example.ticker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PortfolioService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PortfolioItemRepository portfolioItemRepository;

    // We'll need a way to get real-time prices later. For now, we'll use a mock service.
    // @Autowired
    // private PriceService priceService;

    public PortfolioDTO getPortfolio(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        List<PortfolioItem> items = portfolioItemRepository.findByUser(user);

        List<PortfolioItemDTO> itemDTOs = items.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        double totalPortfolioValue = itemDTOs.stream()
                .mapToDouble(PortfolioItemDTO::getCurrentValue)
                .sum();

        return new PortfolioDTO(user.getUsername(), user.getCashBalance(), totalPortfolioValue, itemDTOs);
    }

    private PortfolioItemDTO convertToDTO(PortfolioItem item) {
        // For now, we'll use the average cost as the "current price" for calculation.
        // In a real app, you would fetch this from a live price service.
        double currentPrice = getMockCurrentPrice(item.getSymbol());

        double currentValue = currentPrice * item.getQuantity();
        double totalCost = item.getAverageCost() * item.getQuantity();
        double unrealizedPL = currentValue - totalCost;

        return new PortfolioItemDTO(
                item.getSymbol(),
                item.getQuantity(),
                item.getAverageCost(),
                currentPrice,
                currentValue,
                unrealizedPL
        );
    }

    private double getMockCurrentPrice(String symbol) {
        // Mock price logic. For example, return average cost + a slight variation.
        // This should be replaced by a real price feed.
        PortfolioItem item = portfolioItemRepository.findAll().stream().filter(p -> p.getSymbol().equals(symbol)).findFirst().get();
        return item.getAverageCost() * (1 + (Math.random() - 0.5) * 0.1); // +/- 5% variation
    }


    // --- DTOs for returning data to the client ---

    public static class PortfolioDTO {
        private String username;
        private double cashBalance;
        private double totalPortfolioValue;
        private double totalAssets;
        private List<PortfolioItemDTO> items;

        public PortfolioDTO(String username, double cashBalance, double totalPortfolioValue, List<PortfolioItemDTO> items) {
            this.username = username;
            this.cashBalance = cashBalance;
            this.totalPortfolioValue = totalPortfolioValue;
            this.totalAssets = cashBalance + totalPortfolioValue;
            this.items = items;
        }
        // Getters...
        public String getUsername() { return username; }
        public double getCashBalance() { return cashBalance; }
        public double getTotalPortfolioValue() { return totalPortfolioValue; }
        public double getTotalAssets() { return totalAssets; }
        public List<PortfolioItemDTO> getItems() { return items; }
    }

    public static class PortfolioItemDTO {
        private String symbol;
        private int quantity;
        private double averageCost;
        private double currentPrice;
        private double currentValue;
        private double unrealizedPL;

        public PortfolioItemDTO(String symbol, int quantity, double averageCost, double currentPrice, double currentValue, double unrealizedPL) {
            this.symbol = symbol;
            this.quantity = quantity;
            this.averageCost = averageCost;
            this.currentPrice = currentPrice;
            this.currentValue = currentValue;
            this.unrealizedPL = unrealizedPL;
        }
        // Getters...
        public String getSymbol() { return symbol; }
        public int getQuantity() { return quantity; }
        public double getAverageCost() { return averageCost; }
        public double getCurrentPrice() { return currentPrice; }
        public double getCurrentValue() { return currentValue; }
        public double getUnrealizedPL() { return unrealizedPL; }
    }
}
