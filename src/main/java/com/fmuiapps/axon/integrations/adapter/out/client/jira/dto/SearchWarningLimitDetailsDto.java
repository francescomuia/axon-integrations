package com.fmuiapps.axon.integrations.adapter.out.client.jira.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Experimental: structured details about a JQL clause exceeding its argument limit
 * (schema {@code SearchWarningLimitDetails}).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SearchWarningLimitDetailsDto(

        /** The JQL clause that triggered the limit, e.g. {@code issueHistory()}. */
        String clause,

        /** Arguments passed to the clause. */
        String arguments,

        /** Maximum number of arguments allowed for the clause. */
        Long limit,

        /** Number of arguments actually supplied. */
        Long actual) {
}
