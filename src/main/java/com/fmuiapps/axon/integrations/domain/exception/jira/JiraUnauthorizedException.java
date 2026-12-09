package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

/**
 * 401 - authentication credentials are incorrect or missing (wrong e-mail, revoked API token...).
 * Not retryable: fix the configuration.
 */
public class JiraUnauthorizedException extends JiraApiException {

    public JiraUnauthorizedException(JiraApiError error, String rawBody) {
        super(401, error, rawBody, null, null);
    }
}
