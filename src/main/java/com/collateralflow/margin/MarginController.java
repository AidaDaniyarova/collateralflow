package com.collateralflow.margin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/portfolios/{portfolioId}/margin-position")
class MarginController {
    private final MarginService margin;

    MarginController(MarginService margin) {
        this.margin = margin;
    }

    @GetMapping
    MarginPosition position(@PathVariable UUID portfolioId, @RequestParam(required = false) Instant asOf) {
        if(asOf == null) {
            asOf = Instant.now();
        }
        return margin.positionAt(portfolioId, asOf);
    }
    
}

