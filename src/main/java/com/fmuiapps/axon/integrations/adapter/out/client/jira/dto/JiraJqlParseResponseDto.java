package com.fmuiapps.axon.integrations.adapter.out.client.jira.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraJqlParseResponseDto(
    List<JiraQueryItemDto> queries
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record JiraQueryItemDto(
        String query,
        List<String> errors,
        List<String> warnings,
        // Ignoriamo "structure", ci basta sapere se esiste per capire se il parsing ha avuto successo
        Object structure
    ) {}
}
