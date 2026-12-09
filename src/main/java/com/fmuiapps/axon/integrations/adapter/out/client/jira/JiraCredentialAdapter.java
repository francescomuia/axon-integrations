package com.fmuiapps.axon.integrations.adapter.out.client.jira;

import com.fmuiapps.axon.integrations.application.port.out.JiraCredentialProvider;
import com.fmuiapps.axon.integrations.domain.model.jira.JiraAccessContext;
import jakarta.enterprise.context.Dependent;

@Dependent
public class JiraCredentialAdapter implements JiraCredentialProvider {
    @Override
    public String getAccessToken(JiraAccessContext jiraAccessContext) {
        return "TESTTOKEN";
    }
}
