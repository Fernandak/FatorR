package com.br.smartdev.FatorR.api;

import com.br.smartdev.FatorR.domain.FatorRResult;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Explainable assessment output: it always shows the window and rule
 * version used, and only indicates an annex when the engine classified
 * the case. Amounts are simulations for professional review, never an
 * official calculation.
 */
public record AssessmentResponse(
        String status,
        String assessmentMonth,
        String ruleVersion,
        String windowStart,
        String windowEnd,
        List<String> windowMonths,
        BigDecimal totalPayroll,
        BigDecimal totalRevenue,
        BigDecimal factor,
        BigDecimal factorPercent,
        String annex,
        String riskBand,
        BigDecimal additionalPayrollToThreshold,
        List<String> warnings,
        String disclaimer) {

    private static final String DISCLAIMER =
            "Simulation for professional review only; not an official calculation "
                    + "and not a substitute for the accountant or PGDAS-D.";

    static AssessmentResponse from(FatorRResult result) {
        var window = result.window();
        var factor = result.factor();
        return new AssessmentResponse(
                result.status().name(),
                window.assessmentMonth().toString(),
                window.ruleVersion().name(),
                window.firstMonth().toString(),
                window.lastMonth().toString(),
                window.months().stream().map(Object::toString).toList(),
                result.totalPayroll(),
                result.totalRevenue(),
                factor,
                factor == null ? null
                        : factor.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP),
                result.annex() == null ? null : result.annex().name(),
                result.riskBand() == null ? null : result.riskBand().name(),
                result.additionalPayrollToThreshold(),
                result.warnings(),
                DISCLAIMER);
    }
}
