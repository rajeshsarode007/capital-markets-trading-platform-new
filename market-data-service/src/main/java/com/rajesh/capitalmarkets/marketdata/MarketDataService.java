package com.rajesh.capitalmarkets.marketdata;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MarketDataService {

    private final MarketDataRepository marketDataRepository;

    public MarketDataService(MarketDataRepository marketDataRepository) {
        this.marketDataRepository = marketDataRepository;
    }

    public MarketData createMarketData(CreateMarketDataRequest request) {

        String symbol = request.symbol().trim().toUpperCase();

        if (marketDataRepository.existsBySymbol(symbol)) {
            throw new IllegalArgumentException(
                    "Market data already exists for symbol: " + symbol);
        }

        MarketData marketData = new MarketData(
                symbol,
                request.companyName().trim(),
                request.price(),
                request.currency().trim().toUpperCase(),
                request.exchange().trim().toUpperCase()
        );

        return marketDataRepository.save(marketData);
    }

    @Transactional(readOnly = true)
    public List<MarketData> getAllMarketData() {
        return marketDataRepository.findAll();
    }

    @Transactional(readOnly = true)
    public MarketData getMarketDataBySymbol(String symbol) {

        String normalizedSymbol = symbol.trim().toUpperCase();

        return marketDataRepository.findBySymbol(normalizedSymbol)
                .orElseThrow(() ->
                        new MarketDataNotFoundException(
                                "Market data not found for symbol: "
                                        + normalizedSymbol));
    }

    public MarketData updateMarketData(
            String symbol,
            CreateMarketDataRequest request) {

        String normalizedSymbol = symbol.trim().toUpperCase();

        MarketData marketData = getMarketDataBySymbol(normalizedSymbol);

        marketData.setCompanyName(request.companyName().trim());
        marketData.setPrice(request.price());
        marketData.setCurrency(request.currency().trim().toUpperCase());
        marketData.setExchange(request.exchange().trim().toUpperCase());

        return marketDataRepository.save(marketData);
    }

    public void deleteMarketData(String symbol) {

        MarketData marketData = getMarketDataBySymbol(symbol);

        marketDataRepository.delete(marketData);
    }
}
