package com.fmuiapps.axon.integrations.adapter.out.client.jira.resource.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

// Opzionale: se usi quarkus-hibernate-validator

public record JqlQueriesRequest(
    @JsonProperty("queries") // Opzionale se il nome del campo coincide con il JSON
    List<String> queries
) {
    // Costruttore compatto per garantire l'immutabilità (Best practice Java 21)
    public JqlQueriesRequest {
        queries = (queries != null) ? List.copyOf(queries) : List.of();
    }
}
