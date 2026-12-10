package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * 429 - rate limit exceeded (not declared for {@code /search/jql} in the spec, but documented by
 * Atlassian for the Jira Cloud REST API and actually returned in production).
 *
 * <p>Never retry in a tight loop: honour {@link #retryAfter()} (from {@code Retry-After}, 1 second
 * by default as per Atlassian guidance) and adopt a back-off / rate limiter on your side.
 */
public class JiraTooManyRequestsException extends JiraApiException {

  public JiraTooManyRequestsException(
      JiraApiError error, String rawBody, Instant serverDate, String retryAfterHeader) {
    super(
        429,
        error == null ? new JiraApiError(List.of(), Map.of(), 429) : error,
        rawBody,
        serverDate,
        retryAfterHeader);
  }
}
