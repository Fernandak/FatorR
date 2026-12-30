package com.br.smartdev.FatorR.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.YearMonth;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String createClient(String name) throws Exception {
        var result = mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","eligibility":"ELIGIBLE"}""".formatted(name)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recordCount").value(0))
                .andReturn();
        var body = result.getResponse().getContentAsString();
        return body.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");
    }

    private String twelveMonthsCsv() {
        var first = YearMonth.of(2025, 12);
        var lines = IntStream.range(0, 12)
                .mapToObj(i -> first.plusMonths(i) + ",2800,10000")
                .collect(Collectors.joining("\n"));
        return "month,qualifiedPayroll,grossRevenue\n" + lines + "\n";
    }

    @Test
    void fullFlowCreateImportAndAssess() throws Exception {
        var id = createClient("Cliente Sintetico A");

        mockMvc.perform(post("/api/v1/clients/{id}/records/import", id)
                        .contentType("text/csv")
                        .content(twelveMonthsCsv()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importedRecords").value(12))
                .andExpect(jsonPath("$.totalRecords").value(12));

        mockMvc.perform(get("/api/v1/clients/{id}/records", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12))
                .andExpect(jsonPath("$[0].month").value("2025-12"));

        mockMvc.perform(get("/api/v1/clients/{id}/assessment", id)
                        .param("month", "2026-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLASSIFIED"))
                .andExpect(jsonPath("$.annex").value("III"))
                .andExpect(jsonPath("$.factorPercent").value(28.00));
    }

    @Test
    void reimportingSameMonthsIsRejected() throws Exception {
        var id = createClient("Cliente Sintetico B");
        mockMvc.perform(post("/api/v1/clients/{id}/records/import", id)
                        .contentType("text/csv")
                        .content(twelveMonthsCsv()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/clients/{id}/records/import", id)
                        .contentType("text/csv")
                        .content(twelveMonthsCsv()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("CSV import rejected"));
    }

    @Test
    void invalidCsvIsRejectedAsWhole() throws Exception {
        var id = createClient("Cliente Sintetico C");
        mockMvc.perform(post("/api/v1/clients/{id}/records/import", id)
                        .contentType("text/csv")
                        .content("""
                                month,qualifiedPayroll,grossRevenue
                                2026-01,2800,10000
                                2026-02,-1,10000
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/clients/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recordCount").value(0));
    }

    @Test
    void unknownClientReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/clients/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Client not found"));
    }
}
