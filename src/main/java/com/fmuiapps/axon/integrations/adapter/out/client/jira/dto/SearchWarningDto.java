package com.fmuiapps.axon.integrations.adapter.out.client.jira.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Experimental: a warning returned alongside successful search results (schema {@code SearchWarning}).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SearchWarningDto(

        /** Warning type, e.g. {@code CLAUSE_LIMIT_EXCEEDED}. */
        String type,

        /** Human readable explanation, safe to show to end users. */
        String message,

        /** Structured details, when the warning type provides them. */
        SearchWarningLimitDetailsDto details) {
}
