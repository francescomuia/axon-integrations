package com.fmuiapps.axon.integrations.adapter.out.client.gitlab;

import com.fmuiapps.axon.integrations.adapter.out.client.gitlab.dto.GitLabTagDto;
import com.fmuiapps.axon.integrations.domain.model.gitlab.CommitSummary;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Tag;

import java.net.URI;
import java.util.Collections;
import java.util.List;

public class GitLabTagMapper {

    public static List<Tag> toDomainList(List<GitLabTagDto> dtos) {
        if (dtos == null) return Collections.emptyList();
        return dtos.stream()
                .map(GitLabTagMapper::toDomain)
                .toList();
    }

    public static Tag toDomain(GitLabTagDto dto) {
        if (dto == null) return null;

        CommitSummary commitSummary = null;
        if (dto.commit() != null) {
            var c = dto.commit();
            commitSummary = new CommitSummary(
                c.id(),
                c.shortId(),
                c.title(),
                c.authorName(),
                c.authorEmail(),
                c.authoredDate(),
                c.webUrl() != null ? URI.create(c.webUrl()) : null
            );
        }

        return new Tag(
            dto.name(),
            dto.message(),
            dto.target(),
            dto.isProtected(),
            dto.createdAt(),
            commitSummary
        );
    }
}
