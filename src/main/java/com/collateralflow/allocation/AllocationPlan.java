package com.collateralflow.allocation;

import java.math.BigDecimal;
import java.util.List;

public record AllocationPlan(
        BigDecimal required, BigDecimal cashReserve,
        List<AllocationLine> lines, BigDecimal covered, BigDecimal shortfall) {

    public boolean feasible() {
        return shortfall.signum() == 0;
    }
}
