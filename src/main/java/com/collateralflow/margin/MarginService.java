package com.collateralflow.margin;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.collateralflow.portfolio.HoldingService;

@Service
class MarginService {

    private final HoldingService holdings;
    private final MarginRequirementRepository requirements;
    private final MarginCalculator calculator = new MarginCalculator();

    public MarginService(HoldingService holdings, MarginRequirementRepository requirements) {
        this.holdings = holdings;
        this.requirements = requirements;
    }

    public MarginPosition positionAt(UUID portfolioId, Instant asOf) {
        var eligible = holdings.totalCollateralValue(portfolioId, asOf);
        var required = requirements.totalOpenAt(portfolioId, asOf);
        return calculator.calculate(required, eligible);
    }
}
