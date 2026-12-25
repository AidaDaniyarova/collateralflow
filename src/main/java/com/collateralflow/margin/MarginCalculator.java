package com.collateralflow.margin;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MarginCalculator {
    public MarginPosition calculate(BigDecimal required, BigDecimal eligibleCollateral) {
        if (required == null || required.signum() < 0) {
            throw new IllegalArgumentException("Required amount cannot be null or negative");
        }
        if (eligibleCollateral == null || eligibleCollateral.signum() < 0) {
            throw new IllegalArgumentException("Eligible collateral cannot be null or negative");
        }

        BigDecimal shortfall = required.subtract(eligibleCollateral).max(new BigDecimal("0.00"));
        BigDecimal surplus = eligibleCollateral.subtract(required).max(new BigDecimal("0.00"));
        BigDecimal coveragePercent = required.compareTo(new BigDecimal("0.00")) > 0
                ? eligibleCollateral.multiply(BigDecimal.valueOf(100)).divide(required, 2, RoundingMode.DOWN)
                : null;

        return new MarginPosition(required, eligibleCollateral, shortfall, surplus, coveragePercent);
    }

}