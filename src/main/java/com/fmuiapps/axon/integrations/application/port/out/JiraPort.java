package com.fmuiapps.axon.integrations.application.port.out;

import com.fmuiapps.axon.integrations.domain.model.jira.IncidentPage;
import com.fmuiapps.axon.integrations.domain.model.jira.JiraAccessContext;
import com.fmuiapps.axon.integrations.domain.model.jira.JiraSearchRequest;
import com.fmuiapps.axon.integrations.domain.model.jira.JqlValidationResult;

public interface JiraPort {
  /**
   * @throws com.fmuiapps.axon.integrations.domain.exception.jira.JiraNotFoundException se il
   *     progetto non è disponibile
   * @throws com.fmuiapps.axon.integrations.domain.exception.jira.JiraUnauthorizedException se
   *     l'accesso viene rifiutato
   * @throws com.fmuiapps.axon.integrations.domain.exception.jira.JiraTransportException se Jira non
   *     è raggiungibile
   */
  JqlValidationResult validateJql(String query, JiraAccessContext.Technical accessContext);

  /**
   * Cerca incident usando la JQL e il contesto di accesso indicati.
   *
   * @throws com.fmuiapps.axon.integrations.domain.exception.jira.JiraUnauthorizedException se
   *     l'accesso viene rifiutato
   * @throws com.fmuiapps.axon.integrations.domain.exception.jira.JiraTransportException se Jira non
   *     è disponibile
   * @throws com.fmuiapps.axon.integrations.domain.exception.jira.JiraBadRequestException se Jira
   *     rifiuta la JQL
   */
  IncidentPage search(JiraSearchRequest request);
}
