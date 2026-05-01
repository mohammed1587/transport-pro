package com.transportpro.auth.infrastructure.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* com.transportpro.auth.application.usecase.*.*(..))")
    public Object logUseCases(ProceedingJoinPoint pjp) throws Throwable {
        var method = pjp.getSignature().toShortString();
        log.debug("→ {}", method);
        var start = System.currentTimeMillis();
        try {
            var result = pjp.proceed();
            log.debug("← {} ({}ms)", method, System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            log.warn("✗ {} failed: {}", method, e.getMessage());
            throw e;
        }
    }

    @Around("execution(* com.transportpro.auth.domain.service.*.*(..))")
    public Object logDomainServices(ProceedingJoinPoint pjp) throws Throwable {
        var method = pjp.getSignature().toShortString();
        log.debug("[Domain] → {}", method);
        try {
            return pjp.proceed();
        } catch (Exception e) {
            log.warn("[Domain] ✗ {} failed: {}", method, e.getMessage());
            throw e;
        }
    }
}
