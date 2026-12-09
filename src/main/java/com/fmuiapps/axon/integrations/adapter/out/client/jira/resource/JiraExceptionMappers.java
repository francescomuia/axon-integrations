package com.fmuiapps.axon.integrations.adapter.out.client.jira.resource;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;
import com.fmuiapps.axon.integrations.domain.exception.jira.*;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * {@code @ClientExceptionMapper} for {@code /rest/api/3/search/jql}.
 *
 * <h2>Mapping (statuses taken from the OpenAPI document)</h2>
 * <pre>
 * 400  Returned if the search request is invalid            -> JiraBadRequestException
 * 401  Authentication credentials incorrect or missing      -> JiraUnauthorizedException
 * 403  permissions / missing OAuth scope (not declared for this path, but returned) -> JiraForbiddenException
 * 404  wrong site / wrong path                              -> JiraNotFoundException
 * 429  rate limit (Atlassian-wide, not declared here)       -> JiraTooManyRequestsException
 * 5xx                                                       -> JiraServerErrorException
 * any other 4xx                                             -> JiraClientErrorException
 * </pre>
 * Transport failures (timeout, DNS, TLS) never reach this class: see
 * {@link }.
 *
 * <h2>Registration</h2>
 * The annotation itself must sit on a static method of the REST Client interface (Quarkus accepts
 * <b>exactly one</b> {@code @ClientExceptionMapper} per interface), which delegates here:
 * <pre>
 * &#64;ClientExceptionMapper
 * static RuntimeException toException(Response response, java.lang.reflect.Method method) {
 *     return JiraExceptionMappers.toException(response, method);
 * }
 * </pre>
 * The {@link java.lang.reflect.Method} parameter is optional and tells you which client method failed.
 */
public final class JiraExceptionMappers {

    private static final Logger LOG = Logger.getLogger(JiraExceptionMappers.class);

    /**
     * Max characters of an error body we keep.
     */
    private static final int BODY_LIMIT = 8 * 1024;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JiraExceptionMappers() {
    }

    /**
     * Minimal form: status + body only.
     */
    public static RuntimeException toException(Response response) {
        return toException(response, null);
    }

    /**
     * Full form: also receives the client method that failed, which is handy for logs and for
     * messages that mention the operation.
     *
     * @param response the error response (closed by this method)
     * @param method   the invoked client method, may be {@code null}
     */
    public static RuntimeException toException(Response response, java.lang.reflect.Method method) {
        int status = response.getStatus();
        String rawBody = readBody(response);
        String retryAfter = response.getHeaderString("Retry-After");
        Instant serverDate = parseServerDate(response.getHeaderString("Date"));
        JiraApiError error = parseError(rawBody, status);

        String where = "GET|POST /rest/api/3/search/jql"
                       + (method == null ? "" : " via " + method.getName());

        switch (status) {
            case 400 -> {
                // bad JQL / unbounded query / invalid parameter: don't log the whole body at info
                LOG.infof("Jira rejected the search (%s): %s", where, error.allMessages());
                return new JiraBadRequestException(error, rawBody);
            }
            case 401 -> {
                // no schema in the spec for this status: never keep the body, it may echo credentials
                LOG.debugf("Jira 401 on %s", where);
                return new JiraUnauthorizedException(error, null);
            }
            case 403 -> {
                LOG.warnf("Jira 403 on %s: check Browse projects permission and 'read:jira-work' scope. %s",
                    where, String.join("; ", error.allMessages()));
                return new JiraForbiddenException(error, rawBody);
            }
            case 404 -> {
                LOG.warnf("Jira 404 on %s: check quarkus.rest-client.jira-cloud.url", where);
                return new JiraNotFoundException(error, rawBody);
            }
            case 429 -> {
                Duration wait = parseRetryAfter(retryAfter).orElse(Duration.ofSeconds(1));
                LOG.warnf("Jira rate limit hit on %s, retry after %s", where, wait);
                return new JiraTooManyRequestsException(error, rawBody, serverDate, retryAfter);
            }
            default -> {
                if (status >= 500) {
                    LOG.errorf("Jira %d on %s: %s", status, where, String.join("; ", error.allMessages()));
                    return new JiraServerErrorException(status, error, rawBody);
                }
                LOG.warnf("Unexpected Jira status %d on %s: %s (body: %s)",
                    status, where, error.allMessages(), rawBody);
                return new JiraClientErrorException(status, error, rawBody);
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Reads the body, bounded, never throwing; always closes the response.
     */
    static String readBody(Response response) {
        try {
            if (response.getEntity() == null) {
                return null;
            }
            String body = response.readEntity(String.class);
            if (body == null) {
                return null;
            }
            String trimmed = body.strip();
            return trimmed.length() <= BODY_LIMIT ? trimmed : trimmed.substring(0, BODY_LIMIT);
        } catch (RuntimeException e) {
            // e.g. BlockingNotAllowedException on the event loop with streaming entities
            return null;
        } finally {
            response.close();
        }
    }

    /**
     * Normalises the different error shapes of the Jira API: {@code ErrorCollection}
     * ({@code errorMessages}/{@code errors}), {@code ErrorMessage} ({@code message}), a bare JSON
     * string, or plain text/HTML.
     */
    static JiraApiError parseError(String body, int status) {
        if (body == null || body.isBlank()) {
            return new JiraApiError(List.of(), Map.of(), status);
        }
        if (body.startsWith("{") || body.startsWith("[")) {
            try {
                JiraApiError parsed = MAPPER.readValue(body, JiraApiError.class);
                if (parsed != null && (!parsed.messagesOrEmpty()
                                              .isEmpty() || !parsed.errorsOrEmpty()
                                                                   .isEmpty())) {
                    return parsed;
                }
                Map<?, ?> asMap = MAPPER.readValue(body, Map.class);
                Object message = asMap.get("message");
                if (message instanceof String text) {
                    return new JiraApiError(List.of(text), Map.of(), status);
                }
                return new JiraApiError(List.of(body), Map.of(), status);
            } catch (Exception e) {
                return new JiraApiError(List.of(body), Map.of(), status);
            }
        }
        return new JiraApiError(List.of(body), Map.of(), status);
    }

    /**
     * Parses {@code Retry-After}: delta-seconds or HTTP-date.
     * Atlassian asks to wait at least the header value, 1 second when absent.
     */
    public static Optional<Duration> parseRetryAfter(String header) {
        if (header == null || header.isBlank()) {
            return Optional.empty();
        }
        String value = header.trim();
        try {
            return Optional.of(Duration.ofSeconds(Math.max(Long.parseLong(value), 0)));
        } catch (NumberFormatException ignored) {
            // fall through to the HTTP-date form
        }
        try {
            ZonedDateTime when = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME);
            return Optional.of(Duration.between(Instant.now(), when.toInstant())
                                       .abs());
        } catch (DateTimeParseException ignored) {
            return Optional.empty();
        }
    }

    private static Instant parseServerDate(String header) {
        if (header == null || header.isBlank()) {
            return null;
        }
        try {
            return ZonedDateTime.parse(header, DateTimeFormatter.RFC_1123_DATE_TIME)
                                .toInstant();
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }
}
