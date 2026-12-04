package com.fmuiapps.axon.integrations.domain.exception.gitlab;

public class GitlabRateLimitException extends RuntimeException {
    public GitlabRateLimitException(String message) {
        super(message);
    }
}
