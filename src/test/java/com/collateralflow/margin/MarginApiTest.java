package com.collateralflow.margin;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.collateralflow.PostgresTestConfiguration;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Import(PostgresTestConfiguration.class)
public class MarginApiTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcClient jdbc; 

    @Test
    void showsSurplusForDemoPortfolio() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/margin-position")
                .param("asOf", "2026-12-05T12:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.required").value("8500000.00"))
                .andExpect(jsonPath("$.surplus").value("1310000.00"))
                .andExpect(jsonPath("$.shortfall").value("0.00"))
                .andExpect(jsonPath("$.coveragePercent").value("115.41"));
    }

    @Test
    @Transactional
    void showsShortfallWhenPolicyExcludesUsBonds() throws Exception {
        jdbc.sql("""
            INSERT INTO eligibility_policy (id, version, effective_from, allowed_asset_classes, allowed_issuers, allowed_currencies, min_days_to_maturity)
            VALUES ('00000000-0000-0000-0000-000000000502', 2, '2026-12-10T00:00:00Z', '{CASH,GOVERNMENT_BOND}', '{UK Government,Cash}', '{GBP}', 30)
        """).update();
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/margin-position")
                .param("asOf", "2026-12-11T12:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.required").value("8500000.00"))
                .andExpect(jsonPath("$.surplus").value("0.00"))
                .andExpect(jsonPath("$.shortfall").value("1600000.00"))
                .andExpect(jsonPath("$.coveragePercent").value("81.17"));
    }

    @Test
    void hasNoCoverageBeforeRequirementArrives() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/margin-position")
                .param("asOf", "2026-12-01T09:30:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.required").value("0.00"))
                .andExpect(jsonPath("$.surplus").value("9810000.00"))
                .andExpect(jsonPath("$.shortfall").value("0.00"))
                .andExpect(jsonPath("$.coveragePercent").value((String) null));
    }

    @Test
    @Transactional
    void doesNotShowMarginPositionOfAnotherPortfolio() throws Exception {
        jdbc.sql("""
                INSERT INTO portfolio (id, institution_id, name, reporting_currency)
                VALUES ('00000000-0000-0000-0000-000000000011', '00000000-0000-0000-0000-000000000001', 'Empty portfolio', 'GBP')
                """).update();

        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000011/margin-position"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.required").value("0.00"))
                .andExpect(jsonPath("$.eligibleCollateral").value("0.00"));
    }   

    @Test
    void returnsNotFoundForUnknownPortfolio() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000099/margin-position"))
                .andExpect(status().isNotFound());
    }
    
}
