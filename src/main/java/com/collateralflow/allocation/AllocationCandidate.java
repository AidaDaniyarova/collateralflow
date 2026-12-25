package com.collateralflow.allocation;

import java.math.BigDecimal;
import java.util.UUID;
import com.collateralflow.eligibility.AssetClass;

public record AllocationCandidate(
        UUID holdingId, String assetName, AssetClass assetClass,
        BigDecimal marketValue, BigDecimal haircut) {
}
