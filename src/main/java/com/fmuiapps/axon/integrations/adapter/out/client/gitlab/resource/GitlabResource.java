package com.fmuiapps.axon.integrations.adapter.out.client.gitlab.resource;

import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabProjectDto;
import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabTagDto;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestPath;

import java.util.List;

@RegisterRestClient(configKey = "gitlab")
public interface GitlabResource {
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/api/v4/projects/{projectId}")
    GitLabProjectDto project(@RestPath String projectId);

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/api/v4/projects")
    List<GitLabProjectDto> projects();


    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/api/v4/projects/{projectId}/tags")
    List<GitLabTagDto> tags(@RestPath String projectId);
}
