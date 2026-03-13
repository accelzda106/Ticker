package com.example.ticker.service;

import com.example.ticker.model.PortfolioItem;
import com.example.ticker.model.Transaction;
import com.example.ticker.model.User;
import com.example.ticker.repository.PortfolioItemRepository;
import com.example.ticker.repository.TransactionRepository;
import com.example.ticker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TradeService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PortfolioItemRepository portfolioItemRepository;

    @Autowired
    private PriceService priceService;

    @Transactional
    public Transaction buyStock(Long userId, String symbol, int quantity) {
        // 自動獲取目前市價
        double price = priceService.getCurrentPrice(symbol);
        if (price <= 0) throw new RuntimeException("Could not fetch price for " + symbol);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        double totalCost = quantity * price;
        if (user.getCashBalance() < totalCost) {
            throw new IllegalStateException("Insufficient funds");
        }

        user.setCashBalance(user.getCashBalance() - totalCost);
        userRepository.save(user);

        PortfolioItem portfolioItem = portfolioItemRepository.findByUserAndSymbol(user, symbol)
                .orElse(new PortfolioItem());

        if (portfolioItem.getId() == null) {
            portfolioItem.setUser(user);
            portfolioItem.setSymbol(symbol);
            portfolioItem.setQuantity(quantity);
            portfolioItem.setAverageCost(price);
        } else {
            double existingValue = portfolioItem.getAverageCost() * portfolioItem.getQuantity();
            int newQuantity = portfolioItem.getQuantity() + quantity;
            double newAverageCost = (existingValue + totalCost) / newQuantity;
            portfolioItem.setQuantity(newQuantity);
            portfolioItem.setAverageCost(newAverageCost);
        }
        portfolioItemRepository.save(portfolioItem);

        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setType(Transaction.TransactionType.BUY);
        transaction.setSymbol(symbol);
        transaction.setQuantity(quantity);
        transaction.setPrice(price);
        transaction.setTimestamp(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction sellStock(Long userId, String symbol, int quantity) {
        double price = priceService.getCurrentPrice(symbol);
        if (price <= 0) throw new RuntimeException("Could not fetch price for " + symbol);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        PortfolioItem portfolioItem = portfolioItemRepository.findByUserAndSymbol(user, symbol)
                .orElseThrow(() -> new IllegalArgumentException("Stock not found in portfolio"));

        if (portfolioItem.getQuantity() < quantity) {
            throw new IllegalStateException("Insufficient stock quantity");
        }

        double totalProceeds = quantity * price;
        user.setCashBalance(user.getCashBalance() + totalProceeds);
        userRepository.save(user);

        int newQuantity = portfolioItem.getQuantity() - quantity;
        if (newQuantity == 0) {
            portfolioItemRepository.delete(portfolioItem);
        } else {
            portfolioItem.setQuantity(newQuantity);
            portfolioItemRepository.save(portfolioItem);
        }

        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setType(Transaction.TransactionType.SELL);
        transaction.setSymbol(symbol);
        transaction.setQuantity(quantity);
        transaction.setPrice(price);
        transaction.setTimestamp(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }
}
