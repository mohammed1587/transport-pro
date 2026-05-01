package com.transportpro.auth.infrastructure.scheduler;

import com.transportpro.auth.domain.port.out.TokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TokenCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(TokenCleanupScheduler.class);
    private final TokenRepository tokenRepository;

    public TokenCleanupScheduler(TokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    // Tous les jours à 2h du matin
    @Scheduled(cron = "0 0 2 * * *")
    public void cleanup() {
        log.info("Nettoyage des tokens expirés...");
        tokenRepository.deleteExpiredTokens();
        log.info("Nettoyage terminé");
    }
}
