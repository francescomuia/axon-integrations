package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

/** 5xx returned by Jira: worth retrying with back-off. */
public class JiraServerErrorException extends JiraApiException {

    public JiraServerErrorException(int status, JiraApiError error, String rawBody) {
        super(status, error, rawBody, null, null);
    }
}
