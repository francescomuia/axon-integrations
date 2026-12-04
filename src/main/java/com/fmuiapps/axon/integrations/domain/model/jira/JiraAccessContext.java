package com.fmuiapps.axon.integrations.domain.model.jira;

public sealed interface JiraAccessContext {

    record User(
        String macroApplicationId,
        String userSubject
    ) implements JiraAccessContext {}

    record Technical(
        String macroApplicationId
    ) implements JiraAccessContext {}
}
