package com.collateralflow.eligibility;

import java.util.Set;

public record EligibilityPolicy( Set<AssetClass> allowedAssetClasses,
        Set<String> allowedIssuers,
        Set<String> allowedCurrencies,
        int minDaysToMaturity) {
    
}
