package com.fmuiapps.axon.integrations.adapter.out.client.gitlab;

import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabProjectDto;
import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabTagDto;
import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.Paging;
import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.resource.GitlabResource;
import com.fmuiapps.axon.integrations.application.port.out.GitlabCredentialProvider;
import com.fmuiapps.axon.integrations.application.port.out.GitlabPort;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabAccessContext;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabProjects;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabTags;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Project;
import jakarta.enterprise.context.Dependent;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.RestResponse;

import java.util.List;

@Dependent
public class GitLabAdapter implements GitlabPort {

    private final GitlabResource gitlabResource;
    private final String token = "Bearer";
    private final GitlabCredentialProvider credentialProvider;

    public GitLabAdapter(@RestClient GitlabResource gitlabResource, GitlabCredentialProvider credentialProvider) {

        this.gitlabResource = gitlabResource;
        this.credentialProvider = credentialProvider;
    }

    @Override
    public Project getProject(GitlabAccessContext accessContext, String projectRef) {
        String token = this.token(accessContext.userSubject());
        GitLabProjectDto project = gitlabResource.project(token, projectRef);
        return GitLabProjectMapper.toDomain(project);
    }

    @Override
    public GitlabProjects getProjects(GitlabAccessContext accessContext, int page, int perPage) {
        String token = this.token(accessContext.userSubject());
        RestResponse<List<GitLabProjectDto>> response = gitlabResource.projects(token, page, perPage);
        List<GitLabProjectDto> projects = response.getEntity();
        Paging paging = extract(response);

        return new GitlabProjects(projects.stream()
                                          .map(GitLabProjectMapper::toDomain)
                                          .toList(), paging.nextPage(), paging.totalPage());
    }

    @Override
    public GitlabTags getTags(GitlabAccessContext accessContext, String projectRef, int page, int perPage) {
        String token = this.token(accessContext.userSubject());
        RestResponse<List<GitLabTagDto>> response = gitlabResource.tags(token, projectRef, page, perPage);
        List<GitLabTagDto> tags = response.getEntity();
        Paging paging = this.extract(response);
        return new GitlabTags(tags.stream()
                                  .map(GitLabTagMapper::toDomain)
                                  .toList(), paging.nextPage(), paging.totalPage());
    }

    private Paging extract(RestResponse<?> response) {
        String nextPageStr = response.getHeaderString("X-Next-Page");
        String totalPageStr = response.getHeaderString("x-total-pages");
        Integer nextPage = (nextPageStr != null && !nextPageStr.isBlank())
            ? Integer.parseInt(nextPageStr)
            : null;
        Integer totalPage = (totalPageStr != null && !totalPageStr.isBlank())
            ? Integer.parseInt(totalPageStr)
            : null;
        return new Paging(nextPage, totalPage);
    }

    private String token(String userSubject) {
        return String.format("%s %s", token, this.credentialProvider.getAccessToken(userSubject));
    }
}
