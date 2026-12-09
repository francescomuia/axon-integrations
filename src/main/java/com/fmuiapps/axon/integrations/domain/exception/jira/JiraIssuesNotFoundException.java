package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

public class JiraIssuesNotFoundException extends RuntimeException {

    public JiraIssuesNotFoundException(String error) {
        super(error);
    }
}
