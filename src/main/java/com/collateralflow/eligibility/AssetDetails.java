package com.collateralflow.eligibility;

import java.time.LocalDate;

public record AssetDetails(AssetClass assetClass, String issuer, String currency, LocalDate maturityDate) {
    
}
