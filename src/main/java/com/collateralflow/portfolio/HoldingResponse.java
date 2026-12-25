package com.collateralflow.portfolio;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import com.fasterxml.jackson.annotation.JsonFormat;

public record HoldingResponse(
        UUID holdingId,
        String assetName,
        String currency,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal marketValue,
        Instant valuedAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal haircut,
        int haircutVersion,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal collateralValue) {
}


