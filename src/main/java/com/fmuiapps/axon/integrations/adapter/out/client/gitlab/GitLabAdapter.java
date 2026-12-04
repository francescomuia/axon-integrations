package com.fmuiapps.axon.integrations.adapter.out.client.gitlab;

import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabProjectDto;
import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabTagDto;
import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.resource.GitlabResource;
import com.fmuiapps.axon.integrations.application.port.out.GitlabPort;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Project;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Tag;
import jakarta.enterprise.context.Dependent;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;

@Dependent
public class GitLabAdapter implements GitlabPort {

    private final GitlabResource gitlabResource;

    public GitLabAdapter(@RestClient GitlabResource gitlabResource) {

        this.gitlabResource = gitlabResource;
    }

    @Override
    public Project getProject(String projectRef) {
        GitLabProjectDto project = gitlabResource.project(projectRef);
        return GitLabProjectMapper.toDomain(project);
    }

    @Override
    public List<Project> getProjects() {
        List<GitLabProjectDto> projects = gitlabResource.projects();
        return projects.stream()
                       .map(GitLabProjectMapper::toDomain)
                       .toList();
    }

    @Override
    public List<Tag> getTags(String projectRef) {
        List<GitLabTagDto> tags = gitlabResource.tags(projectRef);
        return tags.stream()
                   .map(GitLabTagMapper::toDomain)
                   .toList();
    }
}
