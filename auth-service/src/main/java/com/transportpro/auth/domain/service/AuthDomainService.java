package com.transportpro.auth.domain.service;

import com.transportpro.auth.domain.exception.*;
import com.transportpro.auth.domain.model.RefreshToken;
import com.transportpro.auth.domain.model.User;
import com.transportpro.auth.domain.port.out.*;
import com.transportpro.auth.domain.valueobject.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * DOMAIN SERVICE — AuthDomainService
 *
 * Orchestre la logique métier d'authentification.
 * Dépend uniquement des interfaces (ports) — jamais des implémentations.
 */
@Service
public class AuthDomainService {

    private final UserRepository  userRepository;
    private final TokenRepository tokenRepository;
    private final EventPublisher  eventPublisher;
    private final TokenBlacklist  tokenBlacklist;
    private final PasswordHistory passwordHistory;

    public AuthDomainService(
            UserRepository  userRepository,
            TokenRepository tokenRepository,
            EventPublisher  eventPublisher,
            TokenBlacklist  tokenBlacklist,
            PasswordHistory passwordHistory
    ) {
        this.userRepository  = userRepository;
        this.tokenRepository = tokenRepository;
        this.eventPublisher  = eventPublisher;
        this.tokenBlacklist  = tokenBlacklist;
        this.passwordHistory = passwordHistory;
    }

    // ══════════════════════════════════════════════════════
    // AUTHENTIFICATION
    // ══════════════════════════════════════════════════════

    @Transactional
    public AuthResult authenticate(Email email, String plainPassword) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));

        if (user.isDeleted())  throw new UserDeletedException();
        if (user.isBlocked())  throw new UserBlockedException(email);
        if (!user.canLogin())  throw new UserBlockedException(email);

        if (!user.passwordMatches(plainPassword)) {
            user.recordFailedLogin();
            userRepository.save(user);
            publishAndClear(user);
            throw new InvalidCredentialsException();
        }

        user.recordSuccessfulLogin();
        var saved        = userRepository.save(user);
        var refreshToken = RefreshToken.create(saved.getId());
        tokenRepository.save(refreshToken);

        publishAndClear(saved);

        return new AuthResult(saved, refreshToken);
    }

    // ══════════════════════════════════════════════════════
    // CRÉATION UTILISATEUR
    // ══════════════════════════════════════════════════════

    @Transactional
    public User createUser(Email email, String plainPassword, Role role, UserId createdBy) {
        if (userRepository.existsByEmail(email))
            throw new EmailAlreadyExistsException(email);

        // Vérifier historique mots de passe (0 historique à la création)
        var password = Password.fromPlainText(plainPassword);
        var user     = User.create(email, password, role, createdBy);
        var saved    = userRepository.save(user);

        // Sauvegarder dans l'historique
        passwordHistory.save(saved.getId(), password.hashedValue());

        publishAndClear(saved);
        return saved;
    }

    // ══════════════════════════════════════════════════════
    // REFRESH TOKEN
    // ══════════════════════════════════════════════════════

    @Transactional
    public AuthResult refreshToken(TokenValue tokenValue) {
        // Vérifier blacklist
        if (tokenBlacklist.isBlacklisted(tokenValue.value()))
            throw new InvalidTokenException("Token révoqué");

        var existing = tokenRepository.findByTokenValue(tokenValue)
                .orElseThrow(() -> new InvalidTokenException("Token introuvable"));

        if (!existing.isValid()) throw new TokenExpiredException();

        var user = userRepository.findById(existing.getUserId())
                .orElseThrow(() -> new UserNotFoundException(existing.getUserId()));

        if (!user.canLogin()) throw new UserBlockedException(user.getEmail());

        // Révoquer l'ancien + créer le nouveau
        existing.revoke();
        tokenRepository.save(existing);
        publishAndClear(existing);

        // Blacklister l'ancien token
        tokenBlacklist.blacklist(tokenValue.value(), 7 * 24 * 3600L);

        var newToken = RefreshToken.create(user.getId());
        tokenRepository.save(newToken);

        return new AuthResult(user, newToken);
    }

    // ══════════════════════════════════════════════════════
    // LOGOUT
    // ══════════════════════════════════════════════════════

    @Transactional
    public void logout(TokenValue tokenValue) {
        tokenRepository.findByTokenValue(tokenValue).ifPresent(token -> {
            token.revoke();
            tokenRepository.save(token);
            tokenBlacklist.blacklist(tokenValue.value(), 7 * 24 * 3600L);
            publishAndClear(token);
        });
    }

    // ══════════════════════════════════════════════════════
    // BLOCAGE / ACTIVATION
    // ══════════════════════════════════════════════════════

    @Transactional
    public void blockUser(UserId userId, UserId blockedBy) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.block(blockedBy);
        tokenRepository.revokeAllByUserId(userId);
        var saved = userRepository.save(user);
        publishAndClear(saved);
    }

    @Transactional
    public void activateUser(UserId userId, UserId activatedBy) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.activate(activatedBy);
        userRepository.save(user);
    }

    // ══════════════════════════════════════════════════════
    // CHANGEMENT DE MOT DE PASSE
    // ══════════════════════════════════════════════════════

    @Transactional
    public void changePassword(UserId userId, String newPlainPassword, UserId changedBy) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        // Vérifier historique (5 derniers mots de passe)
        if (passwordHistory.wasPasswordUsed(userId, newPlainPassword, 5))
            throw new WeakPasswordException("Ce mot de passe a déjà été utilisé récemment");

        var newPassword = Password.fromPlainText(newPlainPassword);
        user.changePassword(newPassword, changedBy);
        var saved = userRepository.save(user);

        passwordHistory.save(userId, newPassword.hashedValue());
        tokenRepository.revokeAllByUserId(userId);
        publishAndClear(saved);
    }

    // ══════════════════════════════════════════════════════
    // SUPPRESSION (RGPD)
    // ══════════════════════════════════════════════════════

    @Transactional
    public void deleteUser(UserId userId, UserId deletedBy) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.softDelete(deletedBy);
        tokenRepository.revokeAllByUserId(userId);
        var saved = userRepository.save(user);
        publishAndClear(saved);
    }

    // ══════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════

    private void publishAndClear(User user) {
        if (user.hasDomainEvents()) {
            eventPublisher.publishAll(user.getDomainEvents());
            user.clearDomainEvents();
        }
    }

    private void publishAndClear(RefreshToken token) {
        if (token.hasDomainEvents()) {
            eventPublisher.publishAll(token.getDomainEvents());
            token.clearDomainEvents();
        }
    }

    public record AuthResult(User user, RefreshToken refreshToken) {}
}
