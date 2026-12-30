package com.br.smartdev.FatorR.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FatorRCalculatorTest {

    private final FatorRCalculator calculator = new FatorRCalculator();

    /** Twelve identical months inside the window of the assessment month. */
    private List<MonthlyRecord> windowRecords(YearMonth assessment, String payroll, String revenue) {
        var records = new ArrayList<MonthlyRecord>();
        for (var month : AssessmentWindow.forAssessment(assessment).months()) {
            records.add(new MonthlyRecord(month, new BigDecimal(payroll), new BigDecimal(revenue)));
        }
        return records;
    }

    private FatorRResult assess(String payrollPerMonth, String revenuePerMonth) {
        var assessment = YearMonth.of(2026, 12);
        return calculator.assess(assessment,
                windowRecords(assessment, payrollPerMonth, revenuePerMonth),
                ActivityEligibility.ELIGIBLE);
    }

    @Test
    void windowForDecember2026() {
        var window = AssessmentWindow.forAssessment(YearMonth.of(2026, 12));
        assertEquals(AssessmentWindow.RuleVersion.UNTIL_2026, window.ruleVersion());
        assertEquals(YearMonth.of(2025, 12), window.firstMonth());
        assertEquals(YearMonth.of(2026, 11), window.lastMonth());
        assertEquals(12, window.months().size());
    }

    @Test
    void windowForJanuary2027KeepsSameMonths() {
        var window = AssessmentWindow.forAssessment(YearMonth.of(2027, 1));
        assertEquals(AssessmentWindow.RuleVersion.FROM_2027, window.ruleVersion());
        assertEquals(YearMonth.of(2025, 12), window.firstMonth());
        assertEquals(YearMonth.of(2026, 11), window.lastMonth());
    }

    @Test
    void windowForFebruary2027() {
        var window = AssessmentWindow.forAssessment(YearMonth.of(2027, 2));
        assertEquals(AssessmentWindow.RuleVersion.FROM_2027, window.ruleVersion());
        assertEquals(YearMonth.of(2026, 1), window.firstMonth());
        assertEquals(YearMonth.of(2026, 12), window.lastMonth());
    }

    @Test
    void exactlyAtThresholdClassifiesAsAnnexIII() {
        // 12 x 2800 payroll over 12 x 10000 revenue = 28% exactly.
        var result = assess("2800", "10000");
        assertEquals(FatorRResult.Status.CLASSIFIED, result.status());
        assertEquals(FatorRResult.Annex.III, result.annex());
        assertEquals(FatorRResult.RiskBand.ATTENTION, result.riskBand());
        assertEquals(0, result.additionalPayrollToThreshold().compareTo(BigDecimal.ZERO));
    }

    @Test
    void justBelowThresholdClassifiesAsAnnexV() {
        // 27.99% must not be rounded up to the threshold.
        var result = assess("2799", "10000");
        assertEquals(FatorRResult.Annex.V, result.annex());
        assertEquals(FatorRResult.RiskBand.BELOW_THRESHOLD, result.riskBand());
        // Missing 12.00 of payroll in the window to reach 28%.
        assertEquals(0, result.additionalPayrollToThreshold()
                .compareTo(new BigDecimal("12.00")));
    }

    @Test
    void justAboveThresholdClassifiesAsAnnexIII() {
        var result = assess("2801", "10000");
        assertEquals(FatorRResult.Annex.III, result.annex());
        assertEquals(FatorRResult.RiskBand.ATTENTION, result.riskBand());
    }

    @Test
    void comfortableBandStartsAtThirtyPercent() {
        var result = assess("3000", "10000");
        assertEquals(FatorRResult.Annex.III, result.annex());
        assertEquals(FatorRResult.RiskBand.COMFORTABLE, result.riskBand());
    }

    @Test
    void missingMonthRequiresManualReview() {
        var assessment = YearMonth.of(2026, 12);
        var records = windowRecords(assessment, "2800", "10000");
        records.removeLast();
        var result = calculator.assess(assessment, records, ActivityEligibility.ELIGIBLE);
        assertEquals(FatorRResult.Status.MANUAL_REVIEW_REQUIRED, result.status());
        assertNull(result.annex());
        assertNull(result.factor());
        assertTrue(result.warnings().stream().anyMatch(w -> w.contains("Missing")));
    }

    @Test
    void duplicateMonthIsRejected() {
        var assessment = YearMonth.of(2026, 12);
        var records = windowRecords(assessment, "2800", "10000");
        records.add(records.getFirst());
        assertThrows(IllegalArgumentException.class, () ->
                calculator.assess(assessment, records, ActivityEligibility.ELIGIBLE));
    }

    @Test
    void negativeValuesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new MonthlyRecord(
                YearMonth.of(2026, 1), new BigDecimal("-1"), BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new MonthlyRecord(
                YearMonth.of(2026, 1), BigDecimal.TEN, new BigDecimal("-1")));
    }

    @Test
    void zeroRevenueRequiresManualReview() {
        var result = assess("2800", "0");
        assertEquals(FatorRResult.Status.MANUAL_REVIEW_REQUIRED, result.status());
        assertNull(result.annex());
    }

    @Test
    void mixedActivityRequiresManualReview() {
        var assessment = YearMonth.of(2026, 12);
        var result = calculator.assess(assessment,
                windowRecords(assessment, "2800", "10000"),
                ActivityEligibility.MIXED_OR_UNKNOWN);
        assertEquals(FatorRResult.Status.MANUAL_REVIEW_REQUIRED, result.status());
        assertNull(result.annex());
    }

    @Test
    void notEligibleActivityIndicatesNoAnnex() {
        var assessment = YearMonth.of(2026, 12);
        var result = calculator.assess(assessment,
                windowRecords(assessment, "2800", "10000"),
                ActivityEligibility.NOT_ELIGIBLE);
        assertEquals(FatorRResult.Status.NOT_ELIGIBLE, result.status());
        assertNull(result.annex());
    }

    @Test
    void startupInsideWindowRequiresManualReview() {
        var assessment = YearMonth.of(2026, 12);
        var result = calculator.assess(assessment,
                windowRecords(assessment, "2800", "10000"),
                ActivityEligibility.ELIGIBLE,
                YearMonth.of(2026, 6));
        assertEquals(FatorRResult.Status.MANUAL_REVIEW_REQUIRED, result.status());
        assertNull(result.annex());
    }

    @Test
    void recordsOutsideWindowAreIgnored() {
        var assessment = YearMonth.of(2026, 12);
        var records = windowRecords(assessment, "2800", "10000");
        records.add(new MonthlyRecord(YearMonth.of(2024, 1),
                new BigDecimal("999999"), new BigDecimal("999999")));
        var result = calculator.assess(assessment, records, ActivityEligibility.ELIGIBLE);
        assertEquals(FatorRResult.Annex.III, result.annex());
        assertEquals(0, result.totalRevenue().compareTo(new BigDecimal("120000")));
    }
}
