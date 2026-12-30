package com.rajesh.capitalmarkets.settlement;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SettlementService {

    private final SettlementRepository settlementRepository;

    public SettlementService(SettlementRepository settlementRepository) {
        this.settlementRepository = settlementRepository;
    }

    public Settlement createSettlement(CreateSettlementRequest request) {

        if (settlementRepository.existsByTradeId(request.tradeId())) {
            throw new IllegalArgumentException(
                    "Settlement already exists for trade ID: " + request.tradeId()
            );
        }

        Settlement settlement = new Settlement();

        settlement.setTradeId(request.tradeId());
        settlement.setCustomerId(request.customerId());
        settlement.setSymbol(request.symbol());
        settlement.setQuantity(request.quantity());
        settlement.setSettlementAmount(request.settlementAmount());
        settlement.setSettlementType(request.settlementType());
        settlement.setStatus("PENDING");

        return settlementRepository.save(settlement);
    }

    @Transactional(readOnly = true)
    public List<Settlement> getAllSettlements() {
        return settlementRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Settlement> getSettlementsByCustomer(Long customerId) {
        return settlementRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public Settlement getSettlementById(Long id) {
        return settlementRepository.findById(id)
                .orElseThrow(() -> new SettlementNotFoundException(
                        "Settlement not found with ID: " + id
                ));
    }

    @Transactional(readOnly = true)
    public Settlement getSettlementByTradeId(Long tradeId) {
        return settlementRepository.findByTradeId(tradeId)
                .orElseThrow(() -> new SettlementNotFoundException(
                        "Settlement not found for trade ID: " + tradeId
                ));
    }

    public Settlement updateSettlementStatus(
            Long id,
            String newStatus,
            String failureReason
    ) {
        Settlement settlement = getSettlementById(id);

        if (!List.of("PROCESSING", "SETTLED", "FAILED").contains(newStatus)) {
            throw new IllegalArgumentException(
                    "Status must be PROCESSING, SETTLED or FAILED"
            );
        }

        if ("FAILED".equals(newStatus)
                && (failureReason == null || failureReason.isBlank())) {
            throw new IllegalArgumentException(
                    "Failure reason is required when settlement fails"
            );
        }

        settlement.setStatus(newStatus);
        settlement.setFailureReason(
                "FAILED".equals(newStatus) ? failureReason : null
        );

        return settlementRepository.save(settlement);
    }

    public void deleteSettlement(Long id) {
        Settlement settlement = getSettlementById(id);
        settlementRepository.delete(settlement);
    }
}
