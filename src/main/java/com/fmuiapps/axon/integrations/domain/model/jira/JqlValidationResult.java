package com.fmuiapps.axon.integrations.domain.model.jira;

import java.util.List;
import java.util.Objects;

public record JqlValidationResult(
    String query,
    boolean isValid,
    List<String> errors,
    List<String> warnings
) {
    public JqlValidationResult {
        Objects.requireNonNull(query, "La query non può essere nulla");
        // Garantisce immutabilità e previene NullPointerException
        errors = errors != null ? List.copyOf(errors) : List.of();
        warnings = warnings != null ? List.copyOf(warnings) : List.of();
    }

    // Metodi di convenienza per la logica di business
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
