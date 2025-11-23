package com.didiprint.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

import com.didiprint.dto.order.OrderCreateRequest;
import com.didiprint.entity.Order;
import com.didiprint.service.OrderService;
import com.didiprint.service.storage.OrderFileStorageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.ResourceHttpMessageConverter;
import org.springframework.lang.NonNull;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    private static final @NonNull MediaType JSON_MEDIA_TYPE =
            Objects.requireNonNull(MediaType.APPLICATION_JSON);

    @Mock
    private OrderService orderService;

    @Mock
    private OrderFileStorageService orderFileStorageService;

    @InjectMocks
    private OrderController orderController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        MappingJackson2HttpMessageConverter jsonConverter =
                new MappingJackson2HttpMessageConverter(Objects.requireNonNull(objectMapper));
        mockMvc = MockMvcBuilders.standaloneSetup(orderController)
                .setMessageConverters(
                        jsonConverter,
                        new ResourceHttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("用户提交订单并上传文件时返回成功")
    void submitOrder_success() throws Exception {
        OrderCreateRequest payload = new OrderCreateRequest();
        payload.setPrinterId(10L);
        payload.setOwnerId(20L);
        payload.setPaperType("A4");
        payload.setColor("black");
        payload.setDuplex(Boolean.TRUE);
        payload.setCopies(2);
        payload.setSubtotalPages(8);
        payload.setDelivery("self_pickup");
        payload.setContactName("Test User");
        payload.setContactPhone("13912345678");
        payload.setContactAddress("上海徐汇校区 3 号楼 101 室");
        payload.setNote("course print");

        Order saved = buildOrder();
        when(orderService.submitOrder(any(OrderCreateRequest.class), any(), eq(1L))).thenReturn(saved);

        MockMultipartFile jsonPart = new MockMultipartFile(
                "payload",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsString(payload).getBytes(StandardCharsets.UTF_8)
        );
        MockMultipartFile filePart = new MockMultipartFile(
                "file",
                "doc.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "dummy-pdf".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/orders")
                        .file(jsonPart)
                        .file(filePart)
                        .requestAttr("jwtClaims", claims(1L, "user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(saved.getId()));

        verify(orderService, times(1)).submitOrder(any(OrderCreateRequest.class), any(), eq(1L));
    }

    @Test
    @DisplayName("未登录用户提交订单时也会调用服务处理")
    void submitOrder_guestUser_success() throws Exception {
        OrderCreateRequest payload = new OrderCreateRequest();
        payload.setPrinterId(10L);
        payload.setOwnerId(20L);
        payload.setPaperType("A4");
        payload.setColor("black");
        payload.setDuplex(Boolean.FALSE);
        payload.setCopies(1);
        payload.setSubtotalPages(4);
        payload.setDelivery("self_pickup");
        payload.setContactName("Guest User");
        payload.setContactPhone("13900001111");
        payload.setContactAddress("上海闵行校区 5 号楼 201 室");

        Order saved = buildOrder();
        when(orderService.submitOrder(any(OrderCreateRequest.class), any(), isNull())).thenReturn(saved);

        MockMultipartFile jsonPart = new MockMultipartFile(
                "payload",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsString(payload).getBytes(StandardCharsets.UTF_8)
        );
        MockMultipartFile filePart = new MockMultipartFile(
                "file",
                "doc.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "dummy-pdf".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/orders")
                        .file(jsonPart)
                        .file(filePart))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(saved.getId()));

        verify(orderService, times(1)).submitOrder(any(OrderCreateRequest.class), any(), isNull());
    }

    @Test
    @DisplayName("机主可以下载所属订单的文件")
    void downloadOrderFile_ownerAccess() throws Exception {
        Order order = buildOrder();
        order.setOwnerId(20L);
        when(orderService.findById(1L)).thenReturn(order);
        byte[] content = "file-bytes".getBytes(StandardCharsets.UTF_8);
        Resource resource = new ByteArrayResource(Objects.requireNonNull(content));
        when(orderFileStorageService.loadAsResource(order.getFileStoredName())).thenReturn(resource);

        mockMvc.perform(get("/api/v1/orders/{id}/file", 1L)
                        .requestAttr("jwtClaims", claims(20L, "owner")))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Disposition",
                        Objects.requireNonNull(Matchers.containsString(
                                Objects.requireNonNull(order.getFileOriginalName())))));
    }

    @Test
    @DisplayName("非相关用户下载订单文件被拒绝")
    void downloadOrderFile_forbidden() throws Exception {
        Order order = buildOrder();
        order.setOwnerId(20L);
        when(orderService.findById(1L)).thenReturn(order);

        mockMvc.perform(get("/api/v1/orders/{id}/file", 1L)
                        .requestAttr("jwtClaims", claims(99L, "user")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("机主接单成功")
    void acceptOrder_owner() throws Exception {
        Order accepted = buildOrder();
        when(orderService.acceptOrder(eq(1L), eq(20L), eq(false), eq("收到"))).thenReturn(accepted);

        String body = "{\"note\":\"收到\"}";
        MockHttpServletRequestBuilder requestBuilder = post("/api/v1/orders/{id}/accept", 1L)
                .contentType(JSON_MEDIA_TYPE)
                .content(body)
                .requestAttr("jwtClaims", claims(20L, "owner"));

        mockMvc.perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(orderService).acceptOrder(eq(1L), eq(20L), eq(false), eq("收到"));
    }

    @Test
    @DisplayName("管理员接单成功")
    void acceptOrder_admin() throws Exception {
        Order accepted = buildOrder();
        when(orderService.acceptOrder(eq(1L), eq(99L), eq(true), eq("处理"))).thenReturn(accepted);

        String body = "{\"note\":\"处理\"}";
        mockMvc.perform(post("/api/v1/orders/{id}/accept", 1L)
                        .contentType(JSON_MEDIA_TYPE)
                        .content(body)
                        .requestAttr("jwtClaims", claims(99L, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(orderService).acceptOrder(eq(1L), eq(99L), eq(true), eq("处理"));
    }

    private Order buildOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setUserId(1L);
        order.setOwnerId(20L);
        order.setPrinterId(10L);
        order.setFileOriginalName("doc.pdf");
        order.setFileStoredName("stored-doc.pdf");
        order.setFileContentType(MediaType.APPLICATION_PDF_VALUE);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("pending");
        return order;
    }

    private @NonNull Map<String, Object> claims(long id, String role) {
        return Objects.requireNonNull(Map.of("id", id, "role", role));
    }
}
