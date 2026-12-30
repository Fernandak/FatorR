package com.br.smartdev.FatorR.portfolio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvRecordsParserTest {

    private final CsvRecordsParser parser = new CsvRecordsParser();

    @Test
    void parsesCommaCsvWithDotDecimals() {
        var records = parser.parse("""
                month,qualifiedPayroll,grossRevenue
                2026-01,2800.00,10000.00
                2026-02,3000.50,11000.25
                """);
        assertEquals(2, records.size());
        assertEquals(YearMonth.of(2026, 1), records.getFirst().month());
        assertEquals(0, records.getFirst().qualifiedPayroll()
                .compareTo(new BigDecimal("2800.00")));
    }

    @Test
    void parsesBrazilianSemicolonCsv() {
        var records = parser.parse("""
                mes;folha;receita
                2026-01;2.800,00;10.000,00
                """);
        assertEquals(1, records.size());
        assertEquals(0, records.getFirst().qualifiedPayroll()
                .compareTo(new BigDecimal("2800.00")));
        assertEquals(0, records.getFirst().grossRevenue()
                .compareTo(new BigDecimal("10000.00")));
    }

    @Test
    void rejectsDuplicateMonthWithLineNumber() {
        var ex = assertThrows(CsvImportException.class, () -> parser.parse("""
                month,qualifiedPayroll,grossRevenue
                2026-01,2800,10000
                2026-01,2800,10000
                """));
        assertTrue(ex.getMessage().contains("line 3"));
        assertTrue(ex.getMessage().contains("duplicate"));
    }

    @Test
    void rejectsNegativeAmount() {
        var ex = assertThrows(CsvImportException.class, () -> parser.parse("""
                month,qualifiedPayroll,grossRevenue
                2026-01,-2800,10000
                """));
        assertTrue(ex.getMessage().contains("line 2"));
    }

    @Test
    void rejectsBadHeaderAndEmptyContent() {
        assertThrows(CsvImportException.class, () -> parser.parse("""
                foo,bar,baz
                2026-01,1,1
                """));
        assertThrows(CsvImportException.class, () -> parser.parse(""));
        assertThrows(CsvImportException.class,
                () -> parser.parse("month,qualifiedPayroll,grossRevenue\n"));
    }

    @Test
    void collectsMultipleLineErrors() {
        var ex = assertThrows(CsvImportException.class, () -> parser.parse("""
                month,qualifiedPayroll,grossRevenue
                2026-13,2800,10000
                2026-02,abc,10000
                """));
        assertEquals(2, ex.errors().size());
    }
}
