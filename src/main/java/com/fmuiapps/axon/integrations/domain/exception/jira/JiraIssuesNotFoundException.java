package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

/** 404 - resource not found (site URL wrong, API path not available on this deployment). */
public class JiraIssuesNotFoundException extends JiraApiException {

    public JiraIssuesNotFoundException(JiraApiError error, String rawBody) {
        super(404, error, rawBody, null, null);
    }
}
