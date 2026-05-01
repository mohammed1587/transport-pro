package com.transportpro.auth.domain.model;

import com.transportpro.auth.domain.event.TokenRevokedEvent;
import com.transportpro.auth.domain.valueobject.TokenValue;
import com.transportpro.auth.domain.valueobject.UserId;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * AGGREGATE ROOT — RefreshToken
 */
public class RefreshToken extends AggregateRoot {

    private static final int EXPIRY_DAYS = 7;

    private UUID       id;
    private UserId     userId;
    private TokenValue tokenValue;
    private Instant    expiresAt;
    private boolean    revoked;
    private Instant    createdAt;
    private Instant    revokedAt;

    private RefreshToken() {}

    public static RefreshToken create(UserId userId) {
        var token        = new RefreshToken();
        token.id         = UUID.randomUUID();
        token.userId     = userId;
        token.tokenValue = TokenValue.generate();
        token.expiresAt  = Instant.now().plus(EXPIRY_DAYS, ChronoUnit.DAYS);
        token.revoked    = false;
        token.createdAt  = Instant.now();
        return token;
    }

    public static RefreshToken reconstitute(
            UUID id, UserId userId, TokenValue tokenValue,
            Instant expiresAt, boolean revoked,
            Instant createdAt, Instant revokedAt
    ) {
        var token        = new RefreshToken();
        token.id         = id;
        token.userId     = userId;
        token.tokenValue = tokenValue;
        token.expiresAt  = expiresAt;
        token.revoked    = revoked;
        token.createdAt  = createdAt;
        token.revokedAt  = revokedAt;
        return token;
    }

    public void revoke() {
        this.revoked   = true;
        this.revokedAt = Instant.now();
        registerEvent(new TokenRevokedEvent(this.id, this.userId));
    }

    public boolean isValid()   { return !revoked && Instant.now().isBefore(expiresAt); }
    public boolean isExpired() { return Instant.now().isAfter(expiresAt); }
    public boolean isRevoked() { return revoked; }

    public UUID       getId()         { return id; }
    public UserId     getUserId()     { return userId; }
    public TokenValue getTokenValue() { return tokenValue; }
    public Instant    getExpiresAt()  { return expiresAt; }
    public Instant    getCreatedAt()  { return createdAt; }
    public Instant    getRevokedAt()  { return revokedAt; }
}
