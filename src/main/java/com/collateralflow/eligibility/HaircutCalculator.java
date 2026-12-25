package com.collateralflow.eligibility;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class HaircutCalculator {
    public BigDecimal adjustedValue(BigDecimal marketValue, BigDecimal haircut) {
        if (marketValue == null || marketValue.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Market value cannot be null or negative");
        }
        if (haircut == null || haircut.compareTo(BigDecimal.ZERO) < 0 || haircut.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Haircut cannot be null or out of valid range (0 to 1)");
        }
        return marketValue.multiply(BigDecimal.ONE.subtract(haircut)).setScale(2, RoundingMode.DOWN);
    }
}


