package com.rajesh.capitalmarkets.portfolio;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portfolios")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @PostMapping
    public ResponseEntity<Portfolio> createPortfolio(
            @Valid @RequestBody CreatePortfolioRequest request) {

        Portfolio portfolio = portfolioService.createPortfolio(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(portfolio);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Portfolio>> getCustomerPortfolios(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                portfolioService.getCustomerPortfolios(customerId)
        );
    }

    @GetMapping("/customer/{customerId}/symbol/{symbol}")
    public ResponseEntity<Portfolio> getPortfolioByCustomerAndSymbol(
            @PathVariable Long customerId,
            @PathVariable String symbol) {

        return ResponseEntity.ok(
                portfolioService.getPortfolioByCustomerAndSymbol(
                        customerId, symbol
                )
        );
    }

    @PutMapping("/customer/{customerId}/symbol/{symbol}")
    public ResponseEntity<Portfolio> updatePortfolio(
            @PathVariable Long customerId,
            @PathVariable String symbol,
            @Valid @RequestBody CreatePortfolioRequest request) {

        return ResponseEntity.ok(
                portfolioService.updatePortfolio(
                        customerId, symbol, request
                )
        );
    }

    @DeleteMapping("/customer/{customerId}/symbol/{symbol}")
    public ResponseEntity<Void> deletePortfolio(
            @PathVariable Long customerId,
            @PathVariable String symbol) {

        portfolioService.deletePortfolio(customerId, symbol);

        return ResponseEntity.noContent().build();
    }
}
