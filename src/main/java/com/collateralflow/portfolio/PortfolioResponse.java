package com.collateralflow.portfolio;

import java.util.UUID;

public record PortfolioResponse(UUID id, String name, String reportingCurrency) {

    static PortfolioResponse from(Portfolio portfolio) {
        return new PortfolioResponse(portfolio.getId(), portfolio.getName(), portfolio.getReportingCurrency());
    }
}
