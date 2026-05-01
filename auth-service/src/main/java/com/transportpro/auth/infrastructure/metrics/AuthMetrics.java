package com.transportpro.auth.infrastructure.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class AuthMetrics {

    private final Counter loginSuccess;
    private final Counter loginFailure;
    private final Counter userCreated;
    private final Counter userBlocked;
    private final Counter tokenRefreshed;

    public AuthMetrics(MeterRegistry registry) {
        loginSuccess   = Counter.builder("auth.login.success").description("Connexions réussies").register(registry);
        loginFailure   = Counter.builder("auth.login.failure").description("Connexions échouées").register(registry);
        userCreated    = Counter.builder("auth.user.created").description("Utilisateurs créés").register(registry);
        userBlocked    = Counter.builder("auth.user.blocked").description("Utilisateurs bloqués").register(registry);
        tokenRefreshed = Counter.builder("auth.token.refreshed").description("Tokens renouvelés").register(registry);
    }

    public void incrementLoginSuccess()   { loginSuccess.increment(); }
    public void incrementLoginFailure()   { loginFailure.increment(); }
    public void incrementUserCreated()    { userCreated.increment(); }
    public void incrementUserBlocked()    { userBlocked.increment(); }
    public void incrementTokenRefreshed() { tokenRefreshed.increment(); }
}
