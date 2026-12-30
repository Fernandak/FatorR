package com.br.smartdev.FatorR.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.YearMonth;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class PortfolioRiskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private void createClientWithPayroll(String name, String eligibility,
                                         String payrollPerMonth, int months) throws Exception {
        var result = mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","eligibility":"%s"}"""
                                .formatted(name, eligibility)))
                .andExpect(status().isCreated())
                .andReturn();
        var id = result.getResponse().getContentAsString()
                .replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");
        if (months == 0) {
            return;
        }
        var first = YearMonth.of(2025, 12);
        var lines = IntStream.range(0, months)
                .mapToObj(i -> first.plusMonths(i) + "," + payrollPerMonth + ",10000")
                .collect(Collectors.joining("\n"));
        mockMvc.perform(post("/api/v1/clients/{id}/records/import", id)
                        .contentType("text/csv")
                        .content("month,qualifiedPayroll,grossRevenue\n" + lines + "\n"))
                .andExpect(status().isOk());
    }

    @Test
    void ordersByAttentionAndSummarizes() throws Exception {
        createClientWithPayroll("Painel Confortavel", "ELIGIBLE", "3500", 12);
        createClientWithPayroll("Painel Abaixo", "ELIGIBLE", "2000", 12);
        createClientWithPayroll("Painel Atencao", "ELIGIBLE", "2900", 12);
        createClientWithPayroll("Painel Revisao", "ELIGIBLE", "2800", 11);
        createClientWithPayroll("Painel Inelegivel", "NOT_ELIGIBLE", "2800", 12);

        mockMvc.perform(get("/api/v1/portfolio/risk").param("month", "2026-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessmentMonth").value("2026-12"))
                .andExpect(jsonPath("$.summary.belowThreshold").value(1))
                .andExpect(jsonPath("$.summary.attention").value(1))
                .andExpect(jsonPath("$.summary.comfortable").value(1))
                .andExpect(jsonPath("$.summary.manualReview").value(1))
                .andExpect(jsonPath("$.summary.notEligible").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Painel Abaixo"))
                .andExpect(jsonPath("$.items[0].annex").value("V"))
                .andExpect(jsonPath("$.items[0].distanceToThresholdPoints").value(-8.00))
                .andExpect(jsonPath("$.items[1].name").value("Painel Atencao"))
                .andExpect(jsonPath("$.items[2].name").value("Painel Revisao"))
                .andExpect(jsonPath("$.items[2].status").value("MANUAL_REVIEW_REQUIRED"))
                .andExpect(jsonPath("$.items[3].name").value("Painel Confortavel"))
                .andExpect(jsonPath("$.items[4].name").value("Painel Inelegivel"));
    }

    @Test
    void invalidMonthReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/portfolio/risk").param("month", "12-2026"))
                .andExpect(status().isBadRequest());
    }
}
