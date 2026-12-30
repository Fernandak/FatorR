package com.br.smartdev.FatorR.portfolio;

import com.br.smartdev.FatorR.domain.ActivityEligibility;
import com.br.smartdev.FatorR.domain.MonthlyRecord;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Durable portfolio storage backed by JPA. Clients and monthly records
 * survive restarts in the configured database.
 */
@Repository
@Transactional
public class JpaClientRepository implements ClientRepository {

    private final ClientJpaRepository clients;

    JpaClientRepository(ClientJpaRepository clients) {
        this.clients = clients;
    }

    @Override
    public Client create(String name, ActivityEligibility eligibility, YearMonth companyStartMonth) {
        var entity = new ClientEntity(UUID.randomUUID(), name, eligibility,
                companyStartMonth == null ? null : companyStartMonth.toString());
        return toDomain(clients.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Client> findById(UUID id) {
        return clients.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Client> findAll() {
        return clients.findAll().stream()
                .map(this::toDomain)
                .sorted(Comparator.comparing(Client::name))
                .toList();
    }

    @Override
    public void addRecords(UUID clientId, List<MonthlyRecord> records) {
        var entity = clients.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found: " + clientId));
        for (var record : records) {
            entity.getRecords().add(new MonthlyRecordEntity(
                    entity, record.month().toString(),
                    record.qualifiedPayroll(), record.grossRevenue()));
        }
        clients.save(entity);
    }

    private Client toDomain(ClientEntity entity) {
        var records = entity.getRecords().stream()
                .map(r -> new MonthlyRecord(
                        YearMonth.parse(r.getMonth()),
                        r.getQualifiedPayroll(), r.getGrossRevenue()))
                .toList();
        return new Client(
                entity.getId(), entity.getName(), entity.getEligibility(),
                entity.getCompanyStartMonth() == null
                        ? null : YearMonth.parse(entity.getCompanyStartMonth()),
                records);
    }
}
