package com.fmuiapps.axon.integrations.adapter.out.client.jira.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Body of a Jira error response (schema {@code ErrorCollection}).
 *
 * <p>A typical 400 from the search resource looks like:
 * <pre>
 * {"errorMessages":["The search request is invalid"],
 *  "errors":{"jql":"The query is unbounded"}}
 * </pre>
 *
 * <p>Jira is not consistent here: some endpoints answer with {@code ErrorMessage}
 * ({@code {"message":"..."}}), some with a bare string/HTML page, and the {@code 401}/{@code 403} of
 * several resources are declared without a schema at all. {@link #(String)} normalises all of
 * these, so the exception mappers always expose something usable.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraApiError(

        /** Global error messages. */
        List<String> errorMessages,

        /** Per-parameter errors, e.g. {@code "jql" -> "The query is unbounded"}. */
        Map<String, String> errors,

        /** HTTP status echoed in the body by some schemas ({@code ErrorCollection.status}). */
        Integer status) {

    /** Safe, never-null view of {@code errorMessages}. */
    public List<String> messagesOrEmpty() {
        return errorMessages == null ? List.of() : errorMessages;
    }

    /** Safe, never-null view of {@code errors}. */
    public Map<String, String> errorsOrEmpty() {
        return errors == null ? Map.of() : errors;
    }

    /** All messages (global + per parameter) flattened, for logging/exceptions. */
    public List<String> allMessages() {
        List<String> all = new java.util.ArrayList<>(messagesOrEmpty());
        errorsOrEmpty().forEach((k, v) -> all.add(k + ": " + v));
        return all;
    }
}
