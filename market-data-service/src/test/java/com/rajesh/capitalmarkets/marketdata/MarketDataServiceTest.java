package com.rajesh.capitalmarkets.marketdata;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MarketDataServiceTest {

    @Mock
    private MarketDataRepository marketDataRepository;

    @InjectMocks
    private MarketDataService marketDataService;

    private MarketData marketData;
    private CreateMarketDataRequest request;

    @BeforeEach
    void setUp() {
        marketData = new MarketData();
        marketData.setSymbol("RELIANCE");
        marketData.setCompanyName("Reliance Industries");
        marketData.setPrice(new BigDecimal("1250.50"));
        marketData.setCurrency("INR");
        marketData.setExchange("NSE");

        request = new CreateMarketDataRequest(
                "RELIANCE",
                "Reliance Industries",
                new BigDecimal("1250.50"),
                "INR",
                "NSE"
        );
    }

    @Test
    void createMarketDataSuccessfully() {
        when(marketDataRepository.existsBySymbol("RELIANCE"))
                .thenReturn(false);
        when(marketDataRepository.save(any(MarketData.class)))
                .thenReturn(marketData);

        MarketData result = marketDataService.createMarketData(request);

        assertNotNull(result);
        assertEquals("RELIANCE", result.getSymbol());
        verify(marketDataRepository).save(any(MarketData.class));
    }

    @Test
    void createMarketDataWithDuplicateSymbolThrowsException() {
        when(marketDataRepository.existsBySymbol("RELIANCE"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> marketDataService.createMarketData(request));

        verify(marketDataRepository, never()).save(any(MarketData.class));
    }

    @Test
    void getAllMarketDataSuccessfully() {
        when(marketDataRepository.findAll())
                .thenReturn(List.of(marketData));

        List<MarketData> result = marketDataService.getAllMarketData();

        assertEquals(1, result.size());
        assertEquals("RELIANCE", result.get(0).getSymbol());
    }

    @Test
    void getMarketDataBySymbolSuccessfully() {
        when(marketDataRepository.findBySymbol("RELIANCE"))
                .thenReturn(Optional.of(marketData));

        MarketData result =
                marketDataService.getMarketDataBySymbol("RELIANCE");

        assertEquals("RELIANCE", result.getSymbol());
    }

    @Test
    void getMarketDataWithUnknownSymbolThrowsException() {
        when(marketDataRepository.findBySymbol("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(MarketDataNotFoundException.class,
                () -> marketDataService.getMarketDataBySymbol("UNKNOWN"));
    }

    @Test
    void updateMarketDataSuccessfully() {
        CreateMarketDataRequest updateRequest =
                new CreateMarketDataRequest(
                        "RELIANCE",
                        "Reliance Industries Updated",
                        new BigDecimal("1300.00"),
                        "INR",
                        "NSE"
                );

        when(marketDataRepository.findBySymbol("RELIANCE"))
                .thenReturn(Optional.of(marketData));
        when(marketDataRepository.save(any(MarketData.class)))
                .thenReturn(marketData);

        MarketData result =
                marketDataService.updateMarketData("RELIANCE", updateRequest);

        assertEquals("Reliance Industries Updated", result.getCompanyName());
        assertEquals(new BigDecimal("1300.00"), result.getPrice());
        verify(marketDataRepository).save(marketData);
    }

    @Test
    void deleteMarketDataSuccessfully() {
        when(marketDataRepository.findBySymbol("RELIANCE"))
                .thenReturn(Optional.of(marketData));

        marketDataService.deleteMarketData("RELIANCE");

        verify(marketDataRepository).delete(marketData);
    }
}
