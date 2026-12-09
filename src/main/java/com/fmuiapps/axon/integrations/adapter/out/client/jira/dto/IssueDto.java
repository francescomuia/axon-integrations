package com.fmuiapps.axon.integrations.adapter.out.client.jira.dto;

import java.net.URI;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Details about an issue (schema {@code IssueBean}).
 *
 * <p>{@code fields} and {@code properties} are deliberately kept as {@code Map<String, Object>}:
 * Jira returns an open-ended dictionary keyed by field id ({@code summary}, {@code status},
 * {@code customfield_10010}, ...), so a closed record is not usable. For a strongly typed view map
 * them yourself, e.g. with {@code ObjectMapper.convertValue(fields().get("status"), Status.class)}.
 * Only the members used by the search resource are modelled here; the rest is ignored.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record IssueDto(

        /** Issue id, e.g. {@code 10002}. */
        String id,

        /** Issue key, e.g. {@code ED-1}. */
        String key,

        /** REST URL of the issue. */
        URI self,

        /** Comma separated list of expansions actually applied. */
        String expand,

        /** The issue fields, keyed by field id. */
        Map<String, Object> fields,

        /** Issue properties, keyed by property key. */
        Map<String, Object> properties
        /* further members of IssueBean (changelog, editmeta, operations, renderedFields,
           transitions, versionedRepresentations, names, schema, fieldsToInclude) are not mapped:
           add them as Map<String, Object> / List<...> if you need them. */) {

    /** {@code true} when the issue was returned with field values. */
    public boolean hasFields() {
        return fields != null && !fields.isEmpty();
    }

    /** Typed access to a single field value; the cast is the caller's responsibility. */
    @SuppressWarnings("unchecked")
    public <T> T field(String fieldId) {
        return fields == null ? null : (T) fields.get(fieldId);
    }
}
