package com.collateralflow.portfolio;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/portfolios/{portfolioId}/holdings")
class HoldingController {

    private final HoldingService holdings;

    HoldingController(HoldingService holdings) {
        this.holdings = holdings;
    }

    @GetMapping
    List<HoldingResponse> list(@PathVariable UUID portfolioId, @RequestParam(required = false) Instant asOf) {
        if(asOf == null) {
            asOf = Instant.now();
        }
        return holdings.findByPortfolioId(portfolioId, asOf);
    }
}
