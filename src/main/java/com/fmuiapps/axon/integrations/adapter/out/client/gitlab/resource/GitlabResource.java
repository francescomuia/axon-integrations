package com.fmuiapps.axon.integrations.adapter.out.client.gitlab.resource;

import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabProjectDto;
import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabTagDto;
import com.fmuiapps.axon.integrations.adapter.out.client.interceptor.NetworkErrorCatching;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabAccessException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabProjectUnavailableException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabRateLimitException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabUnavailableException;
import io.quarkus.rest.client.reactive.ClientExceptionMapper;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestResponse;

import java.util.List;

@RegisterRestClient(configKey = "gitlab")
@NetworkErrorCatching
public interface GitlabResource {
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/api/v4/projects/{projectId}")
    GitLabProjectDto project(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization, @RestPath String projectId);

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/api/v4/projects")
    RestResponse<List<GitLabProjectDto>> projects(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                                                  @QueryParam("page") int page, @QueryParam("per_page") int perPage);


    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/api/v4/projects/{projectId}/repository/tags")
    RestResponse<List<GitLabTagDto>> tags(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                                          @RestPath String projectId, @QueryParam("page") int page,
                                          @QueryParam("per_page") int perPage);

    @ClientExceptionMapper
    static RuntimeException toException(Response response) {
        int status = response.getStatus();

        // 404: Progetto inesistente o non visibile
        if (status == 404) {
            return new GitlabProjectUnavailableException(
                "Progetto GitLab non trovato o non visibile per l'utente (HTTP 404)"
            );
        }

        // 401 o 403: Problemi di permessi/token
        if (status == 401 || status == 403) {
            return new GitlabAccessException(
                "Accesso non autorizzato o permessi insufficienti su GitLab (HTTP " + status + ")"
            );
        }
        if(status == 429) {
            return new GitlabRateLimitException("Raggiunto il rate limit(HTTP " + status + ")");
        }

        // 5xx: GitLab ha problemi interni
        if (status >= 500) {
            return new GitlabUnavailableException(
                "GitLab ha restituito un errore server interno (HTTP " + status + ")"
            );
        }

        return null; // Restituisce null per delegare la gestione di default agli altri codici
    }
}
