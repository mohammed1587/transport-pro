package com.transportpro.auth.infrastructure.out.persistence.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens", indexes = {
    @Index(name = "idx_tokens_value",  columnList = "tokenValue"),
    @Index(name = "idx_tokens_userid", columnList = "userId")
})
public class RefreshTokenJpaEntity {

    @Id @Column(columnDefinition = "uuid") UUID id;
    @Column(columnDefinition = "uuid", nullable = false) UUID userId;
    @Column(unique = true, nullable = false, length = 512) String tokenValue;
    @Column(nullable = false) Instant expiresAt;
    @Column(nullable = false) boolean revoked = false;
    @Column(nullable = false, updatable = false) Instant createdAt;
    Instant revokedAt;

    public UUID    getId()         { return id; }
    public void    setId(UUID id)  { this.id = id; }
    public UUID    getUserId()     { return userId; }
    public void    setUserId(UUID u){ this.userId = u; }
    public String  getTokenValue() { return tokenValue; }
    public void    setTokenValue(String t){ this.tokenValue = t; }
    public Instant getExpiresAt()  { return expiresAt; }
    public void    setExpiresAt(Instant e){ this.expiresAt = e; }
    public boolean isRevoked()     { return revoked; }
    public void    setRevoked(boolean r){ this.revoked = r; }
    public Instant getCreatedAt()  { return createdAt; }
    public void    setCreatedAt(Instant c){ this.createdAt = c; }
    public Instant getRevokedAt()  { return revokedAt; }
    public void    setRevokedAt(Instant r){ this.revokedAt = r; }
}
