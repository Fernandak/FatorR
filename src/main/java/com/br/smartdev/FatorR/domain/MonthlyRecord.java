package com.br.smartdev.FatorR.domain;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Objects;

/**
 * One month of qualified payroll and gross revenue, as declared by the
 * accountant. This type does not decide what counts as qualified
 * payroll or eligible revenue; that classification stays with the
 * professional reviewing the assessment.
 */
public record MonthlyRecord(YearMonth month, BigDecimal qualifiedPayroll, BigDecimal grossRevenue) {

    public MonthlyRecord {
        Objects.requireNonNull(month, "month");
        requireNonNegative(qualifiedPayroll, "qualifiedPayroll");
        requireNonNegative(grossRevenue, "grossRevenue");
    }

    private static void requireNonNegative(BigDecimal value, String field) {
        Objects.requireNonNull(value, field);
        if (value.signum() < 0) {
            throw new IllegalArgumentException(field + " must not be negative: " + value);
        }
    }
}
