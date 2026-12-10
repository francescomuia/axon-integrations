package com.fmuiapps.axon.integrations.adapter.out.client.gitlab;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fmuiapps.axon.integrations.application.port.out.GitlabPort;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabAccessException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabProjectUnavailableException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabRateLimitException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabUnavailableException;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabAccessContext;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabProjects;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabTags;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Project;
import com.github.tomakehurst.wiremock.client.WireMock;
import io.quarkiverse.wiremock.devservice.ConnectWireMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@ConnectWireMock
class GitLabAdapterTest {

  @Inject GitlabPort gitlabPort;

  WireMock wireMock;

  private final GitlabAccessContext accessContext = new GitlabAccessContext("user-1");

  @BeforeEach
  void resetRequests() {
    // Keep file-based stubs loaded by dev service; reset only captured requests.
    wireMock.resetRequests();
  }

  @Test
  void getProject_existingProject_returnsFixtureAndSendsBearerToken() {
    Project project = gitlabPort.getProject(accessContext, "42");

    assertEquals(42L, project.id());
    assertEquals("axon-catalog", project.name());
    assertEquals("axon/axon-catalog", project.fullPath());
    assertNotNull(project.webUrl());
    assertEquals("https://gitlab.example.invalid/axon/axon-catalog", project.webUrl().toString());

    wireMock.verifyThat(
        getRequestedFor(urlEqualTo("/api/v4/projects/42"))
            .withHeader("Authorization", equalTo("Bearer TESTTOKEN")));
  }

  @Test
  void getProject_namespaceReference_isEncodedOnce() {
    Project project = gitlabPort.getProject(accessContext, "axon/axon-catalog");

    assertEquals(42L, project.id());
    assertEquals("axon/axon-catalog", project.fullPath());

    // Must hit the encoded single path segment, not a double-encoded one.
    wireMock.verifyThat(
        getRequestedFor(urlEqualTo("/api/v4/projects/axon%2Faxon-catalog"))
            .withHeader("Authorization", equalTo("Bearer TESTTOKEN")));
    wireMock.verifyThat(0, getRequestedFor(urlEqualTo("/api/v4/projects/axon%252Faxon-catalog")));
  }

  @Test
  void getProjects_sendsPaginationAndMapsMetadata() {
    GitlabProjects result = gitlabPort.getProjects(accessContext, 1, 2);

    assertEquals(2, result.projects().size());
    assertEquals("axon-catalog", result.projects().get(0).name());
    assertEquals("axon-release", result.projects().get(1).name());
    // File-based fixture has no X-Next-Page/X-Total-Pages headers; adapter maps missing headers to
    // null.
    assertNull(result.nextPage());
    assertNull(result.totalPages());

    wireMock.verifyThat(
        getRequestedFor(urlPathEqualTo("/api/v4/projects"))
            .withQueryParam("page", equalTo("1"))
            .withQueryParam("per_page", equalTo("2"))
            .withHeader("Authorization", equalTo("Bearer TESTTOKEN")));
  }

  @Test
  void getTags_twoPages_returnsRequestedPageOnly() {
    GitlabTags firstPage = gitlabPort.getTags(accessContext, "42", 1, 20);

    assertEquals(2, firstPage.tags().size());
    assertEquals("v1.2.0", firstPage.tags().get(0).name());
    assertEquals("v1.1.0", firstPage.tags().get(1).name());
    assertEquals(Integer.valueOf(2), firstPage.nextPage());
    assertEquals(Integer.valueOf(2), firstPage.totalPage());

    GitlabTags secondPage = gitlabPort.getTags(accessContext, "42", 2, 20);

    assertEquals(1, secondPage.tags().size());
    assertEquals("v1.0.0", secondPage.tags().get(0).name());
    assertNull(secondPage.nextPage());
    assertEquals(Integer.valueOf(2), secondPage.totalPage());

    wireMock.verifyThat(
        getRequestedFor(urlPathEqualTo("/api/v4/projects/42/repository/tags"))
            .withQueryParam("page", equalTo("1"))
            .withQueryParam("per_page", equalTo("20")));
    wireMock.verifyThat(
        getRequestedFor(urlPathEqualTo("/api/v4/projects/42/repository/tags"))
            .withQueryParam("page", equalTo("2"))
            .withQueryParam("per_page", equalTo("20")));
  }

