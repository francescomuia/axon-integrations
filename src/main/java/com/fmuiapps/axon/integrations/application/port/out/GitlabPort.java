package com.fmuiapps.axon.integrations.application.port.out;

import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabAccessException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabProjectUnavailableException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabRateLimitException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabUnavailableException;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabAccessContext;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabProjects;
import com.fmuiapps.axon.integrations.domain.model.gitlab.GitlabTags;
import com.fmuiapps.axon.integrations.domain.model.gitlab.Project;

public interface GitlabPort {
    /**
     * @throws GitlabProjectUnavailableException se il progetto non è disponibile
     * @throws GitlabAccessException             se l'accesso viene rifiutato
     * @throws GitlabUnavailableException        se GitLab non è raggiungibile
     * @throws GitlabRateLimitException          se si raggiunge il rate di chiamate
     */
    Project getProject(GitlabAccessContext accessContext, String projectRef);
    /**
     * @throws GitlabProjectUnavailableException se il progetto non è disponibile
     * @throws GitlabAccessException             se l'accesso viene rifiutato
     * @throws GitlabUnavailableException        se GitLab non è raggiungibile
     * @throws GitlabRateLimitException          se si raggiunge il rate di chiamate
     */
    GitlabProjects getProjects(GitlabAccessContext accessContext, int page, int perPage);
    /**
     * @throws GitlabProjectUnavailableException se il progetto non è disponibile
     * @throws GitlabAccessException             se l'accesso viene rifiutato
     * @throws GitlabUnavailableException        se GitLab non è raggiungibile
     * @throws GitlabRateLimitException          se si raggiunge il rate di chiamate
     */
    GitlabTags getTags(GitlabAccessContext accessContext, String projectRef, int page, int perPage);
}
