package com.collateralflow.allocation;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.collateralflow.eligibility.AssetClass;

class AllocationPlannerTest {

    private static final AllocationCandidate GILTS = new AllocationCandidate(
            UUID.randomUUID(), "UK Gilts", AssetClass.GOVERNMENT_BOND,
            new BigDecimal("5000000.00"), new BigDecimal("0.02"));

    private static final AllocationCandidate TREASURIES = new AllocationCandidate(
            UUID.randomUUID(), "US Treasuries", AssetClass.GOVERNMENT_BOND,
            new BigDecimal("3000000.00"), new BigDecimal("0.03"));

    private static final AllocationCandidate CASH = new AllocationCandidate(
            UUID.randomUUID(), "GBP Cash", AssetClass.CASH,
            new BigDecimal("2000000.00"), new BigDecimal("0"));

    private static final List<AllocationCandidate> CANDIDATES = List.of(CASH, TREASURIES, GILTS);

    private final AllocationPlanner planner = new AllocationPlanner();

    @Test
    void stopsWhenRequirementIsCovered() {
        AllocationPlan plan = planner.plan(
                new BigDecimal("4900000.00"), new BigDecimal("0.00"), CANDIDATES);

        assertThat(plan.lines()).extracting(AllocationLine::assetName)
                .containsExactly("UK Gilts");
        assertThat(plan.covered()).isEqualTo(new BigDecimal("4900000.00"));
        assertThat(plan.feasible()).isTrue();
    }

    @Test
    void sendsNothingWhenNothingIsRequired() {
        AllocationPlan plan = planner.plan(
                new BigDecimal("0.00"), new BigDecimal("0.00"), CANDIDATES);

        assertThat(plan.lines()).isEmpty();
        assertThat(plan.shortfall()).isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    void reportsShortfallWhenAssetsAreNotEnough() {
        AllocationPlan plan = planner.plan(
                new BigDecimal("9900000.00"), new BigDecimal("0.00"), CANDIDATES);

        assertThat(plan.lines()).extracting(AllocationLine::assetName)
                .containsExactly("UK Gilts", "US Treasuries", "GBP Cash");
        assertThat(plan.shortfall()).isEqualTo(new BigDecimal("90000.00"));
        assertThat(plan.feasible()).isFalse();
    }

    @Test
    void sendsOnlyTheNeededPartOfAnAsset() {
        AllocationPlan plan = planner.plan(
                new BigDecimal("6000000.00"), new BigDecimal("0.00"), CANDIDATES);

        assertThat(plan.lines()).extracting(AllocationLine::assetName)
                .containsExactly("UK Gilts", "US Treasuries");
        assertThat(plan.lines().get(1).marketValue()).isEqualTo(new BigDecimal("1134020.62"));
        assertThat(plan.lines().get(1).collateralValue()).isEqualTo(new BigDecimal("1100000.00"));
        assertThat(plan.covered()).isEqualTo(new BigDecimal("6000000.00"));
    }

    @Test
    void keepsTheCashReserve() {
        AllocationPlan plan = planner.plan(
                new BigDecimal("8500000.00"), new BigDecimal("500000.00"), CANDIDATES);

        assertThat(plan.lines()).extracting(AllocationLine::assetName)
                .containsExactly("UK Gilts", "US Treasuries", "GBP Cash");
        assertThat(plan.covered()).isEqualTo(new BigDecimal("8500000.00"));
        assertThat(plan.lines().get(2).marketValue()).isEqualTo(new BigDecimal("690000.00"));
        assertThat(plan.shortfall()).isEqualTo(new BigDecimal("0.00"));
        assertThat(plan.feasible()).isTrue();
    }

    @Test
    void reportsShortfallInsteadOfUsingTheReserve() {
        AllocationPlan plan = planner.plan(
                new BigDecimal("9500000.00"), new BigDecimal("500000.00"), CANDIDATES);

        assertThat(plan.lines()).extracting(AllocationLine::assetName)
                .containsExactly("UK Gilts", "US Treasuries", "GBP Cash");
        assertThat(plan.covered()).isEqualTo(new BigDecimal("9310000.00"));
        assertThat(plan.lines().get(2).marketValue()).isEqualTo(new BigDecimal("1500000.00"));
        assertThat(plan.shortfall()).isEqualTo(new BigDecimal("190000.00"));
    }

    @Test
    void sendsNoCashWhenReserveIsLargerThanCash() {
        AllocationPlan plan = planner.plan(
                new BigDecimal("8500000.00"), new BigDecimal("3000000.00"), CANDIDATES);

        assertThat(plan.lines()).extracting(AllocationLine::assetName)
                .containsExactly("UK Gilts", "US Treasuries");
        assertThat(plan.covered()).isEqualTo(new BigDecimal("7810000.00"));
        assertThat(plan.shortfall()).isEqualTo(new BigDecimal("690000.00"));
    }

    @Test
    void rejectsNegativeRequirement() {
        assertThatThrownBy(() -> planner.plan(
                new BigDecimal("-1.00"), new BigDecimal("0.00"), CANDIDATES))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Required");
    }

    @Test
    void rejectsNegativeCashReserve() {
        assertThatThrownBy(() -> planner.plan(
                new BigDecimal("0.00"), new BigDecimal("-1.00"), CANDIDATES))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cash Reserve");
    }

    @Test
    void keepsOneReserveAcrossCashAccounts() {
        AllocationCandidate cashA = new AllocationCandidate(
                UUID.randomUUID(), "Cash A", AssetClass.CASH,
                new BigDecimal("2000000.00"), new BigDecimal("0"));
        AllocationCandidate cashB = new AllocationCandidate(
                UUID.randomUUID(), "Cash B", AssetClass.CASH,
                new BigDecimal("1000000.00"), new BigDecimal("0"));

        AllocationPlan plan = planner.plan(
                new BigDecimal("2500000.00"), new BigDecimal("500000.00"), List.of(cashB, cashA));

        assertThat(plan.lines()).extracting(AllocationLine::assetName)
                .containsExactly("Cash A", "Cash B");
        assertThat(plan.lines().get(0).marketValue()).isEqualTo(new BigDecimal("1500000.00"));
        assertThat(plan.lines().get(1).marketValue()).isEqualTo(new BigDecimal("1000000.00"));
        assertThat(plan.covered()).isEqualTo(new BigDecimal("2500000.00"));
        assertThat(plan.shortfall()).isEqualTo(new BigDecimal("0.00"));
    }
}
