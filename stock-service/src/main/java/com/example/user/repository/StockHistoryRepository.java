package com.example.user.repository;

import com.example.user.model.StockHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockHistoryRepository  extends JpaRepository<StockHistory,Long> {
    List<StockHistory> findByStockIdOrderByTimestampDesc(Long stockId);
}
