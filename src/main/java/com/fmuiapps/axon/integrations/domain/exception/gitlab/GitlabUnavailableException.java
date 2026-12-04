package com.fmuiapps.axon.integrations.domain.exception.gitlab;

import jakarta.ws.rs.ProcessingException;

public class GitlabUnavailableException extends RuntimeException {
    public GitlabUnavailableException(String message) {
        super(message);
    }

    public GitlabUnavailableException(String message, ProcessingException e) {
        super(message, e);
    }
}
