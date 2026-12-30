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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AssessmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Twelve synthetic months ending November 2026, the Dec/2026 window. */
    private String recordsJson(String payroll, String revenue, int months) {
        var first = YearMonth.of(2025, 12);
        return IntStream.range(0, months)
                .mapToObj(i -> """
                        {"month":"%s","qualifiedPayroll":%s,"grossRevenue":%s}"""
                        .formatted(first.plusMonths(i), payroll, revenue))
                .collect(Collectors.joining(",", "[", "]"));
    }

    private String requestJson(String eligibility, String records) {
        return """
                {"assessmentMonth":"2026-12","eligibility":"%s","records":%s}"""
                .formatted(eligibility, records);
    }

    @Test
    void classifiesAtThresholdWithExplanation() throws Exception {
        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("ELIGIBLE", recordsJson("2800", "10000", 12))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLASSIFIED"))
                .andExpect(jsonPath("$.annex").value("III"))
                .andExpect(jsonPath("$.riskBand").value("ATTENTION"))
                .andExpect(jsonPath("$.factorPercent").value(28.00))
                .andExpect(jsonPath("$.ruleVersion").value("UNTIL_2026"))
                .andExpect(jsonPath("$.windowStart").value("2025-12"))
                .andExpect(jsonPath("$.windowEnd").value("2026-11"))
                .andExpect(jsonPath("$.windowMonths.length()").value(12))
                .andExpect(jsonPath("$.disclaimer").exists());
    }

    @Test
    void belowThresholdIndicatesAnnexV() throws Exception {
        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("ELIGIBLE", recordsJson("2000", "10000", 12))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.annex").value("V"))
                .andExpect(jsonPath("$.riskBand").value("BELOW_THRESHOLD"));
    }

    @Test
    void missingMonthReturnsManualReviewWithoutAnnex() throws Exception {
        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("ELIGIBLE", recordsJson("2800", "10000", 11))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MANUAL_REVIEW_REQUIRED"))
                .andExpect(jsonPath("$.annex").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.warnings.length()").value(1));
    }

    @Test
    void invalidMonthFormatReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assessmentMonth":"12/2026","eligibility":"ELIGIBLE",
                                 "records":[{"month":"2026-01","qualifiedPayroll":1,"grossRevenue":1}]}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid assessment request"))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void negativePayrollReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("ELIGIBLE", recordsJson("-1", "10000", 12))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid assessment request"));
    }

    @Test
    void duplicateMonthReturnsProblemDetail() throws Exception {
        var records = recordsJson("2800", "10000", 12);
        var duplicated = records.substring(0, records.length() - 1)
                + ",{\"month\":\"2025-12\",\"qualifiedPayroll\":2800,\"grossRevenue\":10000}]";
        mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("ELIGIBLE", duplicated)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        org.hamcrest.Matchers.containsString("Duplicate")));
    }
}
