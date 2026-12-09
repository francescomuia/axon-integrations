package com.fmuiapps.axon.integrations.adapter.out.client.jira.resource;

import com.fmuiapps.axon.integrations.adapter.out.client.interceptor.NetworkErrorCatching;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.JiraJqlParseResponseDto;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.SearchAndReconcileRequest;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.dto.SearchAndReconcileResultsDto;
import com.fmuiapps.axon.integrations.adapter.out.client.jira.resource.request.JqlQueriesRequest;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabAccessException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabProjectUnavailableException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabRateLimitException;
import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabUnavailableException;
import io.quarkus.rest.client.reactive.ClientExceptionMapper;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "jira")
@NetworkErrorCatching
public interface JiraResource {
    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/rest/api/3/jql/parse")
    JiraJqlParseResponseDto parse(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                                  @QueryParam("validation") String validation, JqlQueriesRequest request);

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/rest/api/3/search/jql")
    SearchAndReconcileResultsDto search(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization, SearchAndReconcileRequest request);



    @ClientExceptionMapper
    static RuntimeException toException(Response response, java.lang.reflect.Method method) {
        return JiraExceptionMappers.toException(response, method);
    }
}
