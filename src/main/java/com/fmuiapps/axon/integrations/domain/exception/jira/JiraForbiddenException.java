package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

/**
 * 403 - authenticated but not allowed: missing <em>Browse projects</em> or issue-level security
 * permission, or the OAuth scope {@code read:jira-work} is missing.
 */
public class JiraForbiddenException extends JiraApiException {

    public JiraForbiddenException(JiraApiError error, String rawBody) {
        super(403, error, rawBody, null, null);
    }
}
