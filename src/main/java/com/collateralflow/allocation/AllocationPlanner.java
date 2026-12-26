package com.collateralflow.allocation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.collateralflow.eligibility.AssetClass;
import com.collateralflow.eligibility.HaircutCalculator;

public class AllocationPlanner {
    private final HaircutCalculator calculator = new HaircutCalculator();

    public AllocationPlan plan(BigDecimal required, BigDecimal cashReserve, List<AllocationCandidate> candidates) {
        if (required == null || required.signum() < 0) {
            throw new IllegalArgumentException("Required amount cannot be null or negative");
        }
        if (cashReserve == null || cashReserve.signum() < 0) {
            throw new IllegalArgumentException("Cash Reserve amount cannot be null or negative");
        }

        List<AllocationCandidate> sorted = candidates.stream()
                .sorted(Comparator
                        .comparing((AllocationCandidate c) -> c.assetClass() == AssetClass.CASH)
                        .thenComparing(AllocationCandidate::haircut)
                        .thenComparing(AllocationCandidate::assetName))
                .toList();
        BigDecimal remaining = required;
        BigDecimal reserveLeft = cashReserve;
        BigDecimal covered = new BigDecimal("0.00");
        List<AllocationLine> lines = new ArrayList<>();

        for (AllocationCandidate candidate : sorted) {
            if (remaining.signum() == 0) {
                break;
            }

            BigDecimal available = candidate.marketValue();
            if (candidate.assetClass() == AssetClass.CASH) {
                BigDecimal keep = available.min(reserveLeft);
                available = available.subtract(keep);
                reserveLeft = reserveLeft.subtract(keep);                
            }
            if (available.signum() == 0) {
                continue;
            }

            BigDecimal adjustedValue = calculator.adjustedValue(available, candidate.haircut());

            BigDecimal toSend = available;
            if (adjustedValue.compareTo(remaining) > 0) {
                toSend = remaining.divide(BigDecimal.ONE.subtract(candidate.haircut()), 2, RoundingMode.UP);
                adjustedValue = calculator.adjustedValue(toSend, candidate.haircut());
            }

            lines.add(new AllocationLine(candidate.holdingId(), candidate.assetName(), toSend, adjustedValue));
            covered = covered.add(adjustedValue);
            remaining = remaining.subtract(adjustedValue);
            if (remaining.signum() < 0) {
                remaining = new BigDecimal("0.00");
            }
        }

        return new AllocationPlan(required, cashReserve, lines, covered, remaining);
    }
}
