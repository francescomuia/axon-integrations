package com.fmuiapps.axon.integrations.adapter.out.client.jira.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The schema of a field (schema {@code JsonTypeBean}), as returned by {@code expand=schema}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JsonTypeDto(

        /** Data type of the field, e.g. {@code string}, {@code array}, {@code status}. */
        String type,

        /** Name of the system field, if any. */
        String system,

        /** URI of the custom field, if any. */
        String custom,

        /** Numeric id of the custom field, if any. */
        Long customId,

        /** Item type when {@code type} is {@code array}. */
        String items,

        /** Configuration of the custom field, if any. */
        Map<String, Object> configuration) {
}
