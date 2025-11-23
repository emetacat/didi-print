package com.didiprint.api;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

import com.didiprint.common.R;
import com.didiprint.dto.order.OrderAcceptRequest;
import com.didiprint.dto.order.OrderCreateRequest;
import com.didiprint.entity.Order;
import com.didiprint.service.OrderService;
import com.didiprint.service.storage.OrderFileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Order Management", description = "Operations for submitting and accepting print orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderFileStorageService orderFileStorageService;

    @Operation(summary = "Submit print order", description = "User submits order information with an uploaded file.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order created successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized request"),
            @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R submitOrder(
            @Parameter(description = "Order detail payload", required = true)
            @Valid @RequestPart("payload") OrderCreateRequest payload,
            @Parameter(description = "File to be printed", required = true)
            @RequestPart("file") MultipartFile file,
            @Parameter(hidden = true) HttpServletRequest request) {
        Long userId = resolveUserId(request);
        try {
            Order order = orderService.submitOrder(payload, file, userId);
            return R.ok(order);
        } catch (RuntimeException ex) {
            return R.error(ex.getMessage());
        }
    }

    @Operation(summary = "Fetch order detail", description = "Retrieve order detail by order ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order returned when found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @GetMapping("/{id}")
    public R get(
            @Parameter(name = "id", description = "Order ID", example = "1")
            @PathVariable Long id) {
        Order order = orderService.findById(id);
        if (order == null) {
            return R.error("not found");
        }
        return R.ok(order);
    }

    @Operation(summary = "Download order file", description = "Allow user/admin/owner to download the uploaded file.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "File downloaded successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> downloadOrderFile(
            @Parameter(name = "id", description = "Order ID", example = "1")
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest request) {
        Order order = orderService.findById(id);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Map<String, Object> claims = resolveClaims(request);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String role = (String) claims.get("role");
        Number claimId = (Number) claims.get("id");
        Long actorId = claimId != null ? claimId.longValue() : null;
        boolean allowed = "admin".equals(role)
                || (actorId != null && (actorId.equals(order.getOwnerId()) || actorId.equals(order.getUserId())));
        if (!allowed) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        try {
            String storedFilename = Objects.requireNonNull(order.getFileStoredName(), "Stored file name is required");
            Resource resource = orderFileStorageService.loadAsResource(storedFilename);
            String filename = Objects.requireNonNullElse(order.getFileOriginalName(), storedFilename);
            MediaType mediaType = resolveMediaType(order.getFileContentType());
            ContentDisposition contentDisposition = ContentDisposition.attachment()
                    .filename(filename, StandardCharsets.UTF_8)
                    .build();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                    .contentType(Objects.requireNonNull(mediaType, "MediaType is required"))
                    .body(resource);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Accept order", description = "Owner or admin accepts the order and acknowledges the file.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order accepted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PostMapping("/{id}/accept")
    public R acceptOrder(
            @Parameter(name = "id", description = "Order ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody OrderAcceptRequest requestBody,
            @Parameter(hidden = true) HttpServletRequest request) {
        Map<String, Object> claims = resolveClaims(request);
        if (claims == null) {
            return R.error("unauthorized");
        }
        String role = (String) claims.get("role");
        Number claimId = (Number) claims.get("id");
        Long actorId = claimId != null ? claimId.longValue() : null;
        boolean isAdmin = "admin".equals(role);
        if (!isAdmin && actorId == null) {
            return R.error("forbidden");
        }
        try {
            Order accepted = orderService.acceptOrder(id, actorId, isAdmin, requestBody.getNote());
            return R.ok(accepted);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return R.error(ex.getMessage());
        }
    }

    private MediaType resolveMediaType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        try {
            return MediaType.parseMediaType(contentType);
        } catch (Exception ignored) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    private Long resolveUserId(HttpServletRequest request) {
        Map<String, Object> claims = resolveClaims(request);
        if (claims == null) {
            return null;
        }
        Number claimId = (Number) claims.get("id");
        return claimId != null ? claimId.longValue() : null;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> resolveClaims(HttpServletRequest request) {
        Object attr = request.getAttribute("jwtClaims");
        if (attr instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        return null;
    }
}
