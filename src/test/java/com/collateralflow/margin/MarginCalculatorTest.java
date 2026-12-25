package com.collateralflow.margin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MarginCalculatorTest {

    private final MarginCalculator calculator = new MarginCalculator();

    @Test
    void showsSurplusWhenCollateralExceedsRequirement() {
        MarginPosition result = calculator.calculate(new BigDecimal("8500000.00"), new BigDecimal("9810000.00"));

        assertThat(result.shortfall()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.surplus()).isEqualTo(new BigDecimal("1310000.00"));
        assertThat(result.coveragePercent()).isEqualTo(new BigDecimal("115.41"));
    }

    @Test
    void showsShortfallWhenCollateralIsTooLow() {
        MarginPosition result = calculator.calculate(new BigDecimal("8500000.00"), new BigDecimal("6900000.00"));

        assertThat(result.shortfall()).isEqualTo(new BigDecimal("1600000.00"));
        assertThat(result.surplus()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.coveragePercent()).isEqualTo(new BigDecimal("81.17"));
    }

    @Test
    void showsFullCoverageWhenAmountsAreEqual() {
        MarginPosition result = calculator.calculate(new BigDecimal("8500000.00"), new BigDecimal("8500000.00"));

        assertThat(result.shortfall()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.surplus()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.coveragePercent()).isEqualTo(new BigDecimal("100.00"));
    }

    @Test
    void neverRoundsCoverageUpToFull() {
        MarginPosition result = calculator.calculate(new BigDecimal("8500000.00"), new BigDecimal("8499999.99"));

        assertThat(result.shortfall()).isEqualTo(new BigDecimal("0.01"));
        assertThat(result.surplus()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.coveragePercent()).isEqualTo(new BigDecimal("99.99"));
    }

    @Test
    void hasNoCoverageWhenNothingIsRequired() {
        MarginPosition result = calculator.calculate(new BigDecimal("0.00"), new BigDecimal("9810000.00"));

        assertThat(result.shortfall()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.surplus()).isEqualTo(new BigDecimal("9810000.00"));
        assertThat(result.coveragePercent()).isNull();
    }

    @Test
    void rejectsNegativeRequirement() {
        assertThatThrownBy(() -> calculator.calculate(new BigDecimal("-1.00"), new BigDecimal("1.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Required");
    }

    @Test
    void rejectsNegativeCollateral() {
        assertThatThrownBy(() -> calculator.calculate(new BigDecimal("1.00"), new BigDecimal("-1.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Eligible collateral");
    }

    @Test
    void rejectsMissingRequirement() {
        assertThatThrownBy(() -> calculator.calculate(null, new BigDecimal("1.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Required");
    }

}