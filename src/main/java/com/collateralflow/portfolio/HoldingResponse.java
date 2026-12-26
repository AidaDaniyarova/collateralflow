package com.collateralflow.portfolio;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;

import com.collateralflow.eligibility.AssetClass;
import com.collateralflow.eligibility.ExclusionReason;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.List;

public record HoldingResponse(
        UUID holdingId,
        String assetName,
        AssetClass assetClass,
        String currency,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal marketValue,
        Instant valuedAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal haircut,
        int haircutVersion,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal collateralValue,
        boolean eligible,
        List<ExclusionReason> exclusionReasons,
        int policyVersion) {
}


