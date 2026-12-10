package com.fmuiapps.axon.integrations.domain.exception.jira;

public class JiraIssuesNotFoundException extends RuntimeException {

  public JiraIssuesNotFoundException(String error) {
    super(error);
  }
}
