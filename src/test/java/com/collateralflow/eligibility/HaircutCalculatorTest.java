package com.collateralflow.eligibility;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HaircutCalculatorTest {

    private final HaircutCalculator calculator = new HaircutCalculator();

    @Test
    void appliesHaircutToMarketValue() {
        BigDecimal result = calculator.adjustedValue(new BigDecimal("5000000"), new BigDecimal("0.02"));

        assertThat(result).isEqualTo(new BigDecimal("4900000.00"));
    }

    @Test
    void appliesHaircutToMarketValueWithZeroHaircut() {
        BigDecimal result = calculator.adjustedValue(new BigDecimal("5000000"), new BigDecimal("0.00"));

        assertThat(result).isEqualTo(new BigDecimal("5000000.00"));
    }

    @Test
    void appliesHaircutToMarketValueWithMaxHaircut() {
        BigDecimal result = calculator.adjustedValue(new BigDecimal("5000000"), new BigDecimal("1.00"));

        assertThat(result).isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    void appliesHaircutToMarketValueWithHalfHaircut() {
        BigDecimal result = calculator.adjustedValue(new BigDecimal("5000000"), new BigDecimal("0.50"));

        assertThat(result).isEqualTo(new BigDecimal("2500000.00"));
    }

    @Test
    void appliesHaircutToMarketValueWithMinusHaircut() {
        assertThatThrownBy(() -> calculator.adjustedValue(new BigDecimal("5000000"), new BigDecimal("-0.02")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Haircut");
    }

    @Test
    void appliesHaircutToMarketValueCheckScale() {
        BigDecimal result = calculator.adjustedValue(new BigDecimal("1.01"), new BigDecimal("0.03"));

        assertThat(result).isEqualTo(new BigDecimal("0.97"));
    }

    @Test
    void appliesHaircutToMarketValueWithHaircutGreaterThanOne() {
        assertThatThrownBy(() -> calculator.adjustedValue(new BigDecimal("5000000"), new BigDecimal("1.01")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Haircut");
    }

    @Test
    void appliesHaircutToMarketValueWithMarketValueMinusOne() {
        assertThatThrownBy(() -> calculator.adjustedValue(new BigDecimal("-1"), new BigDecimal("0.02")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Market value");
    }
}