  @Test
  void getTags_emptyArray_returnsEmptyListNotError() {
    GitlabTags result = gitlabPort.getTags(accessContext, "43", 1, 20);

    assertNotNull(result.tags());
    assertTrue(result.tags().isEmpty());
    assertNull(result.nextPage());
    assertEquals(Integer.valueOf(1), result.totalPage());
  }

  @Test
  void getProject_http404_throwsProjectUnavailable() {
    wireMock.register(
        get(urlPathEqualTo("/api/v4/projects/999"))
            .willReturn(
                aResponse()
                    .withStatus(404)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"message\":\"404 Project Not Found\"}")));

    assertThrows(
        GitlabProjectUnavailableException.class, () -> gitlabPort.getProject(accessContext, "999"));
  }

  @Test
  void getProject_http401_throwsAccessException() {
    wireMock.register(
        get(urlPathEqualTo("/api/v4/projects/401"))
            .willReturn(
                aResponse()
                    .withStatus(401)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"message\":\"401 Unauthorized\"}")));

    assertThrows(GitlabAccessException.class, () -> gitlabPort.getProject(accessContext, "401"));
  }

  @Test
  void getProject_http403_throwsAccessException() {
    wireMock.register(
        get(urlPathEqualTo("/api/v4/projects/403"))
            .willReturn(
                aResponse()
                    .withStatus(403)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"message\":\"403 Forbidden\"}")));

    assertThrows(GitlabAccessException.class, () -> gitlabPort.getProject(accessContext, "403"));
  }

  @Test
  void getProject_http429_throwsRateLimitException() {
    wireMock.register(
        get(urlPathEqualTo("/api/v4/projects/429"))
            .willReturn(
                aResponse()
                    .withStatus(429)
                    .withHeader("Content-Type", "application/json")
                    .withHeader("Retry-After", "60")
                    .withBody("{\"message\":\"429 Too Many Requests\"}")));

    assertThrows(GitlabRateLimitException.class, () -> gitlabPort.getProject(accessContext, "429"));
  }

  @Test
  void getProject_http5xx_throwsUnavailableException() {
    wireMock.register(
        get(urlPathEqualTo("/api/v4/projects/500"))
            .willReturn(
                aResponse()
                    .withStatus(503)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"message\":\"503 Service Unavailable\"}")));

    assertThrows(
        GitlabUnavailableException.class, () -> gitlabPort.getProject(accessContext, "500"));
  }

  @Test
  void getTags_http404_throwsProjectUnavailable() {
    wireMock.register(
        get(urlPathEqualTo("/api/v4/projects/999/repository/tags"))
            .willReturn(
                aResponse()
                    .withStatus(404)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"message\":\"404 Project Not Found\"}")));

    assertThrows(
        GitlabProjectUnavailableException.class,
        () -> gitlabPort.getTags(accessContext, "999", 1, 20));
  }

  @Test
  void getProjects_http429_throwsRateLimitException() {
    wireMock.register(
        get(urlPathEqualTo("/api/v4/projects"))
            .withQueryParam("page", equalTo("99"))
            .withQueryParam("per_page", equalTo("20"))
            .willReturn(
                aResponse()
                    .withStatus(429)
                    .withHeader("Content-Type", "application/json")
                    .withHeader("Retry-After", "60")
                    .withBody("{\"message\":\"429 Too Many Requests\"}")));

    assertThrows(
        GitlabRateLimitException.class, () -> gitlabPort.getProjects(accessContext, 99, 20));
  }
}
