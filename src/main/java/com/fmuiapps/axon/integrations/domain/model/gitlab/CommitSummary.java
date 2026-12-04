package com.fmuiapps.axon.integrations.domain.model.gitlab;

import java.net.URI;
import java.time.Instant;

public record CommitSummary(
    String id,
    String shortId,
    String title,
    String authorName,
    String authorEmail,
    Instant authoredAt,
    URI webUrl
) {}
