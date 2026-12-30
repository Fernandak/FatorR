package com.br.smartdev.FatorR.portfolio;

import com.br.smartdev.FatorR.domain.ActivityEligibility;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "clients")
class ClientEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 80)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityEligibility eligibility;

    @Column(length = 7)
    private String companyStartMonth;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.EAGER)
    private List<MonthlyRecordEntity> records = new ArrayList<>();

    protected ClientEntity() {
    }

    ClientEntity(UUID id, String name, ActivityEligibility eligibility, String companyStartMonth) {
        this.id = id;
        this.name = name;
        this.eligibility = eligibility;
        this.companyStartMonth = companyStartMonth;
    }

    UUID getId() {
        return id;
    }

    String getName() {
        return name;
    }

    ActivityEligibility getEligibility() {
        return eligibility;
    }

    String getCompanyStartMonth() {
        return companyStartMonth;
    }

    List<MonthlyRecordEntity> getRecords() {
        return records;
    }
}
