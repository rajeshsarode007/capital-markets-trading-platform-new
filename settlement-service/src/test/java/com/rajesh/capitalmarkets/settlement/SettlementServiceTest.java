package com.rajesh.capitalmarkets.settlement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SettlementServiceTest {

    @Mock
    private SettlementRepository settlementRepository;

    @InjectMocks
    private SettlementService settlementService;

    private CreateSettlementRequest request;

    @BeforeEach
    void setUp() {
        request = new CreateSettlementRequest(
                1001L,
                501L,
                "TCS",
                new BigDecimal("10"),
                new BigDecimal("35000.00"),
                "BUY"
        );
    }

    @Test
    void createSettlementSuccessfully() {

        when(settlementRepository.existsByTradeId(1001L))
                .thenReturn(false);

        when(settlementRepository.save(any(Settlement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Settlement result = settlementService.createSettlement(request);

        assertNotNull(result);
        assertEquals(1001L, result.getTradeId());
        assertEquals(501L, result.getCustomerId());
        assertEquals("TCS", result.getSymbol());
        assertEquals("PENDING", result.getStatus());

        verify(settlementRepository).save(any(Settlement.class));
    }

    @Test
    void createSettlementShouldRejectDuplicateTrade() {

        when(settlementRepository.existsByTradeId(1001L))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> settlementService.createSettlement(request)
        );

        verify(settlementRepository, never()).save(any());
    }

    @Test
    void getAllSettlementsSuccessfully() {

        when(settlementRepository.findAll())
                .thenReturn(List.of(new Settlement()));

        List<Settlement> result = settlementService.getAllSettlements();

        assertEquals(1, result.size());
    }

    @Test
    void getSettlementsByCustomerSuccessfully() {

        when(settlementRepository.findByCustomerId(501L))
                .thenReturn(List.of(new Settlement()));

        List<Settlement> result =
                settlementService.getSettlementsByCustomer(501L);

        assertEquals(1, result.size());
    }

    @Test
    void getSettlementByIdSuccessfully() {

        Settlement settlement = new Settlement();

        when(settlementRepository.findById(1L))
                .thenReturn(Optional.of(settlement));

        Settlement result = settlementService.getSettlementById(1L);

        assertNotNull(result);
        assertEquals(settlement, result);
    }

    @Test
    void getSettlementByIdShouldThrowWhenNotFound() {

        when(settlementRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                SettlementNotFoundException.class,
                () -> settlementService.getSettlementById(999L)
        );
    }

    @Test
    void getSettlementByTradeIdSuccessfully() {

        Settlement settlement = new Settlement();

        when(settlementRepository.findByTradeId(1001L))
                .thenReturn(Optional.of(settlement));

        Settlement result =
                settlementService.getSettlementByTradeId(1001L);

        assertNotNull(result);
    }

    @Test
    void updateSettlementStatusSuccessfully() {

        Settlement settlement = new Settlement();

        when(settlementRepository.findById(1L))
                .thenReturn(Optional.of(settlement));

        when(settlementRepository.save(any(Settlement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Settlement result = settlementService.updateSettlementStatus(
                1L, "SETTLED", null
        );

        assertEquals("SETTLED", result.getStatus());
    }

    @Test
    void failedSettlementShouldRequireFailureReason() {

        Settlement settlement = new Settlement();

        when(settlementRepository.findById(1L))
                .thenReturn(Optional.of(settlement));

        assertThrows(
                IllegalArgumentException.class,
                () -> settlementService.updateSettlementStatus(
                        1L, "FAILED", null
                )
        );

        verify(settlementRepository, never()).save(any());
    }

    @Test
    void deleteSettlementSuccessfully() {

        Settlement settlement = new Settlement();

        when(settlementRepository.findById(1L))
                .thenReturn(Optional.of(settlement));

        settlementService.deleteSettlement(1L);

        verify(settlementRepository).delete(settlement);
    }
}
