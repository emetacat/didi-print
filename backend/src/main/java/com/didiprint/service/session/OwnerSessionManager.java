package com.didiprint.service.session;

import java.time.Instant;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class OwnerSessionManager {

    private static final Duration DEFAULT_TTL = Duration.ofHours(12);

    private final Map<String, OwnerSession> sessions = new ConcurrentHashMap<>();

    public String createSession(Long ownerId) {
        String token = UUID.randomUUID().toString();
        OwnerSession session = new OwnerSession(ownerId, Instant.now().plus(DEFAULT_TTL));
        sessions.put(token, session);
        return token;
    }

    public Optional<Long> resolveOwnerId(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        OwnerSession session = sessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (session.expired()) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(session.ownerId());
    }

    public void invalidate(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    private record OwnerSession(Long ownerId, Instant expiresAt) {
        boolean expired() {
            return expiresAt.isBefore(Instant.now());
        }
    }
}
