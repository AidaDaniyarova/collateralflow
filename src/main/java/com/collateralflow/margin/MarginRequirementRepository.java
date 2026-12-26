package com.collateralflow.margin;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class MarginRequirementRepository {

    private final JdbcClient jdbc;

    MarginRequirementRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public BigDecimal totalOpenAt(UUID portfolioId, Instant asOf) {
        return jdbc.sql("""
                SELECT coalesce(sum(amount), 0.00)
                FROM margin_requirement
                WHERE portfolio_id = :portfolioId
                  AND received_at <= :asOf
                  AND due_at > :asOf
                """)
            .param("portfolioId", portfolioId)
            .param("asOf", asOf.atOffset(ZoneOffset.UTC))
            .query(BigDecimal.class)
            .single();
    }
}
