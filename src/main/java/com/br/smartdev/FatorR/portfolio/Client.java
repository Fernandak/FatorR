package com.br.smartdev.FatorR.portfolio;

import com.br.smartdev.FatorR.domain.ActivityEligibility;
import com.br.smartdev.FatorR.domain.MonthlyRecord;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;

/**
 * One client in the accountant's portfolio. The name is a nickname chosen
 * by the accountant; real taxpayer identifiers do not belong here.
 */
public final class Client {

    private final UUID id;
    private final String name;
    private final ActivityEligibility eligibility;
    private final YearMonth companyStartMonth;
    private final Map<YearMonth, MonthlyRecord> records = new TreeMap<>();

    Client(UUID id, String name, ActivityEligibility eligibility,
           YearMonth companyStartMonth, List<MonthlyRecord> initialRecords) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.eligibility = Objects.requireNonNull(eligibility, "eligibility");
        this.companyStartMonth = companyStartMonth;
        initialRecords.forEach(record -> records.put(record.month(), record));
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public ActivityEligibility eligibility() {
        return eligibility;
    }

    public YearMonth companyStartMonth() {
        return companyStartMonth;
    }

    public List<MonthlyRecord> records() {
        return List.copyOf(records.values());
    }

    public boolean hasRecord(YearMonth month) {
        return records.containsKey(month);
    }

    public void addRecords(List<MonthlyRecord> newRecords) {
        for (var record : newRecords) {
            records.put(record.month(), record);
        }
    }
}
