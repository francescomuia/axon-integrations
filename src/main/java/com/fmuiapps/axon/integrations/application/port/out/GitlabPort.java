package com.fmuiapps.axon.integrations.application.port.out;

import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabAccessException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabProjectUnavailableException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabUnavailableException;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabProjects;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabTags;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Project;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Tag;

import java.util.List;

public interface GitlabPort {
    /**
     * @throws GitlabProjectUnavailableException se il progetto non è disponibile
     * @throws GitlabAccessException se l'accesso viene rifiutato
     * @throws GitlabUnavailableException se GitLab non è raggiungibile
     */
    Project getProject(String projectRef);

    GitlabProjects getProjects(int page, int perPage);

    GitlabTags getTags(String projectRef,int page, int perPage);
}
