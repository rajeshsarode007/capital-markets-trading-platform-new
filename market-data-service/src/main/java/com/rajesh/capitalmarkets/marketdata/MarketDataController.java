package com.rajesh.capitalmarkets.marketdata;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/market-data")
public class MarketDataController {

    private final MarketDataService marketDataService;

    public MarketDataController(MarketDataService marketDataService) {
        this.marketDataService = marketDataService;
    }

    // Create market data
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MarketData createMarketData(
            @Valid @RequestBody CreateMarketDataRequest request) {

        return marketDataService.createMarketData(request);
    }

    // Get all market data
    @GetMapping
    public List<MarketData> getAllMarketData() {
        return marketDataService.getAllMarketData();
    }

    // Get market data by stock symbol
    @GetMapping("/{symbol}")
    public MarketData getMarketDataBySymbol(
            @PathVariable String symbol) {

        return marketDataService.getMarketDataBySymbol(symbol);
    }

    // Update market data
    @PutMapping("/{symbol}")
    public MarketData updateMarketData(
            @PathVariable String symbol,
            @Valid @RequestBody CreateMarketDataRequest request) {

        return marketDataService.updateMarketData(symbol, request);
    }

    // Delete market data
    @DeleteMapping("/{symbol}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMarketData(@PathVariable String symbol) {
        marketDataService.deleteMarketData(symbol);
    }
}
