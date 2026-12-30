package com.br.smartdev.FatorR.api;

import com.br.smartdev.FatorR.domain.ActivityEligibility;
import com.br.smartdev.FatorR.portfolio.Client;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Wire shapes for the client portfolio endpoints. */
final class ClientDtos {

    private ClientDtos() {
    }

    record CreateClientRequest(
            @NotBlank @Size(max = 80) String name,
            @NotNull ActivityEligibility eligibility,
            @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])",
                    message = "must use yyyy-MM format")
            String companyStartMonth) {
    }

    record ClientResponse(
            UUID id,
            String name,
            String eligibility,
            String companyStartMonth,
            int recordCount) {

        static ClientResponse from(Client client) {
            return new ClientResponse(
                    client.id(),
                    client.name(),
                    client.eligibility().name(),
                    client.companyStartMonth() == null
                            ? null : client.companyStartMonth().toString(),
                    client.records().size());
        }
    }

    record MonthlyRecordResponse(String month, BigDecimal qualifiedPayroll, BigDecimal grossRevenue) {
    }

    record ImportResponse(UUID clientId, int importedRecords, int totalRecords) {
    }

    static List<MonthlyRecordResponse> recordsOf(Client client) {
        return client.records().stream()
                .map(r -> new MonthlyRecordResponse(
                        r.month().toString(), r.qualifiedPayroll(), r.grossRevenue()))
                .toList();
    }
}
