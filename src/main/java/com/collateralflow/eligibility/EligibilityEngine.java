package com.collateralflow.eligibility;

import java.time.LocalDate;
import java.util.ArrayList;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

@Component
public class EligibilityEngine {
    public EligibilityDecision evaluate(AssetDetails asset, EligibilityPolicy policy, LocalDate asOf) {
        var exclusionReasons = new ArrayList<ExclusionReason>();

        if (!policy.allowedAssetClasses().contains(asset.assetClass())) {
            exclusionReasons.add(ExclusionReason.ASSET_CLASS_NOT_ALLOWED);
        }

        if (!policy.allowedIssuers().contains(asset.issuer())) {
            exclusionReasons.add(ExclusionReason.ISSUER_NOT_ALLOWED);
        }

        if (!policy.allowedCurrencies().contains(asset.currency())) {
            exclusionReasons.add(ExclusionReason.CURRENCY_NOT_ALLOWED);
        }

        if (asset.assetClass() != AssetClass.CASH) {
            if (asset.maturityDate() == null) {
                exclusionReasons.add(ExclusionReason.MATURITY_UNKNOWN);
            } else {
                long daysToMaturity = ChronoUnit.DAYS.between(asOf, asset.maturityDate());
                if (daysToMaturity < policy.minDaysToMaturity()) {
                    exclusionReasons.add(ExclusionReason.MATURITY_TOO_SHORT);
                }
            }
        }

        return new EligibilityDecision(exclusionReasons);
    }
}
