package com.rajesh.capitalmarkets.portfolio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;

    public PortfolioService(PortfolioRepository portfolioRepository) {
        this.portfolioRepository = portfolioRepository;
    }

    public Portfolio createPortfolio(CreatePortfolioRequest request) {

        Long customerId = request.customerId();
        String symbol = request.symbol().trim().toUpperCase();

        if (portfolioRepository.existsByCustomerIdAndSymbol(customerId, symbol)) {
            throw new IllegalArgumentException(
                    "Portfolio holding already exists for customer "
                    + customerId + " and symbol " + symbol
            );
        }

        Portfolio portfolio = new Portfolio();
        portfolio.setCustomerId(customerId);
        portfolio.setSymbol(symbol);
        portfolio.setQuantity(request.quantity());
        portfolio.setAveragePurchasePrice(request.averagePurchasePrice());

        return portfolioRepository.save(portfolio);
    }

    @Transactional(readOnly = true)
    public List<Portfolio> getCustomerPortfolios(Long customerId) {

        return portfolioRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public Portfolio getPortfolioByCustomerAndSymbol(
            Long customerId,
            String symbol) {

        String normalizedSymbol = symbol.trim().toUpperCase();

        return portfolioRepository
                .findByCustomerIdAndSymbol(customerId, normalizedSymbol)
                .orElseThrow(() -> new PortfolioNotFoundException(
                        "Portfolio holding not found for customer "
                        + customerId + " and symbol " + normalizedSymbol
                ));
    }

    public Portfolio updatePortfolio(
            Long customerId,
            String symbol,
            CreatePortfolioRequest request) {

        Portfolio portfolio =
                getPortfolioByCustomerAndSymbol(customerId, symbol);

        if (!customerId.equals(request.customerId())
                || !symbol.trim().equalsIgnoreCase(request.symbol())) {
            throw new IllegalArgumentException(
                    "Customer ID and symbol in request must match the portfolio path"
            );
        }

        portfolio.setQuantity(request.quantity());
        portfolio.setAveragePurchasePrice(request.averagePurchasePrice());

        return portfolioRepository.save(portfolio);
    }

    public void deletePortfolio(Long customerId, String symbol) {

        Portfolio portfolio =
                getPortfolioByCustomerAndSymbol(customerId, symbol);

        portfolioRepository.delete(portfolio);
    }
}
