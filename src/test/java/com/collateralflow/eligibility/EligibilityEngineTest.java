package com.collateralflow.eligibility;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EligibilityEngineTest {

    private static final LocalDate AS_OF = LocalDate.of(2027, 1, 4);

    private static final EligibilityPolicy POLICY = new EligibilityPolicy(
            Set.of(AssetClass.CASH, AssetClass.GOVERNMENT_BOND),
            Set.of("UK Government", "US Government", "Cash"),
            Set.of("GBP"),
            30);

    private final EligibilityEngine engine = new EligibilityEngine();

    @Test
    void acceptsAGovernmentBondThatMeetsEveryRule() {
        AssetDetails gilt = new AssetDetails(
                AssetClass.GOVERNMENT_BOND, "UK Government", "GBP", LocalDate.of(2030, 1, 31));

        EligibilityDecision decision = engine.evaluate(gilt, POLICY, AS_OF);

        assertThat(decision.isEligible()).isTrue();
        assertThat(decision.exclusionReasons()).isEmpty();
    }

    @Test
    void rejectsAnAssetWithAnUnacceptableAssetClass() {
        AssetDetails corporateBond = new AssetDetails(
                AssetClass.CORPORATE_BOND, "UK Government", "GBP", LocalDate.of(2030, 1, 31));

        EligibilityDecision decision = engine.evaluate(corporateBond, POLICY, AS_OF);

        assertThat(decision.isEligible()).isFalse();
        assertThat(decision.exclusionReasons()).containsExactly(ExclusionReason.ASSET_CLASS_NOT_ALLOWED);
    }

    @Test
    void rejectsAnAssetWithAnUnacceptableIssuer() {
        AssetDetails gilt = new AssetDetails(
                AssetClass.GOVERNMENT_BOND, "French Government", "GBP", LocalDate.of(2030, 1, 31));

        EligibilityDecision decision = engine.evaluate(gilt, POLICY, AS_OF);

        assertThat(decision.isEligible()).isFalse();
        assertThat(decision.exclusionReasons()).containsExactly(ExclusionReason.ISSUER_NOT_ALLOWED);
    }

    @Test
    void rejectsAnAssetWithAnUnacceptableCurrency() {
        AssetDetails gilt = new AssetDetails(
                AssetClass.GOVERNMENT_BOND, "UK Government", "USD", LocalDate.of(2030, 1, 31));

        EligibilityDecision decision = engine.evaluate(gilt, POLICY, AS_OF);

        assertThat(decision.isEligible()).isFalse();
        assertThat(decision.exclusionReasons()).containsExactly(ExclusionReason.CURRENCY_NOT_ALLOWED);
    }

    @Test
    void rejectsAnAssetWithAnUnknownMaturityDate() {
        AssetDetails gilt = new AssetDetails(
                AssetClass.GOVERNMENT_BOND, "UK Government", "GBP", null);

        EligibilityDecision decision = engine.evaluate(gilt, POLICY, AS_OF);

        assertThat(decision.isEligible()).isFalse();
        assertThat(decision.exclusionReasons()).containsExactly(ExclusionReason.MATURITY_UNKNOWN);
    }

    @Test
    void rejectsAnAssetWithTooShortAMaturity() {
        AssetDetails gilt = new AssetDetails(
                AssetClass.GOVERNMENT_BOND, "UK Government", "GBP", LocalDate.of(2027, 1, 31));

        EligibilityDecision decision = engine.evaluate(gilt, POLICY, AS_OF);

        assertThat(decision.isEligible()).isFalse();
        assertThat(decision.exclusionReasons()).containsExactly(ExclusionReason.MATURITY_TOO_SHORT);
    }

    @Test
    void rejectsAnAssetThatFailsMultipleRules() {
        AssetDetails gilt = new AssetDetails(
                AssetClass.CORPORATE_BOND, "French Government", "USD", LocalDate.of(2027, 1, 31));

        EligibilityDecision decision = engine.evaluate(gilt, POLICY, AS_OF);

        assertThat(decision.isEligible()).isFalse();
        assertThat(decision.exclusionReasons()).containsExactly(
                ExclusionReason.ASSET_CLASS_NOT_ALLOWED,
                ExclusionReason.ISSUER_NOT_ALLOWED,
                ExclusionReason.CURRENCY_NOT_ALLOWED,
                ExclusionReason.MATURITY_TOO_SHORT);
    }

    @Test
    void acceptsCashWithoutAMaturityDate() {
        AssetDetails cash = new AssetDetails(AssetClass.CASH, "Cash", "GBP", null);

        EligibilityDecision decision = engine.evaluate(cash, POLICY, AS_OF);

        assertThat(decision.isEligible()).isTrue();
    }

    @Test
    void acceptsABondMaturingExactlyAtTheMinimum() {
        AssetDetails gilt = new AssetDetails(
                AssetClass.GOVERNMENT_BOND, "UK Government", "GBP", LocalDate.of(2027, 2, 3));

        EligibilityDecision decision = engine.evaluate(gilt, POLICY, AS_OF);

        assertThat(decision.isEligible()).isTrue();
    }

    @Test
    void rejectsAnAssetWithEdgeTooShortMaturity() {
        AssetDetails gilt = new AssetDetails(
                AssetClass.GOVERNMENT_BOND, "UK Government", "GBP", LocalDate.of(2027, 2, 2));

        EligibilityDecision decision = engine.evaluate(gilt, POLICY, AS_OF);

        assertThat(decision.isEligible()).isFalse();
        assertThat(decision.exclusionReasons()).containsExactly(ExclusionReason.MATURITY_TOO_SHORT);
    }
}
