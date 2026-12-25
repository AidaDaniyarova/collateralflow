package com.collateralflow.portfolio;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.collateralflow.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Import(PostgresTestConfiguration.class)
class HoldingApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void listsHoldingsWithCollateralValue() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/holdings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].collateralValue").value("2000000.00"))
                .andExpect(jsonPath("$[1].collateralValue").value("4900000.00"));
    }

    @Test
    void returnsNotFoundForUnknownPortfolio() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000099/holdings"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void usesTheLatestValuation() throws Exception {
        jdbc.sql("""
                INSERT INTO holding_valuation (holding_id, valued_at, market_value, currency)
                VALUES ('00000000-0000-0000-0000-000000000301', '2026-12-02T09:00:00Z', 6000000.00, 'GBP')
                """).update();
        
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/holdings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1].marketValue").value("6000000.00"))
                .andExpect(jsonPath("$[1].collateralValue").value("5880000.00"));
    }

    @Test
    @Transactional
    void doesNotShowHoldingsOfAnotherPortfolio() throws Exception {
        jdbc.sql("""
                INSERT INTO portfolio (id, institution_id, name, reporting_currency)
                VALUES ('00000000-0000-0000-0000-000000000011', '00000000-0000-0000-0000-000000000001', 'Empty portfolio', 'GBP')
                """).update();

        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000011/holdings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void showsEligibilityForDemoHoldings() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/holdings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[1].eligible").value(true))
                .andExpect(jsonPath("$[1].exclusionReasons").isEmpty())
                .andExpect(jsonPath("$[1].policyVersion").value(1));
    }

    @Test
    @Transactional
    void appliesTheNewestPolicyVersion() throws Exception {
        jdbc.sql("""
                INSERT INTO eligibility_policy (id, version, effective_from, allowed_asset_classes, allowed_issuers, allowed_currencies, min_days_to_maturity)
                VALUES ('00000000-0000-0000-0000-000000000502', 2, '2026-12-10T00:00:00Z', '{CASH,GOVERNMENT_BOND}', '{UK Government,Cash}', '{GBP}', 30)
        """).update();

        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/holdings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[2].eligible").value(false))
                .andExpect(jsonPath("$[2].exclusionReasons[0]").value("ISSUER_NOT_ALLOWED"))
                .andExpect(jsonPath("$[2].collateralValue").value("0.00"))
                .andExpect(jsonPath("$[2].policyVersion").value(2));
    }

    @Test
    @Transactional
    void usesTheRulesInEffectAtTheRequestedTime() throws Exception {
        jdbc.sql("""
                INSERT INTO eligibility_policy (id, version, effective_from, allowed_asset_classes, allowed_issuers, allowed_currencies, min_days_to_maturity)
                VALUES ('00000000-0000-0000-0000-000000000502', 2, '2026-12-10T00:00:00Z', '{CASH,GOVERNMENT_BOND}', '{UK Government,Cash}', '{GBP}', 30)
        """).update();

        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/holdings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[2].eligible").value(false))
                .andExpect(jsonPath("$[2].policyVersion").value(2));

        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/holdings")
                .param("asOf", "2026-12-05T12:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[2].eligible").value(true))
                .andExpect(jsonPath("$[2].collateralValue").value("2910000.00"))
                .andExpect(jsonPath("$[2].policyVersion").value(1));

        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/holdings")
                .param("asOf", "2026-11-01T00:00:00Z"))
        .andExpect(status().isBadRequest());
    }
}
