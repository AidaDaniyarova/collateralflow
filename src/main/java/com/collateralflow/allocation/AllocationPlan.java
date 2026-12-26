package com.collateralflow.allocation;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

public record AllocationPlan(
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal required, 
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal cashReserve,
        List<AllocationLine> lines, 
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal covered, 
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal shortfall) {

    @JsonProperty
    public boolean feasible() {
        return shortfall.signum() == 0;
    }
}
