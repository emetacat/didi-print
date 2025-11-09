package com.didiprint.service.session;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class AdminSessionManager {

    private static final Duration DEFAULT_TTL = Duration.ofHours(12);

    private final Map<String, AdminSession> sessions = new ConcurrentHashMap<>();

    public String createSession(Long adminId) {
        String token = UUID.randomUUID().toString();
        AdminSession session = new AdminSession(adminId, Instant.now().plus(DEFAULT_TTL));
        sessions.put(token, session);
        return token;
    }

    public Optional<Long> resolveAdminId(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        AdminSession session = sessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (session.expired()) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(session.adminId());
    }

    public void invalidate(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    private record AdminSession(Long adminId, Instant expiresAt) {
        boolean expired() {
            return expiresAt.isBefore(Instant.now());
        }
    }
}

