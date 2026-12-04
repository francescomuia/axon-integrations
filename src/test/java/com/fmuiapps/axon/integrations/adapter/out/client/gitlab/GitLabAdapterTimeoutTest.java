package com.fmuiapps.axon.integrations.adapter.out.client.gitlab;

import com.fmuiapps.axon.integrations.application.port.out.GitlabPort;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabUnavailableException;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabAccessContext;
import com.github.tomakehurst.wiremock.client.WireMock;
import io.quarkiverse.wiremock.devservice.ConnectWireMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

@QuarkusTest
@ConnectWireMock
@TestProfile(GitLabAdapterTimeoutTest.ShortTimeoutProfile.class)
class GitLabAdapterTimeoutTest {

    public static class ShortTimeoutProfile implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of(
                "quarkus.rest-client.gitlab.read-timeout", "500",
                "quarkus.rest-client.gitlab.connect-timeout", "500"
            );
        }
    }

    @Inject
    GitlabPort gitlabPort;

    WireMock wireMock;

    @BeforeEach
    void resetRequests() {
        wireMock.resetRequests();
    }

    @Test
    void getProject_timeout_mapsToUnavailableException() {
        wireMock.register(get(urlPathEqualTo("/api/v4/projects/slow"))
            .willReturn(aResponse()
                .withStatus(200)
                .withFixedDelay(2000)
                .withHeader("Content-Type", "application/json")
                .withBody("{}")));

        // ProcessingException (read timeout) must be mapped by NetworkErrorInterceptor.
        assertThrows(GitlabUnavailableException.class,
            () -> gitlabPort.getProject(new GitlabAccessContext("user-1"), "slow"));
    }
}
