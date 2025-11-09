package com.didiprint.config;

import com.didiprint.service.session.UserSessionManager;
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

@Component
public class UserSessionFilter extends OncePerRequestFilter {

    private final UserSessionManager sessionManager;

    public UserSessionFilter(UserSessionManager sessionManager) {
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
                    sessionManager.resolveUserId(token).ifPresent(userId -> {
                        Map<String, Object> claims = new HashMap<>();
                        claims.put("role", "user");
                        claims.put("id", userId);
                        request.setAttribute("jwtClaims", claims);
                        request.setAttribute("userId", userId);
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
