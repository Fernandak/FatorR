package com.br.smartdev.FatorR.portfolio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Immutable snapshot of one assessment, so every result shown to a
 * client can be reproduced later with the inputs and rule version used.
 */
@Entity
@Table(name = "assessment_history")
public class AssessmentHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(nullable = false, length = 7)
    private String assessmentMonth;

    @Column(nullable = false)
    private Instant assessedAt;

    @Column(nullable = false)
    private String status;

    private String annex;

    private String riskBand;

    @Column(precision = 10, scale = 4)
    private BigDecimal factorPercent;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalPayroll;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalRevenue;

    @Column(nullable = false)
    private String ruleVersion;

    @Column(nullable = false, length = 7)
    private String windowStart;

    @Column(nullable = false, length = 7)
    private String windowEnd;

    @Column(length = 2000)
    private String warnings;

    protected AssessmentHistoryEntity() {
    }

    public AssessmentHistoryEntity(UUID clientId, String assessmentMonth, Instant assessedAt,
                                   String status, String annex, String riskBand,
                                   BigDecimal factorPercent, BigDecimal totalPayroll,
                                   BigDecimal totalRevenue, String ruleVersion,
                                   String windowStart, String windowEnd, String warnings) {
        this.clientId = clientId;
        this.assessmentMonth = assessmentMonth;
        this.assessedAt = assessedAt;
        this.status = status;
        this.annex = annex;
        this.riskBand = riskBand;
        this.factorPercent = factorPercent;
        this.totalPayroll = totalPayroll;
        this.totalRevenue = totalRevenue;
        this.ruleVersion = ruleVersion;
        this.windowStart = windowStart;
        this.windowEnd = windowEnd;
        this.warnings = warnings;
    }

    public UUID getId() {
        return id;
    }

    public UUID getClientId() {
        return clientId;
    }

    public String getAssessmentMonth() {
        return assessmentMonth;
    }

    public Instant getAssessedAt() {
        return assessedAt;
    }

    public String getStatus() {
        return status;
    }

    public String getAnnex() {
        return annex;
    }

    public String getRiskBand() {
        return riskBand;
    }

    public BigDecimal getFactorPercent() {
        return factorPercent;
    }

    public BigDecimal getTotalPayroll() {
        return totalPayroll;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public String getRuleVersion() {
        return ruleVersion;
    }

    public String getWindowStart() {
        return windowStart;
    }

    public String getWindowEnd() {
        return windowEnd;
    }

    public String getWarnings() {
        return warnings;
    }
}
