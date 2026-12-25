package com.collateralflow.portfolio;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.LocalDate;
import com.collateralflow.eligibility.AssetClass;

record HoldingRow(
        UUID holdingId,
        String assetName,
        AssetClass assetClass,
        String issuer,
        LocalDate maturityDate,
        String currency,
        BigDecimal marketValue,
        Instant valuedAt,
        BigDecimal haircut,
        int haircutVersion) {
}
@Repository
class HoldingRepository {

    private final JdbcClient jdbc;

    HoldingRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<HoldingRow> findByPortfolioId(UUID portfolioId, Instant asOf) {
        return jdbc.sql("""
                SELECT h.id, a.name, a.asset_class, a.issuer, a.maturity_date, v.currency, v.market_value, v.valued_at, r.haircut, s.version
                FROM asset_holding h
                JOIN asset a ON a.id = h.asset_id
                JOIN LATERAL (
                    SELECT *
                    FROM holding_valuation
                    WHERE holding_id = h.id AND valued_at <= :asOf
                    ORDER BY valued_at DESC
                    LIMIT 1
                ) v ON true
                JOIN haircut_schedule s ON s.id = (
                    SELECT id
                    FROM haircut_schedule
                    WHERE effective_from <= :asOf
                    ORDER BY effective_from DESC, version DESC
                    LIMIT 1
                )
                JOIN haircut_rate r ON r.schedule_id = s.id AND r.asset_id = a.id
                WHERE h.portfolio_id = :portfolioId
                ORDER BY a.name;
                """)
            .param("portfolioId", portfolioId)
            .param("asOf", asOf.atOffset(ZoneOffset.UTC))
            .query((rs, rowNum) -> new HoldingRow(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                AssetClass.valueOf(rs.getString("asset_class")),
                rs.getString("issuer"),
                rs.getObject("maturity_date", LocalDate.class),
                rs.getString("currency"),
                rs.getBigDecimal("market_value"),
                rs.getObject("valued_at", OffsetDateTime.class).toInstant(),
                rs.getBigDecimal("haircut"),
                rs.getInt("version")))
            .list();
    }
}
