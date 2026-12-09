package com.fmuiapps.axon.integrations.application.port.out;

import com.fmuiapps.axon.integrations.domain.model.jira.JiraAccessContext;

public interface JiraCredentialProvider {

    /**
     * Recupera il token GitLab associato al subject.
     */
    String getAccessToken(JiraAccessContext jiraAccessContext);
}
