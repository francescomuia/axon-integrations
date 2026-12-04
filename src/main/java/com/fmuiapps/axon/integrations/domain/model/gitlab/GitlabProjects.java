package com.fmuiapps.axon.integrations.domain.model.gitlab;

import java.util.List;

public record GitlabProjects(List<Project> projects, Integer nextPage, Integer totalPages) {
}
