package com.fmuiapps.axon.integrations.domain.model.jira;

import java.util.List;

public record IncidentPage(
    List<Incident> incidents,
    String nextPageToken // null se non ci sono altre pagine
) {}
