package com.fmuiapps.axon.integrations.domain.exception.gitlab;

public class GitlabAccessException extends RuntimeException {
    public GitlabAccessException(String message) {
        super(message);
    }
}
