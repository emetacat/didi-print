package com.didiprint.config;

import com.didiprint.service.session.AdminSessionManager;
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
 * Maps admin session tokens to the legacy {@code jwtClaims} attribute consumed by controllers.
 */
@Component
public class AdminSessionFilter extends OncePerRequestFilter {

    private final AdminSessionManager sessionManager;

    public AdminSessionFilter(AdminSessionManager sessionManager) {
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
                    sessionManager.resolveAdminId(token).ifPresent(adminId -> {
                        Map<String, Object> claims = new HashMap<>();
                        claims.put("role", "admin");
                        claims.put("id", adminId);
                        request.setAttribute("jwtClaims", claims);
                        request.setAttribute("adminId", adminId);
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

