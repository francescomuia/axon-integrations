package com.fmuiapps.axon.integrations.adapter.out.client.gitlab;

import com.fmuiapps.axon.integrations.application.port.out.GitlabCredentialProvider;
import jakarta.enterprise.context.Dependent;

@Dependent
public class GitlabCredentialAdapter implements GitlabCredentialProvider {
    @Override
    public String getAccessToken(String userSubject) {
        return "TESTTOKEN";
    }
}
