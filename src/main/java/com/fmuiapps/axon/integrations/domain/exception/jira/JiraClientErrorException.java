package com.fmuiapps.axon.integrations.domain.exception.jira;

import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraApiError;

/**
 * Any other 4xx not explicitly mapped (405, 409, 415, ...).
 * See {@link #status()} and {@link #messages()}.
 */
public class JiraClientErrorException extends JiraApiException {

    public JiraClientErrorException(int status, JiraApiError error, String rawBody) {
        super(status, error, rawBody, null, null);
    }
}
