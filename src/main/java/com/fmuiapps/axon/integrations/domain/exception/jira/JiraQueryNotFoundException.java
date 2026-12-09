package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

public class JiraQueryNotFoundException extends RuntimeException {

    public JiraQueryNotFoundException(String errore) {
        super(errore);
    }
}
