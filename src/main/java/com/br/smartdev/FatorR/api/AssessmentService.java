package com.br.smartdev.FatorR.api;

import com.br.smartdev.FatorR.domain.FatorRCalculator;
import com.br.smartdev.FatorR.domain.MonthlyRecord;
import org.springframework.stereotype.Service;

import java.time.YearMonth;

/** Thin adapter between the HTTP DTOs and the pure calculation engine. */
@Service
class AssessmentService {

    private final FatorRCalculator calculator = new FatorRCalculator();

    AssessmentResponse assess(AssessmentRequest request) {
        var records = request.records().stream()
                .map(r -> new MonthlyRecord(
                        YearMonth.parse(r.month()), r.qualifiedPayroll(), r.grossRevenue()))
                .toList();
        var companyStart = request.companyStartMonth() == null
                ? null
                : YearMonth.parse(request.companyStartMonth());
        var result = calculator.assess(
                YearMonth.parse(request.assessmentMonth()),
                records,
                request.eligibility(),
                companyStart);
        return AssessmentResponse.from(result);
    }
}
