package com.fmuiapps.axon.integrations.adapter.out.client.jira.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response of {@code GET|POST /rest/api/3/search/jql} (schema {@code SearchAndReconcileResults}).
 *
 * <p>Pagination is token based: keep calling with {@code nextPageToken} until {@code isLast} is
 * {@code true} (and/or {@code nextPageToken} is {@code null}). Tokens expire after 7 days.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SearchAndReconcileResultsDto(

        /** {@code true} when this is the last page. */
        Boolean isLast,

        /** Issues found by the search. */
        List<IssueDto> issues,

        /** Field id to display name map (only when {@code expand=names}). */
        Map<String, String> names,

        /** Continuation token for the next page; {@code null} on the last page. */
        String nextPageToken,

        /** Field id to type description (only when {@code expand=schema}). */
        Map<String, JsonTypeDto> schema,

        /** Experimental: warnings produced by the search, may be absent. */
        List<SearchWarningDto> warnings) {

    /** {@code true} when there is another page to fetch. */
    public boolean hasNextPage() {
        return !Boolean.TRUE.equals(isLast) && nextPageToken != null && !nextPageToken.isBlank();
    }

    /** Empty-safe issue list. */
    public List<IssueDto> issuesOrEmpty() {
        return issues == null ? List.of() : issues;
    }
}
