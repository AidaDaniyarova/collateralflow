package com.collateralflow.allocation;

import java.math.BigDecimal;
import java.util.UUID;

public record AllocationLine(
        UUID holdingId, String assetName,
        BigDecimal marketValue, BigDecimal collateralValue) {
}
