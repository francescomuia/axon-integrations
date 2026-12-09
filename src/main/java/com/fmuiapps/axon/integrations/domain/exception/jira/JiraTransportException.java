package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Map;



/**
 * Failure that happens <em>before</em> any HTTP response exists: connection refused, DNS, TLS
 * handshake, read timeout. {@code @ClientExceptionMapper} cannot see these (there is no
 * {@code Response}), Quarkus surfaces them as
 * {@code jakarta.ws.rs.ProcessingException} / {@code io.smallrye.mutiny.TimeoutException}.
 *
 * <p>{@link #status()} is {@code 0}. Use {@link #from(Throwable)} to wrap a caught transport error:
 * <pre>
 * try {
 *     client.search(request);
 * } catch (JiraTransportException e) {      // after wrapping
 *     ...
 * } catch (ProcessingException e) {
 *     throw JiraTransportException.from(e);
 * }
 * </pre>
 */
public class JiraTransportException extends JiraApiException {

    private final String kind;

    public JiraTransportException(String kind, String message, Throwable cause) {
        super(0, new JiraApiError(List.of(message), Map.of(), 0), null, null, null, cause);
        this.kind = kind;
    }

    /** One of {@code timeout}, {@code connection refused}, {@code unknown host}, {@code I/O error}. */
    public String kind() {
        return kind;
    }

    /** Classifies and wraps a transport-level throwable. */
    public static JiraTransportException from(Throwable cause) {
        Throwable root = cause;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String kind;
        if (root instanceof SocketTimeoutException) {
            kind = "timeout";
        } else if (root instanceof ConnectException) {
            kind = "connection refused";
        } else if (root instanceof UnknownHostException) {
            kind = "unknown host";
        } else if (root instanceof IOException) {
            kind = "I/O error";
        } else {
            kind = root.getClass().getSimpleName();
        }
        return new JiraTransportException(kind, "Jira transport error (" + kind + "): " + root.getMessage(), cause);
    }
}
