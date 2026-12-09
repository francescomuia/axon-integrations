package com.fmuiapps.axon.integrations.adapter.out.client.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraJqlParseResponseDto;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.SearchAndReconcileRequest;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.SearchAndReconcileResultsDto;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.resource.JiraResource;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.resource.request.JqlQueriesRequest;
import com.fmuiapps.axon.integrations.application.port.out.JiraCredentialProvider;
import com.fmuiapps.axon.integrations.application.port.out.JiraPort;
import com.fmuiapps.axon.integrations.domain.exception.jira.JiraIssuesNotFoundException;
import com.fmuiapps.axon.integrations.domain.exception.jira.JiraNotFoundException;
import com.fmuiapps.axon.integrations.domain.exception.jira.JiraQueryNotFoundException;
import com.fmuiapps.axon.integrations.domain.model.jira.*;
import jakarta.enterprise.context.Dependent;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Dependent
public class JiraAdapter implements JiraPort {
    private static final String STRICT = "strict";
    private static final DateTimeFormatter JIRA_UPDATED_FORMAT = DateTimeFormatter.ofPattern(
        "yyyy-MM-dd'T'HH:mm:ss.SSSZ");
    private final JiraCredentialProvider jiraCredentialProvider;
    private final JiraResource jiraResource;
    private final String token = "Bearer";

    public JiraAdapter(JiraCredentialProvider jiraCredentialProvider, @RestClient JiraResource jiraResource) {
        this.jiraCredentialProvider = jiraCredentialProvider;
        this.jiraResource = jiraResource;
    }

    @Override
    public JqlValidationResult validateJql(String query, JiraAccessContext.Technical accessContext) {
        JqlQueriesRequest request = new JqlQueriesRequest(List.of(query));
        String accessToken = token(accessContext);
        JiraJqlParseResponseDto jiraJqlParseResponseDto = jiraResource.parse(accessToken, STRICT, request);

        return jiraJqlParseResponseDto.queries()
                                      .stream()
                                      .findAny()
                                      .map(item -> new JqlValidationResult(
                                          item.query(),
                                          item.errors() == null || item.errors()
                                                                       .isEmpty(),
                                          item.errors(),
                                          item.warnings()))
                                      .orElseThrow(() -> new JiraQueryNotFoundException(
                                          new JiraApiError(List.of("Body is null"), null, null), null));
    }

    @Override
    public IncidentPage search(JiraSearchRequest jiraSearchRequest) {
        String accessToken = token(jiraSearchRequest.accessContext());
        SearchAndReconcileRequest request = SearchAndReconcileRequest.builder()
                                                                     .jql(jiraSearchRequest.jql())
                                                                     .nextPageToken(jiraSearchRequest.pageToken())
                                                                     .maxResults(jiraSearchRequest.pageSize())
                                                                     .fields("summary", "status", "updated")
                                                                     .build();
        SearchAndReconcileResultsDto searchAndReconcileResultsDto = jiraResource.search(accessToken, request);
        if (searchAndReconcileResultsDto.isEmpty()) {
            throw new JiraIssuesNotFoundException(new JiraApiError(List.of("Issues is null"), null, null), null);
        }
        List<Incident> list = searchAndReconcileResultsDto.issues()
                                                          .stream()
                                                          .map(item -> new Incident(item.key(), item.field("summary"),
                                                              extractStatusName(item.field("status")),
                                                              parseUpdated(item.field("updated"))))
                                                          .toList();
        return new IncidentPage(list, searchAndReconcileResultsDto.nextPageToken());
    }

    private static String extractStatusName(Object status) {
        if (status == null) {
            return null;
        }
        if (status instanceof Map<?, ?> map) {
            Object name = map.get("name");
            return name != null ? name.toString() : null;
        }
        return status.toString();
    }

    private static Instant parseUpdated(Object updated) {
        if (updated == null) {
            return null;
        }
        if (updated instanceof Instant instant) {
            return instant;
        }
        return OffsetDateTime.parse(updated.toString(), JIRA_UPDATED_FORMAT)
                             .toInstant();
    }

    private String token(JiraAccessContext jiraAccessContext) {
        return String.format("%s %s", token, this.jiraCredentialProvider.getAccessToken(jiraAccessContext));
    }
}
