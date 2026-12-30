package com.br.smartdev.FatorR.api;

import com.br.smartdev.FatorR.domain.ActivityEligibility;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * Assessment input declared by the accountant. Months use ISO
 * {@code yyyy-MM} strings so the wire format stays explicit and stable.
 */
public record AssessmentRequest(
        @NotNull @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])",
                message = "must use yyyy-MM format")
        String assessmentMonth,

        @NotNull
        ActivityEligibility eligibility,

        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])",
                message = "must use yyyy-MM format")
        String companyStartMonth,

        @NotEmpty @Size(max = 36) @Valid
        List<MonthlyRecordRequest> records) {

    public record MonthlyRecordRequest(
            @NotNull @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])",
                    message = "must use yyyy-MM format")
            String month,

            @NotNull @DecimalMin(value = "0", message = "must not be negative")
            BigDecimal qualifiedPayroll,

            @NotNull @DecimalMin(value = "0", message = "must not be negative")
            BigDecimal grossRevenue) {
    }
}
