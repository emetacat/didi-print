package com.didiprint.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Administrator login request payload")
public class AdminLoginRequest {

    @NotBlank(message = "username is required")
    @Schema(description = "Administrator username", example = "admin")
    private String username;

    @NotBlank(message = "password is required")
    @Schema(description = "Administrator password", example = "123456")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
