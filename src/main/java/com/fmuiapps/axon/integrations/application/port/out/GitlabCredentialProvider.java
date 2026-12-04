package com.fmuiapps.axon.integrations.application.port.out;

public interface GitlabCredentialProvider {

    /**
     * Recupera il token GitLab associato al subject.
     */
    String getAccessToken(String userSubject);
}
