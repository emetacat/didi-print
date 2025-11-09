package com.didiprint.config;

import com.didiprint.service.session.OwnerSessionManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Simple filter that bridges owner session tokens into the same {@code jwtClaims}
 * request attribute consumed by legacy controllers. This keeps printer / order
 * APIs working for owners without introducing Spring Security just yet.
 */
@Component
public class OwnerSessionFilter extends OncePerRequestFilter {

    private final OwnerSessionManager sessionManager;

    public OwnerSessionFilter(OwnerSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        try {
            if (request.getAttribute("jwtClaims") == null) {
                String token = resolveToken(request);
                if (token != null) {
                    sessionManager.resolveOwnerId(token).ifPresent(ownerId -> {
                        Map<String, Object> claims = new HashMap<>();
                        claims.put("role", "owner");
                        claims.put("id", ownerId);
                        request.setAttribute("jwtClaims", claims);
                        request.setAttribute("ownerId", ownerId);
                    });
                }
            }
        } finally {
            filterChain.doFilter(request, response);
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || header.isBlank()) {
            return null;
        }
        String value = header.trim();
        if (value.toLowerCase(Locale.ROOT).startsWith("bearer ")) {
            return value.substring(7);
        }
        return value;
    }
}
