package com.rajesh.capitalmarkets.portfolio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    List<Portfolio> findByCustomerId(Long customerId);

    Optional<Portfolio> findByCustomerIdAndSymbol(
            Long customerId,
            String symbol
    );

    boolean existsByCustomerIdAndSymbol(
            Long customerId,
            String symbol
    );
}
