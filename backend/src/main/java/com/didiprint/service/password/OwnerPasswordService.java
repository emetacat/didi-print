package com.didiprint.service.password;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class OwnerPasswordService {

    private final PasswordEncoder passwordEncoder;

    public OwnerPasswordService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public String encodeIfNeeded(String password) {
        if (!StringUtils.hasText(password)) {
            return password;
        }
        if (isEncoded(password)) {
            return password;
        }
        return passwordEncoder.encode(password);
    }

    public boolean matches(String rawPassword, String storedPassword) {
        if (!StringUtils.hasText(rawPassword) || !StringUtils.hasText(storedPassword)) {
            return false;
        }
        if (isEncoded(storedPassword)) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        return storedPassword.equals(rawPassword);
    }

    private boolean isEncoded(String value) {
        if (!StringUtils.hasText(value)) {
            return false;
        }
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
}
