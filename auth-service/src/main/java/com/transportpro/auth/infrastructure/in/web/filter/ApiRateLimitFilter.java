package com.transportpro.auth.infrastructure.in.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
@Order(2)
public class ApiRateLimitFilter extends HttpFilter {

    private static final int MAX_REQUESTS = 100;
    private static final int WINDOW_SECONDS = 60;

    private final RedisTemplate<String, Object> redisTemplate;

    public ApiRateLimitFilter(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        var ip  = getClientIp(req);
        var key = "rate_limit:" + ip;

        var ops   = redisTemplate.opsForValue();
        var count = ops.increment(key);

        if (count == 1) redisTemplate.expire(key, Duration.ofSeconds(WINDOW_SECONDS));

        if (count != null && count > MAX_REQUESTS) {
            res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            res.getWriter().write("{\"error\":\"Too many requests\",\"retryAfter\":60}");
            return;
        }

        chain.doFilter(req, res);
    }

    private String getClientIp(HttpServletRequest req) {
        var forwarded = req.getHeader("X-Forwarded-For");
        return (forwarded != null) ? forwarded.split(",")[0].trim() : req.getRemoteAddr();
    }
}
