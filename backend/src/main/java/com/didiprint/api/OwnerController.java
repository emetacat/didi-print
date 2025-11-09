package com.didiprint.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.didiprint.common.R;
import com.didiprint.entity.Owner;
import com.didiprint.service.OwnerService;
import com.didiprint.service.password.OwnerPasswordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/owners")
@Tag(name = "Owner Management", description = "Operations for managing printer shop owners")
public class OwnerController {

    @Autowired
    private OwnerService ownerService;

    @Autowired
    private OwnerPasswordService passwordService;

    @Operation(summary = "List owners", description = "Retrieve owners in pages with an optional keyword filter.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Owners returned successfully")
    })
    @GetMapping
    public R list(
            @Parameter(name = "page", description = "Page number (starts from 1)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(name = "size", description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(name = "q", description = "Optional keyword to filter owners", required = false)
            @RequestParam(required = false) String q,
            @Parameter(name = "status", description = "Filter by status", required = false, example = "PENDING")
            @RequestParam(required = false) String status) {
        Page<Owner> p = ownerService.page(page, size, q, status);
        return R.ok(p);
    }

    @Operation(summary = "Get owner detail", description = "Retrieve a single owner by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Owner returned when found"),
            @ApiResponse(responseCode = "404", description = "Owner not found")
    })
    @GetMapping("/{id}")
    public R get(
            @Parameter(name = "id", description = "Owner ID", example = "1")
            @PathVariable Long id) {
        Owner o = ownerService.findById(id);
        return o == null ? R.error("not found") : R.ok(o);
    }

    @Operation(summary = "Create owner", description = "Create a new owner account.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Owner created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    @PostMapping
    public R create(
            @Valid @RequestBody Owner owner,
            @Parameter(hidden = true) HttpServletRequest req) {
        if (owner.getPhone() != null && ownerService.findByPhone(owner.getPhone()) != null) {
            return R.error("phone already registered");
        }
        owner.setPassword(passwordService.encodeIfNeeded(owner.getPassword()));
        Owner o = ownerService.create(owner);
        return R.ok(o);
    }

    @Operation(summary = "Update owner", description = "Update an existing owner. Only admins or the owner can update.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Owner updated successfully"),
            @ApiResponse(responseCode = "401", description = "Authorization required"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Owner not found")
    })
    @PutMapping("/{id}")
    public R update(
            @Parameter(name = "id", description = "Owner ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody Owner owner,
            @Parameter(hidden = true) HttpServletRequest req) {
        Object claimsObj = req.getAttribute("jwtClaims");
        if (claimsObj != null && claimsObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> claims = (Map<String, Object>) claimsObj;
            String role = (String) claims.get("role");
            Number claimId = (Number) claims.get("id");
            if (!"admin".equals(role) && (claimId == null || claimId.longValue() != id.longValue())) {
                return R.error("forbidden: only admin or owner himself can update");
            }
        } else {
            return R.error("unauthorized");
        }

        Owner existing = ownerService.findById(id);
        if (existing == null) {
            return R.error("not found");
        }

        if (owner.getStatus() == null || owner.getStatus().isBlank()) {
            owner.setStatus(existing.getStatus());
        }
        if (owner.getPhone() != null && !Objects.equals(owner.getPhone(), existing.getPhone())) {
            Owner duplicate = ownerService.findByPhone(owner.getPhone());
            if (duplicate != null && !Objects.equals(duplicate.getId(), id)) {
                return R.error("phone already registered");
            }
        }

        if (owner.getPassword() == null || owner.getPassword().isBlank()) {
            owner.setPassword(existing.getPassword());
        } else {
            owner.setPassword(passwordService.encodeIfNeeded(owner.getPassword()));
        }

        Owner o = ownerService.update(id, owner);
        return R.ok(o);
    }

    @Operation(summary = "Delete owner", description = "Delete an owner. Only admins can delete.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Owner deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Authorization required"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    @DeleteMapping("/{id}")
    public R delete(
            @Parameter(name = "id", description = "Owner ID", example = "1")
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest req) {
        Object claimsObj = req.getAttribute("jwtClaims");
        if (claimsObj != null && claimsObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> claims = (Map<String, Object>) claimsObj;
            String role = (String) claims.get("role");
            if (!"admin".equals(role)) {
                return R.error("forbidden: only admin can delete owner");
            }
        } else {
            return R.error("unauthorized");
        }

        boolean ok = ownerService.deleteById(id);
        return ok ? R.ok("deleted") : R.error("delete failed");
    }

    @Operation(summary = "Approve owner", description = "Mark an owner registration as approved.")
    @PostMapping("/{id}/approve")
    public R approve(
            @Parameter(name = "id", description = "Owner ID", example = "1")
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest req) {
        if (!isAdmin(req)) {
            return R.error("forbidden: only admin can approve owner");
        }
        Owner updated = ownerService.updateStatus(id, "APPROVED");
        return updated == null ? R.error("not found") : R.ok(updated);
    }

    @Operation(summary = "Reject owner", description = "Mark an owner registration as rejected.")
    @PostMapping("/{id}/reject")
    public R reject(
            @Parameter(name = "id", description = "Owner ID", example = "1")
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest req) {
        if (!isAdmin(req)) {
            return R.error("forbidden: only admin can reject owner");
        }
        Owner updated = ownerService.updateStatus(id, "REJECTED");
        return updated == null ? R.error("not found") : R.ok(updated);
    }

    private boolean isAdmin(HttpServletRequest req) {
        Object claimsObj = req.getAttribute("jwtClaims");
        if (claimsObj instanceof Map<?, ?> claims) {
            Object role = claims.get("role");
            return "admin".equals(role);
        }
        return false;
    }
}
