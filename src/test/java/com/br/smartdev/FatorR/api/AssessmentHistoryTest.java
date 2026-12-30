package com.br.smartdev.FatorR.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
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
class AssessmentHistoryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void assessmentsAreRecordedInHistory() throws Exception {
        var created = mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Cliente Historico","eligibility":"ELIGIBLE"}"""))
                .andExpect(status().isCreated())
                .andReturn();
        var id = created.getResponse().getContentAsString()
                .replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        var first = YearMonth.of(2025, 12);
        var lines = IntStream.range(0, 12)
                .mapToObj(i -> first.plusMonths(i) + ",2800,10000")
                .collect(Collectors.joining("\n"));
        mockMvc.perform(post("/api/v1/clients/{id}/records/import", id)
                        .contentType("text/csv")
                        .content("month,qualifiedPayroll,grossRevenue\n" + lines + "\n"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRecords").value(12));

        mockMvc.perform(get("/api/v1/clients/{id}/assessment", id)
                        .param("month", "2026-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.annex").value("III"));
        mockMvc.perform(get("/api/v1/clients/{id}/assessment", id)
                        .param("month", "2027-01"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/clients/{id}/assessments", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].assessmentMonth").value("2027-01"))
                .andExpect(jsonPath("$[0].ruleVersion").value("FROM_2027"))
                .andExpect(jsonPath("$[1].assessmentMonth").value("2026-12"))
                .andExpect(jsonPath("$[1].annex").value("III"))
                .andExpect(jsonPath("$[1].factorPercent").value(28.00))
                .andExpect(jsonPath("$[1].windowStart").value("2025-12"))
                .andExpect(jsonPath("$[1].windowEnd").value("2026-11"));
    }
}
