package com.collateralflow.allocation;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/portfolios/{portfolioId}/allocation-plan")
class AllocationController {
    private final AllocationService allocation;

    AllocationController(AllocationService allocation) {
        this.allocation = allocation;
    }

    @GetMapping
    AllocationPlan plan(@PathVariable UUID portfolioId, @RequestParam(required = false) Instant asOf, @RequestParam BigDecimal cashReserve) {
        if(cashReserve.signum() < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cash reserve cannot be negative");
        if (asOf == null) {
            asOf = Instant.now();
        }
        return allocation.planAt(portfolioId, cashReserve, asOf);
    }
    
}


