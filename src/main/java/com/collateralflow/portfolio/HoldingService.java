package com.collateralflow.portfolio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.collateralflow.eligibility.AssetDetails;
import com.collateralflow.eligibility.EligibilityDecision;
import com.collateralflow.eligibility.EligibilityEngine;
import com.collateralflow.eligibility.EligibilityPolicyRepository;
import com.collateralflow.eligibility.HaircutCalculator;
import com.collateralflow.eligibility.VersionedPolicy;

@Service
public class HoldingService {

    private final PortfolioRepository portfolios;
    private final HoldingRepository holdings;
    private final HaircutCalculator calculator;
    private final EligibilityPolicyRepository eligibilityPolicies;
    private final EligibilityEngine eligibilityEngine;

    public HoldingService(PortfolioRepository portfolios, HoldingRepository holdings, HaircutCalculator calculator, EligibilityPolicyRepository eligibilityPolicies, EligibilityEngine eligibilityEngine) {
        this.portfolios = portfolios;
        this.holdings = holdings;
        this.calculator = calculator;
        this.eligibilityPolicies = eligibilityPolicies;
        this.eligibilityEngine = eligibilityEngine;
    }

    public BigDecimal totalCollateralValue(UUID portfolioId, Instant asOf) {
        return findByPortfolioId(portfolioId, asOf).stream()
                .map(HoldingResponse::collateralValue)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public List<HoldingResponse> findByPortfolioId(UUID portfolioId, Instant asOf) {
        if (!portfolios.existsById(portfolioId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Portfolio not found");
        }
        VersionedPolicy current = eligibilityPolicies.findInEffect(asOf)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No eligibility policy in effect"));

        return holdings.findByPortfolioId(portfolioId, asOf).stream()
                .map(row -> toResponse(row, current, asOf))
                .toList();
    }

    private HoldingResponse toResponse(HoldingRow row, VersionedPolicy current, Instant asOf) {
        // prepare
        AssetDetails asset = new AssetDetails(row.assetClass(), row.issuer(), row.currency(), row.maturityDate());

        // decide, only once
        EligibilityDecision decision =
                eligibilityEngine.evaluate(asset, current.policy(), LocalDate.ofInstant(asOf, ZoneOffset.UTC));

        // calculate
        BigDecimal collateralValue = decision.isEligible()
                ? calculator.adjustedValue(row.marketValue(), row.haircut())
                : new BigDecimal("0.00");

        return new HoldingResponse(
            row.holdingId(),
            row.assetName(),
            row.assetClass(),
            row.currency(),
            row.marketValue(),
            row.valuedAt(),
            row.haircut(),
            row.haircutVersion(),
            collateralValue,
            decision.isEligible(),
            decision.exclusionReasons(),
            current.version()
        );
    }
}