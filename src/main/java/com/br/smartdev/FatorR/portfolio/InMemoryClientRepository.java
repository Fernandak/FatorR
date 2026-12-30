package com.br.smartdev.FatorR.portfolio;

import com.br.smartdev.FatorR.domain.ActivityEligibility;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Temporary in-memory portfolio storage for the v1 prototype.
 * Data is lost on restart; durable persistence with audit history is a
 * planned next step and must land before any real client data is used.
 */
@Repository
public class InMemoryClientRepository {

    private final Map<UUID, Client> clients = new ConcurrentHashMap<>();

    public Client create(String name, ActivityEligibility eligibility, YearMonth companyStartMonth) {
        var client = new Client(name, eligibility, companyStartMonth);
        clients.put(client.id(), client);
        return client;
    }

    public Optional<Client> findById(UUID id) {
        return Optional.ofNullable(clients.get(id));
    }

    public List<Client> findAll() {
        return clients.values().stream()
                .sorted(Comparator.comparing(Client::name))
                .toList();
    }
}
