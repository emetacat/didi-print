package com.didiprint.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Administrator login response")
public class AdminLoginResponse {

    @Schema(description = "Administrator identifier", example = "1")
    private Long id;

    @Schema(description = "Administrator username", example = "admin")
    private String username;

    @Schema(description = "Session token used for authenticated calls")
    private String token;

    @Schema(description = "Account creation timestamp")
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
