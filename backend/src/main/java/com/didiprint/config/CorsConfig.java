package com.didiprint.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private static final List<String> LOCAL_DEV_ORIGINS = List.of(
            "http://localhost:5173",
            "http://localhost:5174",
            "http://127.0.0.1:5173",
            "http://127.0.0.1:5174"
    );

    @Value("${app.web.public-origin:}")
    private String publicOrigin;

    @Value("${app.web.admin-origin:}")
    private String adminOrigin;

    private List<String> split(String v) {
        if (v == null || v.isBlank()) {
            return List.of();
        }
        return Arrays.stream(v.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        List<String> configuredPublicOrigins = split(publicOrigin);
        List<String> configuredAdminOrigins = split(adminOrigin);

        List<String> publicOrigins = withLocalDevOrigins(configuredPublicOrigins);
        List<String> adminOrigins = withLocalDevOrigins(configuredAdminOrigins);

        // Admin auth endpoints: only allow admin origins
        if (!adminOrigins.isEmpty()) {
            String[] adminOriginArray = Objects.requireNonNull(adminOrigins.toArray(String[]::new));
            registry.addMapping("/api/v1/admin-auth/**")
                    .allowedOrigins(adminOriginArray)
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowCredentials(true)
                    .maxAge(3600);
        }

        // Shared APIs: allow both public and admin origins when defined
        List<String> all = mergeOrigins(publicOrigins, adminOrigins);
        if (!all.isEmpty()) {
            String[] allOriginArray = Objects.requireNonNull(all.toArray(String[]::new));
            registry.addMapping("/api/**")
                    .allowedOrigins(allOriginArray)
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowCredentials(true)
                    .maxAge(3600);
        }
    }

    private List<String> withLocalDevOrigins(List<String> origins) {
        LinkedHashSet<String> merged = new LinkedHashSet<>(origins);
        merged.addAll(LOCAL_DEV_ORIGINS);
        return new ArrayList<>(merged);
    }

    private List<String> mergeOrigins(List<String> first, List<String> second) {
        LinkedHashSet<String> merged = new LinkedHashSet<>(first);
        merged.addAll(second);
        return new ArrayList<>(merged);
    }
}
