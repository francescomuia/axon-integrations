package com.fmuiapps.axon.integrations.adapter.out.client.gitlab;

import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabProjectDto;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Project;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Visibility;

import java.net.URI;

public class GitLabProjectMapper {

    public static Project toDomain(GitLabProjectDto dto) {
        return new Project(
            dto.id(),
            dto.name(),
            dto.pathWithNamespace(),
            dto.description(),
            dto.webUrl() != null ? URI.create(dto.webUrl()) : null,
            dto.sshUrl(),
            dto.httpUrl() != null ? URI.create(dto.httpUrl()) : null,
            Visibility.fromString(dto.visibility()),
            dto.archived(),
            dto.namespace() != null ? dto.namespace()
                                         .full_path() : null,
            dto.createdAt(),
            dto.lastActivityAt()
        );
    }
}
