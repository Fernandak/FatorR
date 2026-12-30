package com.br.smartdev.FatorR.domain;

import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * The 12 historical months summed for an assessment month, plus the rule
 * version that produced them, so every result can show which rule was
 * applied. Window mapping follows
 * docs/research/fr-01-regulatory-market-baseline.md and still requires
 * professional review before any production claim.
 */
public record AssessmentWindow(YearMonth assessmentMonth, RuleVersion ruleVersion, List<YearMonth> months) {

    public enum RuleVersion {
        /** Assessments up to December 2026: 12 months ending the month before. */
        UNTIL_2026,
        /** Assessments from January 2027: 12 months ending two months before. */
        FROM_2027
    }

    private static final YearMonth FIRST_2027_ASSESSMENT = YearMonth.of(2027, 1);

    public AssessmentWindow {
        Objects.requireNonNull(assessmentMonth, "assessmentMonth");
        Objects.requireNonNull(ruleVersion, "ruleVersion");
        months = List.copyOf(Objects.requireNonNull(months, "months"));
        if (months.size() != 12) {
            throw new IllegalArgumentException("Assessment window must have 12 months");
        }
    }

    public static AssessmentWindow forAssessment(YearMonth assessmentMonth) {
        Objects.requireNonNull(assessmentMonth, "assessmentMonth");
        var rule = assessmentMonth.isBefore(FIRST_2027_ASSESSMENT)
                ? RuleVersion.UNTIL_2026
                : RuleVersion.FROM_2027;
        var lastMonth = switch (rule) {
            case UNTIL_2026 -> assessmentMonth.minusMonths(1);
            case FROM_2027 -> assessmentMonth.minusMonths(2);
        };
        var months = IntStream.rangeClosed(0, 11)
                .mapToObj(i -> lastMonth.minusMonths(11L - i))
                .toList();
        return new AssessmentWindow(assessmentMonth, rule, months);
    }

    public YearMonth firstMonth() {
        return months.getFirst();
    }

    public YearMonth lastMonth() {
        return months.getLast();
    }
}
