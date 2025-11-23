package com.didiprint.api;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.didiprint.entity.Admin;
import com.didiprint.service.AdminService;
import com.didiprint.service.session.AdminSessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDateTime;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.lang.NonNull;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class AdminAuthControllerTest {

    private static final @NonNull MediaType JSON_MEDIA_TYPE =
            Objects.requireNonNull(MediaType.APPLICATION_JSON);

    @Mock
    private AdminService adminService;

    @Mock
    private AdminSessionManager adminSessionManager;

    @InjectMocks
    private AdminAuthController adminAuthController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        MappingJackson2HttpMessageConverter messageConverter =
                new MappingJackson2HttpMessageConverter(Objects.requireNonNull(objectMapper));
        mockMvc = MockMvcBuilders.standaloneSetup(adminAuthController)
                .setMessageConverters(messageConverter)
                .build();
    }

    @Test
    @DisplayName("管理员登录成功返回令牌和资料")
    void login_success() throws Exception {
        Admin admin = new Admin(1L, "admin", "123456", LocalDateTime.now());
        when(adminService.findByUsername("admin")).thenReturn(admin);
        when(adminService.matchesPassword(admin, "123456")).thenReturn(true);
        when(adminSessionManager.createSession(1L)).thenReturn("token-123");

        String body = "{\"username\":\"admin\",\"password\":\"123456\"}";

        mockMvc.perform(post("/api/v1/admin-auth/login")
                        .contentType(JSON_MEDIA_TYPE)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("token-123"))
                .andExpect(jsonPath("$.data.username").value("admin"));

        verify(adminService).findByUsername("admin");
        verify(adminService).matchesPassword(admin, "123456");
        verify(adminSessionManager).createSession(1L);
    }

    @Test
    @DisplayName("管理员登录凭证错误返回错误信息")
    void login_invalidCredentials() throws Exception {
        when(adminService.findByUsername("admin")).thenReturn(null);

        String body = "{\"username\":\"admin\",\"password\":\"wrong\"}";

        mockMvc.perform(post("/api/v1/admin-auth/login")
                        .contentType(JSON_MEDIA_TYPE)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("invalid username or password"));

        verify(adminService).findByUsername("admin");
        verify(adminSessionManager, never()).createSession(any());
    }
}
