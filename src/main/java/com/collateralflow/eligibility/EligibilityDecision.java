package com.collateralflow.eligibility;

import java.util.List;

public record EligibilityDecision(List<ExclusionReason> exclusionReasons) {

    public EligibilityDecision {
        exclusionReasons = List.copyOf(exclusionReasons);
    }

    public boolean isEligible() {
        return exclusionReasons.isEmpty();
    }
}
