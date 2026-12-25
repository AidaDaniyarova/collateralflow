package com.collateralflow.eligibility;

import java.sql.Array;
import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EligibilityPolicyRepository {
    
    private final JdbcClient jdbc;

    EligibilityPolicyRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<VersionedPolicy> findInEffect(Instant asOf) {
        return jdbc.sql("""
                SELECT version, allowed_asset_classes, allowed_issuers, allowed_currencies, min_days_to_maturity
                FROM eligibility_policy
                WHERE effective_from <= :asOf
                ORDER BY effective_from DESC, version DESC
                LIMIT 1;
                """)
            .param("asOf", asOf.atOffset(ZoneOffset.UTC))
            .query((rs, rowNum) -> new VersionedPolicy(
                rs.getInt("version"),
                new EligibilityPolicy(
                    toAssetClasses(rs.getArray("allowed_asset_classes")),
                    toSet(rs.getArray("allowed_issuers")),
                    toSet(rs.getArray("allowed_currencies")),
                    rs.getInt("min_days_to_maturity")
                )))
                .optional();
    }

    private static Set<String> toSet(Array array) throws SQLException {
        return Set.of((String[]) array.getArray());
    }

    private static Set<AssetClass> toAssetClasses(Array array) throws SQLException {
        return Set.of((String[]) array.getArray()).stream()
            .map(AssetClass::valueOf)
            .collect(Collectors.toSet());
    }
}