package com.br.smartdev.FatorR.domain;

import java.math.BigDecimal;
import java.util.List;

/**
 * Explainable outcome of an assessment. When the status is not
 * CLASSIFIED, no annex is indicated: the tool asks for manual review
 * instead of inventing a definitive number.
 *
 * @param factor payroll divided by revenue, or null when not classified
 * @param annex indicated annex, or null when not classified
 * @param additionalPayrollToThreshold extra qualified payroll that would
 *        have been needed in the window to reach the 28% threshold;
 *        simulation only, never a recommendation
 */
public record FatorRResult(
        Status status,
        AssessmentWindow window,
        BigDecimal totalPayroll,
        BigDecimal totalRevenue,
        BigDecimal factor,
        Annex annex,
        RiskBand riskBand,
        BigDecimal additionalPayrollToThreshold,
        List<String> warnings) {

    public enum Status {
        CLASSIFIED,
        MANUAL_REVIEW_REQUIRED,
        NOT_ELIGIBLE
    }

    public enum Annex {
        III,
        V
    }

    public enum RiskBand {
        /** Factor at or above 30%. */
        COMFORTABLE,
        /** Factor at or above 28% and below 30%. */
        ATTENTION,
        /** Factor below 28%. */
        BELOW_THRESHOLD
    }

    public FatorRResult {
        warnings = List.copyOf(warnings);
    }
}
