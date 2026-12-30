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

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AssessmentExportTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exportsAssessmentCsvAndRecordsHistory() throws Exception {
        var created = mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Cliente Exportacao","eligibility":"ELIGIBLE"}"""))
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
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/clients/{id}/assessment/export", id)
                        .param("month", "2026-12"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        containsString("fatorr-2026-12.csv")))
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(content().string(containsString("client,Cliente Exportacao")))
                .andExpect(content().string(containsString("annex,III")))
                .andExpect(content().string(containsString("factorPercent,28.00")))
                .andExpect(content().string(containsString(
                        "month,qualifiedPayroll,grossRevenue")))
                .andExpect(content().string(containsString("2025-12,2800.00,10000.00")))
                .andExpect(content().string(containsString("2026-11,2800.00,10000.00")))
                .andExpect(content().string(containsString("disclaimer,")));

        mockMvc.perform(get("/api/v1/clients/{id}/assessments", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
