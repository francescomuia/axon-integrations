package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

/**
 * 400 - the search request is invalid (bad JQL, unbounded query, wrong parameter...).
 * The {@code jql} field error is usually in {@link #fieldErrors()}.
 */
public class JiraBadRequestException extends JiraApiException {

    public JiraBadRequestException(JiraApiError error, String rawBody) {
        super(400, error, rawBody, null, null);
    }
}
