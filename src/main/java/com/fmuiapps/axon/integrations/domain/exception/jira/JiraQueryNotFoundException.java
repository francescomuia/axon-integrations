package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

/** 404 - resource not found (site URL wrong, API path not available on this deployment). */
public class JiraQueryNotFoundException extends RuntimeException {

    public JiraQueryNotFoundException(String errore) {
        super(errore);
    }
}
