package com.fmuiapps.axon.integrations.application.port.out;

import com.fmuiapps.axon.integrations.domain.exception.jira.JiraAccessException;
import com.fmuiapps.axon.integrations.domain.exception.jira.JiraProjectUnavailableException;
import com.fmuiapps.axon.integrations.domain.exception.jira.JiraQueryException;
import com.fmuiapps.axon.integrations.domain.exception.jira.JiraUnavailableException;
import com.fmuiapps.axon.integrations.domain.model.jira.IncidentPage;
import com.fmuiapps.axon.integrations.domain.model.jira.JiraAccessContext;
import com.fmuiapps.axon.integrations.domain.model.jira.JiraSearchRequest;
import com.fmuiapps.axon.integrations.domain.model.jira.JqlValidationResult;

public interface JiraPort {
    /**
     * @throws JiraProjectUnavailableException se il progetto non è disponibile
     * @throws JiraAccessException             se l'accesso viene rifiutato
     * @throws JiraUnavailableException        se Jira non è raggiungibile
     */
    JqlValidationResult validateJql(String query, JiraAccessContext.Technical accessContext);

    /**
     * Cerca incident usando la JQL e il contesto di accesso indicati.
     *
     * @throws JiraAccessException      se l'accesso viene rifiutato
     * @throws JiraUnavailableException se Jira non è disponibile
     * @throws JiraQueryException       se Jira rifiuta la JQL
     */
    IncidentPage search(JiraSearchRequest request);
}
