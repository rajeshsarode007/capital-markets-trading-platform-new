package com.rajesh.capitalmarkets.settlement;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Settlement createSettlement(
            @Valid @RequestBody CreateSettlementRequest request
    ) {
        return settlementService.createSettlement(request);
    }

    @GetMapping
    public List<Settlement> getAllSettlements() {
        return settlementService.getAllSettlements();
    }

    @GetMapping("/customer/{customerId}")
    public List<Settlement> getSettlementsByCustomer(
            @PathVariable Long customerId
    ) {
        return settlementService.getSettlementsByCustomer(customerId);
    }

    @GetMapping("/{id}")
    public Settlement getSettlementById(@PathVariable Long id) {
        return settlementService.getSettlementById(id);
    }

    @GetMapping("/trade/{tradeId}")
    public Settlement getSettlementByTradeId(@PathVariable Long tradeId) {
        return settlementService.getSettlementByTradeId(tradeId);
    }

    @PatchMapping("/{id}/status")
    public Settlement updateSettlementStatus(
            @PathVariable Long id,

            @RequestParam
            @NotBlank
            @Pattern(regexp = "PROCESSING|SETTLED|FAILED")
            String status,

            @RequestParam(required = false) String failureReason
    ) {
        return settlementService.updateSettlementStatus(
                id, status, failureReason
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSettlement(@PathVariable Long id) {
        settlementService.deleteSettlement(id);
    }
}
