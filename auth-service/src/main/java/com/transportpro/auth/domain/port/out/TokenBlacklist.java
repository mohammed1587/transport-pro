package com.transportpro.auth.domain.port.out;

public interface TokenBlacklist {
    void blacklist(String token, long expirySeconds);
    boolean isBlacklisted(String token);
}
