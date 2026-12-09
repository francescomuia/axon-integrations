package com.fmuiapps.axon.integrations.adapter.out.client.jira.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body of {@code POST /rest/api/3/search/jql}
 * (schema {@code SearchAndReconcileRequestBean}).
 *
 * <p>All members are optional: {@code maxResults} defaults to 50 server-side, {@code fields} to
 * {@code ["id"]}. Use {@link #builder()} for a readable construction, or the static factories.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record SearchAndReconcileRequest(

        /** JQL expression. Must be a bounded query (search restriction), max 7 fields in order by. */
        String jql,

        /** Token of the page to fetch; {@code null} for the first page. */
        String nextPageToken,

        /** Page size, Jira default 50, max 5000. */
        Integer maxResults,

        /** Fields to return, e.g. {@code List.of("*navigable")} or {@code List.of("summary", "status")}. */
        List<String> fields,

        /** Comma separated expand options, e.g. {@code "names,changelog"}. */
        String expand,

        /** Up to 5 issue property keys to include. */
        List<String> properties,

        /** Reference fields by key instead of id. */
        Boolean fieldsByKeys,

        /** Fail early if all field data cannot be retrieved. Note: only available on the POST body. */
        Boolean failFast,

        /** Up to 50 issue ids to reconcile for read-after-write consistency. */
        List<Long> reconcileIssues,

        /** Also return issues of archived projects. */
        Boolean includeArchivedProjects) {

    public static Builder builder() {
        return new Builder();
    }

    /** Convenience factory: JQL + fields, page from {@code nextPageToken}. */
    public static SearchAndReconcileRequest of(String jql, List<String> fields, String nextPageToken, Integer maxResults) {
        return builder().jql(jql).fields(fields).nextPageToken(nextPageToken).maxResults(maxResults).build();
    }

    /** Same request but pointing to the next page. */
    public SearchAndReconcileRequest withNextPageToken(String token) {
        return new SearchAndReconcileRequest(jql, token, maxResults, fields, expand, properties,
                fieldsByKeys, failFast, reconcileIssues, includeArchivedProjects);
    }

    public static final class Builder {
        private String jql;
        private String nextPageToken;
        private Integer maxResults;
        private List<String> fields;
        private String expand;
        private List<String> properties;
        private Boolean fieldsByKeys;
        private Boolean failFast;
        private List<Long> reconcileIssues;
        private Boolean includeArchivedProjects;

        public Builder jql(String jql) {
            this.jql = jql;
            return this;
        }

        public Builder nextPageToken(String nextPageToken) {
            this.nextPageToken = nextPageToken;
            return this;
        }

        public Builder maxResults(Integer maxResults) {
            this.maxResults = maxResults;
            return this;
        }

        public Builder fields(String... fields) {
            this.fields = List.of(fields);
            return this;
        }

        public Builder fields(List<String> fields) {
            this.fields = fields;
            return this;
        }

        public Builder expand(String expand) {
            this.expand = expand;
            return this;
        }

        public Builder properties(List<String> properties) {
            this.properties = properties;
            return this;
        }

        public Builder fieldsByKeys(Boolean fieldsByKeys) {
            this.fieldsByKeys = fieldsByKeys;
            return this;
        }

        public Builder failFast(Boolean failFast) {
            this.failFast = failFast;
            return this;
        }

        public Builder reconcileIssues(Long... issueIds) {
            this.reconcileIssues = List.of(issueIds);
            return this;
        }

        public Builder includeArchivedProjects(Boolean includeArchivedProjects) {
            this.includeArchivedProjects = includeArchivedProjects;
            return this;
        }

        public SearchAndReconcileRequest build() {
            return new SearchAndReconcileRequest(jql, nextPageToken, maxResults, fields, expand, properties,
                    fieldsByKeys, failFast, reconcileIssues, includeArchivedProjects);
        }
    }
}
