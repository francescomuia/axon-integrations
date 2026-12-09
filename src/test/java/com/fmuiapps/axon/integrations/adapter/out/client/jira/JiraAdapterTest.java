package com.fmuiapps.axon.integrations.adapter.out.client.jira;

import com.fmuiapps.axon.integrations.application.port.out.JiraPort;
import com.fmuiapps.axon.integrations.domain.exception.jira.*;
import com.fmuiapps.axon.integrations.domain.model.jira.IncidentPage;
import com.fmuiapps.axon.integrations.domain.model.jira.JiraAccessContext;
import com.fmuiapps.axon.integrations.domain.model.jira.JiraSearchRequest;
import com.fmuiapps.axon.integrations.domain.model.jira.JqlValidationResult;
import com.github.tomakehurst.wiremock.client.WireMock;
import io.quarkiverse.wiremock.devservice.ConnectWireMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@ConnectWireMock
class JiraAdapterTest {

    @Inject
    JiraPort jiraPort;

    WireMock wiremock;

    @BeforeEach
    void resetWireMock() {
        wiremock.resetRequests();
    }

    @Test
    void validateJql_validQuery_returnsValidationResultAndSendsRequest() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/jql/parse"))
                .withQueryParam("validation", equalTo("strict"))
                .withHeader("Authorization", equalTo("Bearer TESTTOKEN"))
                .withRequestBody(matchingJsonPath("$.queries[0]", equalTo("project = AXON ORDER BY updated DESC")))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "queries": [
                                    {
                                      "query": "project = AXON ORDER BY updated DESC",
                                      "errors": [],
                                      "warnings": [],
                                      "structure": {}
                                    }
                                  ]
                                }
                                """)));

        JqlValidationResult result = jiraPort.validateJql(
                "project = AXON ORDER BY updated DESC",
                new JiraAccessContext.Technical("app-1"));

        assertNotNull(result);
        assertEquals("project = AXON ORDER BY updated DESC", result.query());
        assertTrue(result.isValid());
        assertFalse(result.hasErrors());
        assertFalse(result.hasWarnings());

        wiremock.verifyThat(1, postRequestedFor(urlPathEqualTo("/rest/api/3/jql/parse"))
                .withQueryParam("validation", equalTo("strict"))
                .withHeader("Authorization", equalTo("Bearer TESTTOKEN")));
    }

    @Test
    void validateJql_warningsOnly_returnsValidResultWithWarnings() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/jql/parse"))
                .withQueryParam("validation", equalTo("strict"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "queries": [
                                    {
                                      "query": "project = INVALID",
                                      "errors": [],
                                      "warnings": ["The value 'INVALID' does not exist for the field 'project'."],
                                      "structure": {}
                                    }
                                  ]
                                }
                                """)));

        JqlValidationResult result = jiraPort.validateJql(
                "project = INVALID",
                new JiraAccessContext.Technical("app-1"));

        assertNotNull(result);
        assertTrue(result.isValid());
        assertFalse(result.hasErrors());
        assertTrue(result.hasWarnings());
        assertEquals("The value 'INVALID' does not exist for the field 'project'.", result.warnings().getFirst());
    }

    @Test
    void validateJql_syntaxError_returnsInvalidResult() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/jql/parse"))
                .withQueryParam("validation", equalTo("strict"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "queries": [
                                    {
                                      "query": "invalid query",
                                      "errors": ["Error in the JQL Query: Expecting operator but got 'query'."],
                                      "warnings": []
                                    }
                                  ]
                                }
                                """)));

        JqlValidationResult result = jiraPort.validateJql(
                "invalid query",
                new JiraAccessContext.Technical("app-1"));

        assertNotNull(result);
        assertFalse(result.isValid());
        assertTrue(result.hasErrors());
        assertEquals("Error in the JQL Query: Expecting operator but got 'query'.", result.errors().getFirst());
    }

    @Test
    void validateJql_emptyQueries_throwsJiraNotFoundException() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/jql/parse"))
                .withQueryParam("validation", equalTo("strict"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "queries": []
                                }
                                """)));

        assertThrows(JiraQueryNotFoundException.class,
                () -> jiraPort.validateJql("project = AXON", new JiraAccessContext.Technical("app-1")));
    }

    @Test
    void validateJql_http400_throwsJiraBadRequestException() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/jql/parse"))
                .withQueryParam("validation", equalTo("strict"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"errorMessages\":[\"Bad request\"],\"errors\":{}}")));

        assertThrows(JiraBadRequestException.class,
                () -> jiraPort.validateJql("project = AXON", new JiraAccessContext.Technical("app-1")));
    }

    @Test
    void validateJql_http401_throwsJiraUnauthorizedException() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/jql/parse"))
                .withQueryParam("validation", equalTo("strict"))
                .willReturn(aResponse()
                        .withStatus(401)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"errorMessages\":[\"Unauthorized\"],\"errors\":{}}")));

        assertThrows(JiraUnauthorizedException.class,
                () -> jiraPort.validateJql("project = AXON", new JiraAccessContext.Technical("app-1")));
    }

    @Test
    void validateJql_http404_throwsJiraNotFoundException() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/jql/parse"))
                .withQueryParam("validation", equalTo("strict"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"errorMessages\":[\"Not found\"],\"errors\":{}}")));

        assertThrows(JiraNotFoundException.class,
                () -> jiraPort.validateJql("project = AXON", new JiraAccessContext.Technical("app-1")));
    }

    @Test
    void validateJql_http500_throwsJiraServerErrorException() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/jql/parse"))
                .withQueryParam("validation", equalTo("strict"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"errorMessages\":[\"Internal error\"],\"errors\":{}}")));

        assertThrows(JiraServerErrorException.class,
                () -> jiraPort.validateJql("project = AXON", new JiraAccessContext.Technical("app-1")));
    }

    @Test
    void search_mapsIssuesAndSendsRequestedFields() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/search/jql"))
                .withHeader("Authorization", equalTo("Bearer TESTTOKEN"))
                .withRequestBody(matchingJsonPath("$.jql", equalTo("project = AXON ORDER BY updated DESC")))
                .withRequestBody(matchingJsonPath("$.maxResults", equalTo("50")))
                .withRequestBody(matchingJsonPath("$.fields[0]", equalTo("summary")))
                .withRequestBody(matchingJsonPath("$.fields[1]", equalTo("status")))
                .withRequestBody(matchingJsonPath("$.fields[2]", equalTo("updated")))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "isLast": false,
                                  "nextPageToken": "token-page-2",
                                  "issues": [
                                    {
                                      "id": "10001",
                                      "key": "AXON-1",
                                      "self": "https://jira.example.invalid/rest/api/3/issue/10001",
                                      "fields": {
                                        "summary": "Incidente di prova",
                                        "status": { "name": "Open" },
                                        "updated": "2026-12-01T10:00:00.000+0000"
                                      }
                                    }
                                  ]
                                }
                                """)));

        IncidentPage page = jiraPort.search(new JiraSearchRequest(
                "project = AXON ORDER BY updated DESC",
                new JiraAccessContext.Technical("app-1"),
                null,
                50));

        assertEquals("token-page-2", page.nextPageToken());
        assertEquals(1, page.incidents().size());
        assertEquals("AXON-1", page.incidents().getFirst().issueKey());
        assertEquals("Incidente di prova", page.incidents().getFirst().summary());
        assertEquals("Open", page.incidents().getFirst().status());
        assertEquals(Instant.parse("2026-12-01T10:00:00Z"), page.incidents().getFirst().updatedAt());

        wiremock.verifyThat(1, postRequestedFor(urlPathEqualTo("/rest/api/3/search/jql"))
                .withHeader("Authorization", equalTo("Bearer TESTTOKEN")));
    }

    @Test
    void search_sendsNextPageTokenAndMapsLastPage() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/search/jql"))
                .withRequestBody(matchingJsonPath("$.jql", equalTo("project = AXON")))
                .withRequestBody(matchingJsonPath("$.nextPageToken", equalTo("token-next")))
                .withRequestBody(matchingJsonPath("$.maxResults", equalTo("25")))
                .withRequestBody(matchingJsonPath("$.fields[0]", equalTo("summary")))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "isLast": true,
                                  "issues": [
                                    {
                                      "id": "10002",
                                      "key": "AXON-2",
                                      "self": "https://jira.example.invalid/rest/api/3/issue/10002",
                                      "fields": {
                                        "summary": "Seconda pagina",
                                        "status": { "name": "Done" },
                                        "updated": "2026-12-02T11:00:00.000+0000"
                                      }
                                    }
                                  ]
                                }
                                """)));

        IncidentPage page = jiraPort.search(new JiraSearchRequest(
                "project = AXON",
                new JiraAccessContext.Technical("app-1"),
                "token-next",
                25));

        assertNull(page.nextPageToken());
        assertEquals(1, page.incidents().size());
        assertEquals("AXON-2", page.incidents().getFirst().issueKey());
        assertEquals("Done", page.incidents().getFirst().status());

        wiremock.verifyThat(1, postRequestedFor(urlPathEqualTo("/rest/api/3/search/jql"))
                .withRequestBody(matchingJsonPath("$.nextPageToken", equalTo("token-next")))
                .withRequestBody(matchingJsonPath("$.maxResults", equalTo("25"))));
    }

    @Test
    void search_emptyIssues_returnsEmptyPage() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/search/jql"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "isLast": true,
                                  "issues": []
                                }
                                """)));

        IncidentPage page = jiraPort.search(new JiraSearchRequest(
                "project = EMPTY",
                new JiraAccessContext.Technical("app-1"),
                null,
                50));

        assertNull(page.nextPageToken());
        assertTrue(page.incidents().isEmpty());
    }

    @Test
    void search_missingIssues_throwsJiraNotFoundException() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/search/jql"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "isLast": true
                                }
                                """)));

        assertThrows(JiraIssuesNotFoundException.class,
                () -> jiraPort.search(new JiraSearchRequest("project = AXON", new JiraAccessContext.Technical("app-1"), null, 50)));
    }

    @Test
    void search_http400_throwsJiraBadRequestException() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/search/jql"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"errorMessages\":[\"The JQL query is invalid.\"],\"errors\":{}}")));

        assertThrows(JiraBadRequestException.class,
                () -> jiraPort.search(new JiraSearchRequest("bad jql", new JiraAccessContext.Technical("app-1"), null, 50)));
    }

    @Test
    void search_http401_throwsJiraUnauthorizedException() {
        wiremock.register(post(urlPathEqualTo("/rest/api/3/search/jql"))
                .willReturn(aResponse()
                        .withStatus(401)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"errorMessages\":[\"Unauthorized\"],\"errors\":{}}")));

        assertThrows(JiraUnauthorizedException.class,
                () -> jiraPort.search(new JiraSearchRequest("project = AXON", new JiraAccessContext.Technical("app-1"), null, 50)));
    }
}
