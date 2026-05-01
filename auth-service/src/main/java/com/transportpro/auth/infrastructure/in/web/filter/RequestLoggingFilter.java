package com.transportpro.auth.infrastructure.in.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@Order(3)
public class RequestLoggingFilter extends HttpFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(req, res);
        } finally {
            log.info("[{}] {} {} -> {} ({}ms)",
                    req.getHeader("X-Correlation-ID"),
                    req.getMethod(),
                    req.getRequestURI(),
                    res.getStatus(),
                    System.currentTimeMillis() - start);
        }
    }
}
