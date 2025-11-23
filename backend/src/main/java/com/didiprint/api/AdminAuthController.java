package com.didiprint.api;

import com.didiprint.common.R;
import com.didiprint.dto.admin.AdminLoginRequest;
import com.didiprint.dto.admin.AdminLoginResponse;
import com.didiprint.entity.Admin;
import com.didiprint.service.AdminService;
import com.didiprint.service.session.AdminSessionManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin-auth")
@Tag(name = "Admin Authentication", description = "Administrator login and session management APIs.")
public class AdminAuthController {

    private final AdminService adminService;
    private final AdminSessionManager sessionManager;

    public AdminAuthController(AdminService adminService,
                               AdminSessionManager sessionManager) {
        this.adminService = adminService;
        this.sessionManager = sessionManager;
    }

    @Operation(summary = "Administrator login", description = "Validate credentials and create a session token.")
    @PostMapping("/login")
    public R login(@Valid @RequestBody AdminLoginRequest request) {
        Admin admin = adminService.findByUsername(request.getUsername());
        if (admin == null || !adminService.matchesPassword(admin, request.getPassword())) {
            return R.error("invalid username or password");
        }
        String token = sessionManager.createSession(admin.getId());
        AdminLoginResponse response = buildResponse(admin, token);
        return R.ok(response);
    }

    @Operation(summary = "Current admin profile", description = "Return administrator profile when a valid token is supplied.")
    @GetMapping("/me")
    public R profile(HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("adminId");
        if (adminId == null) {
            return R.error("unauthorized");
        }
        Admin admin = adminService.findById(adminId);
        if (admin == null) {
            return R.error("unauthorized");
        }
        AdminLoginResponse response = buildResponse(admin, null);
        return R.ok(response);
    }

    @Operation(summary = "Administrator logout", description = "Invalidate the current session token.")
    @PostMapping("/logout")
    public R logout(HttpServletRequest request) {
        String token = resolveToken(request);
        if (StringUtils.hasText(token)) {
            sessionManager.invalidate(token);
        }
        return R.ok("logged out");
    }

    private AdminLoginResponse buildResponse(Admin admin, String token) {
        AdminLoginResponse response = new AdminLoginResponse();
        response.setId(admin.getId());
        response.setUsername(admin.getUsername());
        response.setCreatedAt(admin.getCreatedAt());
        response.setToken(token);
        return response;
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(header)) {
            return null;
        }
        String value = header.trim();
        if (value.toLowerCase(Locale.ROOT).startsWith("bearer ")) {
            return value.substring(7);
        }
        return value;
    }
}
