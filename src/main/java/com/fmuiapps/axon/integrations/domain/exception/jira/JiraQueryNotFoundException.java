package com.fmuiapps.axon.integrations.domain.exception.jira;

public class JiraQueryNotFoundException extends RuntimeException {

  public JiraQueryNotFoundException(String errore) {
    super(errore);
  }
}
