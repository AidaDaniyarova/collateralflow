package com.collateralflow.allocation;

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
public class AllocationApiTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcClient jdbc; 

    @Test
    void proposesPlanForDemoPortfolio() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/allocation-plan")
                .param("cashReserve", "500000.00")
                .param("asOf", "2026-12-05T12:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(3))
                .andExpect(jsonPath("$.lines[2].assetName").value("GBP Cash"))
                .andExpect(jsonPath("$.lines[2].marketValue").value("690000.00"))
                .andExpect(jsonPath("$.feasible").value(true));
    }

    @Test
    @Transactional
    void leavesOutIneligibleAssets() throws Exception {
        jdbc.sql("""
            INSERT INTO eligibility_policy (id, version, effective_from, allowed_asset_classes, allowed_issuers, allowed_currencies, min_days_to_maturity)
            VALUES ('00000000-0000-0000-0000-000000000502', 2, '2026-12-10T00:00:00Z', '{CASH,GOVERNMENT_BOND}', '{UK Government,Cash}', '{GBP}', 30)
        """).update();
        
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/allocation-plan")
                .param("cashReserve", "500000.00")
                .param("asOf", "2026-12-11T12:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(2))
                .andExpect(jsonPath("$.shortfall").value("2100000.00"))
                .andExpect(jsonPath("$.feasible").value(false));
    }

    @Test
    void usesCurrentTimeWithoutAsOf() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/allocation-plan")
                .param("cashReserve", "500000.00"))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsNegativeCashReserve() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000010/allocation-plan")
                .param("cashReserve", "-1.00")
                .param("asOf", "2026-12-05T12:00:00Z"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForUnknownPortfolio() throws Exception {
        mvc.perform(get("/api/v1/portfolios/00000000-0000-0000-0000-000000000099/allocation-plan")
                .param("cashReserve", "500000.00")
                .param("asOf", "2026-12-05T12:00:00Z"))
                .andExpect(status().isNotFound());
    }
    
}
