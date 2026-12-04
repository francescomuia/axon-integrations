package com.fmuiapps.axon.integrations.domain.exception.gitlab;

public class GitlabProjectUnavailableException extends RuntimeException {
    public GitlabProjectUnavailableException(String message) {
        super(message);
    }
}
