package com.collateralflow.allocation;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.collateralflow.margin.MarginRequirementRepository;
import com.collateralflow.portfolio.HoldingService;

@Service
class AllocationService {

    private final HoldingService holdings;
    private final MarginRequirementRepository requirements;
    private final AllocationPlanner planner = new AllocationPlanner();

    public AllocationService(HoldingService holdings, MarginRequirementRepository requirements) {
        this.holdings = holdings;
        this.requirements = requirements;
    }

    AllocationPlan planAt(UUID portfolioId, BigDecimal cashReserve, Instant asOf) {
        List<AllocationCandidate> candidates = holdings.findByPortfolioId(portfolioId, asOf).stream()
                .filter(a -> a.eligible())
                .map(holding -> new AllocationCandidate(
                    holding.holdingId(), 
                    holding.assetName(),
                    holding.assetClass(),
                    holding.marketValue(),
                    holding.haircut()
                ))
                .toList();
        return planner.plan(requirements.totalOpenAt(portfolioId, asOf), cashReserve, candidates);
    }
}