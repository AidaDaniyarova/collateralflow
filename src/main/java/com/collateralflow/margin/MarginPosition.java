package com.collateralflow.margin;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonFormat;

public record MarginPosition(
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal required,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal eligibleCollateral,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal shortfall,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal surplus,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal coveragePercent
) {}