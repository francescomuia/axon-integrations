package com.fmuiapps.axon.integrations.adapter.out.client.jira;

import com.fmuiapps.axon.integrations.application.port.out.JiraPort;
import com.fmuiapps.axon.integrations.domain.exception.jira.JiraTransportException;
import com.fmuiapps.axon.integrations.domain.model.jira.JiraAccessContext;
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
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

@QuarkusTest
@ConnectWireMock
@TestProfile(JiraAdapterTimeoutTest.TimeoutProfile.class)
class JiraAdapterTimeoutTest {

    @Inject
    JiraPort jiraPort;

    WireMock wiremock;

    @BeforeEach
    void resetWireMock() {
        wiremock.resetRequests();
    }

    @Test
    void validateJql_timeout_throwsJiraTransportException() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/jql/parse"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(2000)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"queries\":[]}")));

        assertThrows(JiraTransportException.class,
                () -> jiraPort.validateJql("project = AXON", new JiraAccessContext.Technical("app-1")));
    }

    public static class TimeoutProfile implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of(
                    "quarkus.rest-client.jira.connect-timeout", "500",
                    "quarkus.rest-client.jira.read-timeout", "500"
            );
        }
    }
}
