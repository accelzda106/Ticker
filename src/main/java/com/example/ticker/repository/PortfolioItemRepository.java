package com.example.ticker.repository;

import com.example.ticker.model.PortfolioItem;
import com.example.ticker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioItemRepository extends JpaRepository<PortfolioItem, Long> {
    Optional<PortfolioItem> findByUserAndSymbol(User user, String symbol);
    List<PortfolioItem> findByUser(User user);
}
