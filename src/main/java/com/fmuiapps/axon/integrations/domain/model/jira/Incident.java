package com.fmuiapps.axon.integrations.domain.model.jira;

import java.time.Instant;

public record Incident(
    String issueKey,
    String summary,
    String status,
    Instant updatedAt
) {}
