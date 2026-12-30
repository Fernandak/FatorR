package com.br.smartdev.FatorR.portfolio;

import com.br.smartdev.FatorR.domain.MonthlyRecord;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Parses monthly payroll/revenue CSV exported from a spreadsheet.
 *
 * <p>Accepted shapes: comma or semicolon delimiter; headers
 * {@code month,qualifiedPayroll,grossRevenue} or the Portuguese aliases
 * {@code mes,folha,receita}; amounts as {@code 2800.00} or Brazilian
 * {@code 2.800,00}. The import is all-or-nothing: any invalid line,
 * duplicate month or negative amount rejects the whole file with
 * line-numbered errors, so a partial import never silently happens.</p>
 */
public final class CsvRecordsParser {

    private static final Set<String> MONTH_HEADERS = Set.of("month", "mes", "mês");
    private static final Set<String> PAYROLL_HEADERS = Set.of("qualifiedpayroll", "folha");
    private static final Set<String> REVENUE_HEADERS = Set.of("grossrevenue", "receita");

    public List<MonthlyRecord> parse(String csv) {
        if (csv == null || csv.isBlank()) {
            throw new CsvImportException(List.of("CSV content is empty"));
        }
        var lines = csv.lines().filter(line -> !line.isBlank()).toList();
        var delimiter = lines.getFirst().contains(";") ? ";" : ",";
        validateHeader(lines.getFirst(), delimiter);

        var errors = new ArrayList<String>();
        var records = new ArrayList<MonthlyRecord>();
        var seenMonths = new HashSet<YearMonth>();
        for (int i = 1; i < lines.size(); i++) {
            var lineNumber = i + 1;
            var fields = lines.get(i).split(delimiter, -1);
            if (fields.length != 3) {
                errors.add("line " + lineNumber + ": expected 3 fields, got " + fields.length);
                continue;
            }
            try {
                var month = YearMonth.parse(fields[0].trim());
                var payroll = parseAmount(fields[1]);
                var revenue = parseAmount(fields[2]);
                if (!seenMonths.add(month)) {
                    errors.add("line " + lineNumber + ": duplicate month " + month);
                    continue;
                }
                records.add(new MonthlyRecord(month, payroll, revenue));
            } catch (DateTimeParseException e) {
                errors.add("line " + lineNumber + ": month must use yyyy-MM format");
            } catch (NumberFormatException e) {
                errors.add("line " + lineNumber + ": invalid amount");
            } catch (IllegalArgumentException e) {
                errors.add("line " + lineNumber + ": " + e.getMessage());
            }
        }
        if (records.isEmpty() && errors.isEmpty()) {
            errors.add("CSV has a header but no data lines");
        }
        if (!errors.isEmpty()) {
            throw new CsvImportException(errors);
        }
        return records;
    }

    private void validateHeader(String header, String delimiter) {
        var fields = header.split(delimiter, -1);
        var valid = fields.length == 3
                && MONTH_HEADERS.contains(normalize(fields[0]))
                && PAYROLL_HEADERS.contains(normalize(fields[1]))
                && REVENUE_HEADERS.contains(normalize(fields[2]));
        if (!valid) {
            throw new CsvImportException(List.of(
                    "header must be month,qualifiedPayroll,grossRevenue "
                            + "(or mes;folha;receita)"));
        }
    }

    private String normalize(String field) {
        return field.trim().toLowerCase().replace(" ", "");
    }

    private BigDecimal parseAmount(String raw) {
        var value = raw.trim().replace("R$", "").replace(" ", "");
        if (value.contains(",")) {
            // Brazilian format: dot groups thousands, comma is decimal.
            value = value.replace(".", "").replace(",", ".");
        }
        return new BigDecimal(value);
    }
}
