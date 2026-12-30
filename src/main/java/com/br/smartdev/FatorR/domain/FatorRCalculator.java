package com.br.smartdev.FatorR.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * Pure Fator R calculation engine.
 *
 * <p>Classification compares total qualified payroll with 28% of total
 * gross revenue using exact decimal arithmetic, without rounding the
 * factor before classifying. Eligibility, payroll qualification and
 * revenue eligibility are inputs declared by the accountant, never
 * inferred here. This is not an official calculation and does not
 * replace professional review or PGDAS-D.</p>
 */
public final class FatorRCalculator {

    public static final BigDecimal THRESHOLD = new BigDecimal("0.28");
    private static final BigDecimal COMFORTABLE = new BigDecimal("0.30");

    public FatorRResult assess(YearMonth assessmentMonth,
                               List<MonthlyRecord> records,
                               ActivityEligibility eligibility) {
        return assess(assessmentMonth, records, eligibility, null);
    }

    /**
     * @param companyStartMonth first month of operation, or null when the
     *                          company already operated before the window
     */
    public FatorRResult assess(YearMonth assessmentMonth,
                               List<MonthlyRecord> records,
                               ActivityEligibility eligibility,
                               YearMonth companyStartMonth) {
        Objects.requireNonNull(records, "records");
        Objects.requireNonNull(eligibility, "eligibility");
        var window = AssessmentWindow.forAssessment(assessmentMonth);
        var warnings = new ArrayList<String>();

        switch (eligibility) {
            case NOT_ELIGIBLE -> {
                warnings.add("Activity declared as not subject to Fator R; no annex indicated.");
                return new FatorRResult(FatorRResult.Status.NOT_ELIGIBLE, window,
                        BigDecimal.ZERO, BigDecimal.ZERO, null, null, null, null, warnings);
            }
            case MIXED_OR_UNKNOWN -> {
                warnings.add("Mixed or unknown activity eligibility requires manual review.");
                return manualReview(window, warnings);
            }
            case ELIGIBLE -> {
                // Continue to the arithmetic below.
            }
        }

        if (companyStartMonth != null && companyStartMonth.isAfter(window.firstMonth())) {
            warnings.add("Company started inside the assessment window ("
                    + companyStartMonth + "); startup rules require manual review.");
            return manualReview(window, warnings);
        }

        var byMonth = new HashMap<YearMonth, MonthlyRecord>();
        for (var record : records) {
            Objects.requireNonNull(record, "record");
            if (byMonth.put(record.month(), record) != null) {
                throw new IllegalArgumentException("Duplicate monthly record: " + record.month());
            }
        }

        var totalPayroll = BigDecimal.ZERO;
        var totalRevenue = BigDecimal.ZERO;
        for (var month : window.months()) {
            var record = byMonth.get(month);
            if (record == null) {
                warnings.add("Missing monthly record: " + month);
            } else {
                totalPayroll = totalPayroll.add(record.qualifiedPayroll());
                totalRevenue = totalRevenue.add(record.grossRevenue());
            }
        }
        if (!warnings.isEmpty()) {
            return manualReview(window, warnings);
        }
        if (totalRevenue.signum() == 0) {
            warnings.add("Total gross revenue in the window is zero; manual review required.");
            return manualReview(window, warnings);
        }

        var factor = totalPayroll.divide(totalRevenue, 10, RoundingMode.HALF_UP);
        var atOrAboveThreshold =
                totalPayroll.compareTo(totalRevenue.multiply(THRESHOLD)) >= 0;
        var annex = atOrAboveThreshold ? FatorRResult.Annex.III : FatorRResult.Annex.V;
        var riskBand = riskBand(totalPayroll, totalRevenue, atOrAboveThreshold);
        var additional = totalRevenue.multiply(THRESHOLD).subtract(totalPayroll).max(BigDecimal.ZERO);

        return new FatorRResult(FatorRResult.Status.CLASSIFIED, window,
                totalPayroll, totalRevenue, factor, annex, riskBand,
                additional.setScale(2, RoundingMode.HALF_UP), warnings);
    }

    private FatorRResult.RiskBand riskBand(BigDecimal totalPayroll,
                                           BigDecimal totalRevenue,
                                           boolean atOrAboveThreshold) {
        if (totalPayroll.compareTo(totalRevenue.multiply(COMFORTABLE)) >= 0) {
            return FatorRResult.RiskBand.COMFORTABLE;
        }
        return atOrAboveThreshold
                ? FatorRResult.RiskBand.ATTENTION
                : FatorRResult.RiskBand.BELOW_THRESHOLD;
    }

    private FatorRResult manualReview(AssessmentWindow window, List<String> warnings) {
        return new FatorRResult(FatorRResult.Status.MANUAL_REVIEW_REQUIRED, window,
                BigDecimal.ZERO, BigDecimal.ZERO, null, null, null, null, warnings);
    }
}
