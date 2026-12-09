package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.resource.JiraExceptionMappers;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * Base unchecked exception thrown by {@link JiraExceptionMappers} for any HTTP status &gt;= 400.
 * <p>
 * Kept as a regular class (not a record) because exceptions carry mutable state
 * ({@code fillInStackTrace}) and a useful {@code getMessage()}; the payload in {@link #error} is a
 * record instead.
 */
public class JiraApiException extends RuntimeException {

    /**
     * HTTP status returned by Jira.
     */
    private final int status;
    /**
     * Error body, normalised; never {@code null}.
     */
    private final JiraApiError error;
    /**
     * Raw body as received (truncated), useful for logging / unknown shapes.
     */
    private final String rawBody;
    /**
     * Server date of the response ({@code Date} header), if present.
     */
    private final Instant serverDate;
    /**
     * Raw {@code Retry-After} header, if present (429/503).
     */
    private final String retryAfterHeader;

    public JiraApiException(int status, JiraApiError error, String rawBody, Instant serverDate,
                            String retryAfterHeader) {
        this(status, error, rawBody, serverDate, retryAfterHeader, null);
    }

    public JiraApiException(int status, JiraApiError error, String rawBody, Instant serverDate,
                            String retryAfterHeader, Throwable cause) {
        super(buildMessage(status, error, rawBody), cause);
        this.status = status;
        this.error = error == null ? new JiraApiError(List.of(), Map.of(), status) : error;
        this.rawBody = rawBody;
        this.serverDate = serverDate;
        this.retryAfterHeader = retryAfterHeader;
    }

    public int status() {
        return status;
    }

    public JiraApiError error() {
        return error;
    }

    public List<String> messages() {
        return error.allMessages();
    }

    public Map<String, String> fieldErrors() {
        return error.errorsOrEmpty();
    }

    public Optional<String> rawBody() {
        return Optional.ofNullable(rawBody);
    }

    public Optional<Instant> serverDate() {
        return Optional.ofNullable(serverDate);
    }

    /**
     * Delay to wait before retrying, computed as documented by Atlassian (the {@code Retry-After}
     * header value when present, otherwise 1 second as suggested for the search service).
     */
    public Duration retryAfter() {
        return JiraExceptionMappers.parseRetryAfter(retryAfterHeader)
                                   .orElse(Duration.ofSeconds(1));
    }

    /**
     * Log-friendly one liner: {@code Jira API error 400 (jql: bad query)}.
     */
    private static String buildMessage(int status, JiraApiError error, String rawBody) {
        String detail = error == null || error.allMessages()
                                              .isEmpty()
            ? (rawBody == null || rawBody.isBlank() ? "no error body" : truncate(rawBody))
            : String.join("; ", error.allMessages());
        return "Jira API error " + status + ": " + detail;
    }

    private static String truncate(String value) {
        String flat = value.strip()
                           .replaceAll("\\s+", " ");
        return flat.length() <= 300 ? flat : flat.substring(0, 300) + "...";
    }
}
