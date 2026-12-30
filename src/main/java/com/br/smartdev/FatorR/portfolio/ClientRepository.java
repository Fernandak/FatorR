package com.br.smartdev.FatorR.portfolio;

import com.br.smartdev.FatorR.domain.ActivityEligibility;
import com.br.smartdev.FatorR.domain.MonthlyRecord;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Portfolio storage used by the API layer. */
public interface ClientRepository {

    Client create(String name, ActivityEligibility eligibility, YearMonth companyStartMonth);

    Optional<Client> findById(UUID id);

    List<Client> findAll();

    void addRecords(UUID clientId, List<MonthlyRecord> records);
}
