package com.fmuiapps.axon.integrations.domain.model.jira;

public record JiraSearchRequest(
    String jql,
    JiraAccessContext accessContext,
    String pageToken, // null per la prima pagina
    int pageSize
) {}
