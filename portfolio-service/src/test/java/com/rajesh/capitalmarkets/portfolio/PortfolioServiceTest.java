package com.rajesh.capitalmarkets.portfolio;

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
class PortfolioServiceTest {

    @Mock
    private PortfolioRepository portfolioRepository;

    @InjectMocks
    private PortfolioService portfolioService;

    private Portfolio portfolio;
    private CreatePortfolioRequest request;

    @BeforeEach
    void setUp() {
        portfolio = new Portfolio();
        portfolio.setCustomerId(101L);
        portfolio.setSymbol("RELIANCE");
        portfolio.setQuantity(10);
        portfolio.setAveragePurchasePrice(new BigDecimal("1250.50"));

        request = new CreatePortfolioRequest(
                101L,
                "RELIANCE",
                10,
                new BigDecimal("1250.50")
        );
    }

    @Test
    void createPortfolioSuccessfully() {
        when(portfolioRepository.existsByCustomerIdAndSymbol(101L, "RELIANCE"))
                .thenReturn(false);
        when(portfolioRepository.save(any(Portfolio.class)))
                .thenReturn(portfolio);

        Portfolio result = portfolioService.createPortfolio(request);

        assertNotNull(result);
        assertEquals("RELIANCE", result.getSymbol());
        assertEquals(10, result.getQuantity());

        verify(portfolioRepository).save(any(Portfolio.class));
    }

    @Test
    void createDuplicatePortfolioThrowsException() {
        when(portfolioRepository.existsByCustomerIdAndSymbol(101L, "RELIANCE"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> portfolioService.createPortfolio(request)
        );

        verify(portfolioRepository, never()).save(any(Portfolio.class));
    }

    @Test
    void getCustomerPortfoliosSuccessfully() {
        when(portfolioRepository.findByCustomerId(101L))
                .thenReturn(List.of(portfolio));

        List<Portfolio> result =
                portfolioService.getCustomerPortfolios(101L);

        assertEquals(1, result.size());
        assertEquals("RELIANCE", result.get(0).getSymbol());
    }

    @Test
    void getPortfolioByCustomerAndSymbolSuccessfully() {
        when(portfolioRepository.findByCustomerIdAndSymbol(101L, "RELIANCE"))
                .thenReturn(Optional.of(portfolio));

        Portfolio result =
                portfolioService.getPortfolioByCustomerAndSymbol(
                        101L, "RELIANCE"
                );

        assertEquals("RELIANCE", result.getSymbol());
    }

    @Test
    void getMissingPortfolioThrowsException() {
        when(portfolioRepository.findByCustomerIdAndSymbol(101L, "UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                PortfolioNotFoundException.class,
                () -> portfolioService.getPortfolioByCustomerAndSymbol(
                        101L, "UNKNOWN"
                )
        );
    }

    @Test
    void updatePortfolioSuccessfully() {
        CreatePortfolioRequest updateRequest =
                new CreatePortfolioRequest(
                        101L,
                        "RELIANCE",
                        20,
                        new BigDecimal("1300.00")
                );

        when(portfolioRepository.findByCustomerIdAndSymbol(101L, "RELIANCE"))
                .thenReturn(Optional.of(portfolio));
        when(portfolioRepository.save(any(Portfolio.class)))
                .thenReturn(portfolio);

        Portfolio result = portfolioService.updatePortfolio(
                101L, "RELIANCE", updateRequest
        );

        assertEquals(20, result.getQuantity());
        assertEquals(
                new BigDecimal("1300.00"),
                result.getAveragePurchasePrice()
        );

        verify(portfolioRepository).save(portfolio);
    }

    @Test
    void deletePortfolioSuccessfully() {
        when(portfolioRepository.findByCustomerIdAndSymbol(101L, "RELIANCE"))
                .thenReturn(Optional.of(portfolio));

        portfolioService.deletePortfolio(101L, "RELIANCE");

        verify(portfolioRepository).delete(portfolio);
    }
}
