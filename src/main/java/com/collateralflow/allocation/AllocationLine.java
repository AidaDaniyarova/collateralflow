package com.collateralflow.allocation;

import java.math.BigDecimal;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;

public record AllocationLine(
        UUID holdingId, 
        String assetName,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal marketValue, 
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal collateralValue) {
}
