package com.fmuiapps.axon.integrations.adapter.out.client.gitlab.resource;

import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabProjectDto;
import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabTagDto;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestResponse;

import java.util.List;

@RegisterRestClient(configKey = "gitlab")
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
    @Path("/api/v4/projects/{projectId}/tags")
    RestResponse<List<GitLabTagDto>> tags(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                                          @RestPath String projectId, @QueryParam("page") int page,
                                          @QueryParam("per_page") int perPage);
}
