package com.br.smartdev.FatorR.api;

import com.br.smartdev.FatorR.domain.FatorRCalculator;
import com.br.smartdev.FatorR.portfolio.Client;
import com.br.smartdev.FatorR.portfolio.CsvImportException;
import com.br.smartdev.FatorR.portfolio.CsvRecordsParser;
import com.br.smartdev.FatorR.portfolio.AssessmentHistoryService;
import com.br.smartdev.FatorR.portfolio.ClientRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

/**
 * Client portfolio: register clients, import monthly records from CSV
 * and assess from the stored records. Assessments are recorded
 * in the audit history.
 */
@RestController
@RequestMapping("/api/v1/clients")
class ClientController {

    private final ClientRepository repository;
    private final AssessmentHistoryService history;
    private final CsvRecordsParser parser = new CsvRecordsParser();
    private final FatorRCalculator calculator = new FatorRCalculator();

    ClientController(ClientRepository repository, AssessmentHistoryService history) {
        this.repository = repository;
        this.history = history;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ClientDtos.ClientResponse create(@Valid @RequestBody ClientDtos.CreateClientRequest request) {
        var start = request.companyStartMonth() == null
                ? null : YearMonth.parse(request.companyStartMonth());
        var client = repository.create(request.name().trim(), request.eligibility(), start);
        return ClientDtos.ClientResponse.from(client);
    }

    @GetMapping
    List<ClientDtos.ClientResponse> list() {
        return repository.findAll().stream()
                .map(ClientDtos.ClientResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    ClientDtos.ClientResponse get(@PathVariable UUID id) {
        return ClientDtos.ClientResponse.from(requireClient(id));
    }

    @GetMapping("/{id}/records")
    List<ClientDtos.MonthlyRecordResponse> records(@PathVariable UUID id) {
        return ClientDtos.recordsOf(requireClient(id));
    }

    @PostMapping(value = "/{id}/records/import", consumes = "text/csv")
    ClientDtos.ImportResponse importCsv(@PathVariable UUID id, @RequestBody String csv) {
        var client = requireClient(id);
        var parsed = parser.parse(csv);
        var conflicts = parsed.stream()
                .filter(record -> client.hasRecord(record.month()))
                .map(record -> "month already imported: " + record.month())
                .toList();
        if (!conflicts.isEmpty()) {
            throw new CsvImportException(conflicts);
        }
        repository.addRecords(client.id(), parsed);
        return new ClientDtos.ImportResponse(
                client.id(), parsed.size(), client.records().size() + parsed.size());
    }

    @GetMapping(value = "/{id}/assessment", produces = MediaType.APPLICATION_JSON_VALUE)
    AssessmentResponse assessment(@PathVariable UUID id,
                                  @RequestParam String month) {
        var client = requireClient(id);
        YearMonth assessmentMonth;
        try {
            assessmentMonth = YearMonth.parse(month);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("month must use yyyy-MM format");
        }
        var result = calculator.assess(
                assessmentMonth, client.records(), client.eligibility(),
                client.companyStartMonth());
        history.record(client.id(), result);
        return AssessmentResponse.from(result);
    }

    record HistoryItem(
            String assessmentMonth,
            String assessedAt,
            String status,
            String annex,
            String riskBand,
            java.math.BigDecimal factorPercent,
            String ruleVersion,
            String windowStart,
            String windowEnd,
            String warnings) {
    }

    @GetMapping("/{id}/assessments")
    List<HistoryItem> assessments(@PathVariable UUID id) {
        requireClient(id);
        return history.listFor(id).stream()
                .map(h -> new HistoryItem(
                        h.getAssessmentMonth(), h.getAssessedAt().toString(),
                        h.getStatus(), h.getAnnex(), h.getRiskBand(),
                        h.getFactorPercent(), h.getRuleVersion(),
                        h.getWindowStart(), h.getWindowEnd(), h.getWarnings()))
                .toList();
    }

    private Client requireClient(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));
    }
}
