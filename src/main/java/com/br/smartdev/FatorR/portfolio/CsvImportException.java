package com.br.smartdev.FatorR.portfolio;

import java.util.List;

/** CSV import rejected as a whole, with one message per problem found. */
public class CsvImportException extends RuntimeException {

    private final List<String> errors;

    public CsvImportException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> errors() {
        return errors;
    }
}
