package com.br.smartdev.FatorR.portfolio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(name = "monthly_records",
        uniqueConstraints = @UniqueConstraint(columnNames = {"client_id", "record_month"}))
class MonthlyRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private java.util.UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @Column(name = "record_month", nullable = false, length = 7)
    private String month;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal qualifiedPayroll;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal grossRevenue;

    protected MonthlyRecordEntity() {
    }

    MonthlyRecordEntity(ClientEntity client, String month,
                        BigDecimal qualifiedPayroll, BigDecimal grossRevenue) {
        this.client = client;
        this.month = month;
        this.qualifiedPayroll = qualifiedPayroll;
        this.grossRevenue = grossRevenue;
    }

    String getMonth() {
        return month;
    }

    BigDecimal getQualifiedPayroll() {
        return qualifiedPayroll;
    }

    BigDecimal getGrossRevenue() {
        return grossRevenue;
    }
}
