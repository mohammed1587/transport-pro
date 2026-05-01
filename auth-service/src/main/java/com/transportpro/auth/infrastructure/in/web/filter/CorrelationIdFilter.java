package com.transportpro.auth.infrastructure.in.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.UUID;

@Component
@Order(1)
public class CorrelationIdFilter extends HttpFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String CORRELATION_ID_MDC    = "correlationId";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        var correlationId = req.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank())
            correlationId = UUID.randomUUID().toString();

        MDC.put(CORRELATION_ID_MDC, correlationId);
        res.setHeader(CORRELATION_ID_HEADER, correlationId);

        try { chain.doFilter(req, res); }
        finally { MDC.remove(CORRELATION_ID_MDC); }
    }
}
