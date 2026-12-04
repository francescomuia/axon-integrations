package com.fmuiapps.axon.integrations.adapter.out.client.interceptor;

import com.fmuiapps.axon.integrations.domain.exception.gitlab.GitlabUnavailableException;
import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.ws.rs.ProcessingException;

@NetworkErrorCatching
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class NetworkErrorInterceptor {
    @AroundInvoke
    public Object handleErrors(InvocationContext ctx) throws Exception {
        try {
            return ctx.proceed();
        } catch (ProcessingException e) {
            // ProcessingException include: ConnectTimeoutException, SocketTimeoutException, UnknownHostException, ecc.
            throw new GitlabUnavailableException("GitLab non è raggiungibile o la richiesta è andata in timeout", e);
        }
    }
}
