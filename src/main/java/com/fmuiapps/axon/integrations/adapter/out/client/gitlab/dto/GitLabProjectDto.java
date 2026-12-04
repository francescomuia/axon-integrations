package com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true) // Ignora tutti i 50+ campi inutili
public record GitLabProjectDto(
    Long id,
    String name,
    String description,
    @JsonProperty("path_with_namespace") String pathWithNamespace,
    @JsonProperty("web_url") String webUrl,
    @JsonProperty("ssh_url_to_repo") String sshUrl,
    @JsonProperty("http_url_to_repo") String httpUrl,
    String visibility,
    boolean archived,
    NamespaceDto namespace,
    @JsonProperty("created_at") Instant createdAt,
    @JsonProperty("last_activity_at") Instant lastActivityAt
) {
    public record NamespaceDto(String full_path) {}
}
