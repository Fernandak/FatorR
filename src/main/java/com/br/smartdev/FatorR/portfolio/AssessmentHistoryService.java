package com.br.smartdev.FatorR.portfolio;

import com.br.smartdev.FatorR.domain.FatorRResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Records and reads immutable assessment snapshots per client. */
@Service
public class AssessmentHistoryService {

    private final AssessmentHistoryJpaRepository history;

    AssessmentHistoryService(AssessmentHistoryJpaRepository history) {
        this.history = history;
    }

    @Transactional
    public void record(UUID clientId, FatorRResult result) {
        var window = result.window();
        var factorPercent = result.factor() == null ? null
                : result.factor().multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
        history.save(new AssessmentHistoryEntity(
                clientId,
                window.assessmentMonth().toString(),
                Instant.now(),
                result.status().name(),
                result.annex() == null ? null : result.annex().name(),
                result.riskBand() == null ? null : result.riskBand().name(),
                factorPercent,
                result.totalPayroll(),
                result.totalRevenue(),
                window.ruleVersion().name(),
                window.firstMonth().toString(),
                window.lastMonth().toString(),
                String.join("; ", result.warnings())));
    }

    @Transactional(readOnly = true)
    public List<AssessmentHistoryEntity> listFor(UUID clientId) {
        return history.findByClientIdOrderByAssessedAtDesc(clientId);
    }
}
