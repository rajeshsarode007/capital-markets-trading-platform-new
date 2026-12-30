package com.rajesh.capitalmarkets.settlement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    List<Settlement> findByCustomerId(Long customerId);

    Optional<Settlement> findByTradeId(Long tradeId);

    boolean existsByTradeId(Long tradeId);

    List<Settlement> findByStatus(String status);
}
