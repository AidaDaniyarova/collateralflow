package com.collateralflow.margin;

import java.math.BigDecimal;

public record MarginPosition(
        BigDecimal required,
        BigDecimal eligibleCollateral,
        BigDecimal shortfall,
        BigDecimal surplus,
        BigDecimal coveragePercent) {}