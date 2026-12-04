package com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GitLabTagDto(
    String name,
    String message,
    String target,
    @JsonProperty("protected") boolean isProtected,
    @JsonProperty("created_at") Instant createdAt,
    GitLabCommitDto commit
) {
    // Sotto-record per parsare il blocco annidato "commit"
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GitLabCommitDto(
        String id,
        @JsonProperty("short_id") String shortId,
        String title,
        @JsonProperty("author_name") String authorName,
        @JsonProperty("author_email") String authorEmail,
        @JsonProperty("authored_date") Instant authoredDate,
        @JsonProperty("web_url") String webUrl
    ) {}
}
