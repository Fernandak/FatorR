package com.br.smartdev.FatorR.api;

import com.br.smartdev.FatorR.domain.FatorRCalculator;
import com.br.smartdev.FatorR.domain.FatorRResult;
import com.br.smartdev.FatorR.portfolio.Client;
import com.br.smartdev.FatorR.portfolio.InMemoryClientRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Portfolio risk panel: every client assessed for one month, ordered by
 * who needs the accountant's attention first — below the threshold,
 * then in the attention band, then manual review, then comfortable,
 * with not-eligible clients last.
 */
@RestController
@RequestMapping("/api/v1/portfolio")
class PortfolioRiskController {

    private static final BigDecimal THRESHOLD_PERCENT = new BigDecimal("28.00");

    private final InMemoryClientRepository repository;
    private final FatorRCalculator calculator = new FatorRCalculator();

    PortfolioRiskController(InMemoryClientRepository repository) {
        this.repository = repository;
    }

    record RiskItem(
            UUID clientId,
            String name,
            String status,
            String annex,
            String riskBand,
            BigDecimal factorPercent,
            BigDecimal distanceToThresholdPoints,
            BigDecimal additionalPayrollToThreshold,
            List<String> warnings) {
    }

    record RiskSummary(
            int totalClients,
            int belowThreshold,
            int attention,
            int comfortable,
            int manualReview,
            int notEligible) {
    }

    record RiskPanelResponse(
            String assessmentMonth,
            RiskSummary summary,
            List<RiskItem> items) {
    }

    @GetMapping("/risk")
    RiskPanelResponse risk(@RequestParam String month) {
        YearMonth assessmentMonth;
        try {
            assessmentMonth = YearMonth.parse(month);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("month must use yyyy-MM format");
        }
        var items = repository.findAll().stream()
                .map(client -> assess(client, assessmentMonth))
                .sorted(Comparator
                        .comparingInt(PortfolioRiskController::attentionOrder)
                        .thenComparing(item -> item.factorPercent() == null
                                ? BigDecimal.valueOf(Long.MAX_VALUE)
                                : item.factorPercent())
                        .thenComparing(RiskItem::name))
                .toList();
        return new RiskPanelResponse(assessmentMonth.toString(), summarize(items), items);
    }

    private RiskItem assess(Client client, YearMonth assessmentMonth) {
        var result = calculator.assess(
                assessmentMonth, client.records(), client.eligibility(),
                client.companyStartMonth());
        var factorPercent = result.factor() == null ? null
                : result.factor().multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
        return new RiskItem(
                client.id(),
                client.name(),
                result.status().name(),
                result.annex() == null ? null : result.annex().name(),
                result.riskBand() == null ? null : result.riskBand().name(),
                factorPercent,
                factorPercent == null ? null
                        : factorPercent.subtract(THRESHOLD_PERCENT)
                                .setScale(2, RoundingMode.HALF_UP),
                result.additionalPayrollToThreshold(),
                result.warnings());
    }

    private static int attentionOrder(RiskItem item) {
        if ("BELOW_THRESHOLD".equals(item.riskBand())) {
            return 0;
        }
        if ("ATTENTION".equals(item.riskBand())) {
            return 1;
        }
        if (FatorRResult.Status.MANUAL_REVIEW_REQUIRED.name().equals(item.status())) {
            return 2;
        }
        if ("COMFORTABLE".equals(item.riskBand())) {
            return 3;
        }
        return 4;
    }

    private RiskSummary summarize(List<RiskItem> items) {
        return new RiskSummary(
                items.size(),
                countBand(items, "BELOW_THRESHOLD"),
                countBand(items, "ATTENTION"),
                countBand(items, "COMFORTABLE"),
                (int) items.stream()
                        .filter(i -> "MANUAL_REVIEW_REQUIRED".equals(i.status()))
                        .count(),
                (int) items.stream()
                        .filter(i -> "NOT_ELIGIBLE".equals(i.status()))
                        .count());
    }

    private int countBand(List<RiskItem> items, String band) {
        return (int) items.stream().filter(i -> band.equals(i.riskBand())).count();
    }
}
