package com.collateralflow.portfolio;

import java.util.List;
import org.springframework.stereotype.Service;
import java.util.UUID;
import com.collateralflow.eligibility.HaircutCalculator;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;

@Service
class HoldingService {

    private final PortfolioRepository portfolios;
    private final HoldingRepository holdings;
    private final HaircutCalculator calculator;

    HoldingService(PortfolioRepository portfolios, HoldingRepository holdings, HaircutCalculator calculator) {
        this.portfolios = portfolios;
        this.holdings = holdings;
        this.calculator = calculator;
    }

    List<HoldingResponse> findByPortfolioId(UUID portfolioId) {
        if (!portfolios.existsById(portfolioId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Portfolio not found");
        }
        return holdings.findByPortfolioId(portfolioId).stream().map(this::toResponse).toList();
    }

    private HoldingResponse toResponse(HoldingRow row) {
        BigDecimal collateralValue = calculator.adjustedValue(row.marketValue(), row.haircut());
        return new HoldingResponse(
            row.holdingId(),
            row.assetName(),
            row.currency(),
            row.marketValue(),
            row.valuedAt(),
            row.haircut(),
            row.haircutVersion(),
            collateralValue
        );
    }
}