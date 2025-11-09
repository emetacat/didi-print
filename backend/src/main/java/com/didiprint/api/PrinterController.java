package com.didiprint.api;

import java.util.Map;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.didiprint.common.R;
import com.didiprint.entity.Printer;
import com.didiprint.service.PrinterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/printers")
@Tag(name = "Printer Management", description = "Operations for managing printers under each owner")
public class PrinterController {

    @Autowired
    private PrinterService printerService;

    @Operation(summary = "List printers", description = "Retrieve printers in pages with an optional keyword filter.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Printers returned successfully")
    })
    @GetMapping
    public R list(
            @Parameter(name = "page", description = "Page number (starts from 1)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(name = "size", description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(name = "q", description = "Optional keyword to filter printers", required = false)
            @RequestParam(required = false) String q) {
        Page<Printer> p = printerService.page(page, size, q);
        return R.ok(p);
    }

    @Operation(summary = "Get printer detail", description = "Retrieve a single printer by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Printer returned when found"),
            @ApiResponse(responseCode = "404", description = "Printer not found")
    })
    @GetMapping("/{id}")
    public R get(
            @Parameter(name = "id", description = "Printer ID", example = "1")
            @PathVariable Long id) {
        Printer p = printerService.findById(id);
        return p == null ? R.error("not found") : R.ok(p);
    }

    @Operation(summary = "Create printer", description = "Create a new printer. Requires admin or matching owner role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Printer created successfully"),
            @ApiResponse(responseCode = "401", description = "Authorization required"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions"),
            @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    @PostMapping
    public R create(
            @Valid @RequestBody Printer printer,
            @Parameter(hidden = true) HttpServletRequest req) {
        // Authorization: require admin or owner creating their own printer
        Object claimsObj = req.getAttribute("jwtClaims");
        if (claimsObj == null) {
            return R.error("unauthorized");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> claims = (Map<String, Object>) claimsObj;
        String role = (String) claims.get("role");
        Number claimId = (Number) claims.get("id");
        if (!"admin".equals(role) && (claimId == null || claimId.longValue() != printer.getOwnerId())) {
            return R.error("forbidden: owner mismatch");
        }
        Printer p = printerService.create(printer);
        return R.ok(p);
    }

    @Operation(summary = "Update printer", description = "Update an existing printer. Only admins or the owning owner can update.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Printer updated successfully"),
            @ApiResponse(responseCode = "401", description = "Authorization required"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Printer not found")
    })
    @PutMapping("/{id}")
    public R update(
            @Parameter(name = "id", description = "Printer ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody Printer printer,
            @Parameter(hidden = true) HttpServletRequest req) {
        // Authorization: only admin or the owner can update this printer
        Object claimsObj = req.getAttribute("jwtClaims");
        if (claimsObj == null) {
            return R.error("unauthorized");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> claims = (Map<String, Object>) claimsObj;
        String role = (String) claims.get("role");
        Number claimId = (Number) claims.get("id");

        Printer existing = printerService.findById(id);
        if (existing == null) {
            return R.error("not found");
        }

        if (!"admin".equals(role) && (claimId == null || claimId.longValue() != existing.getOwnerId())) {
            return R.error("forbidden: only admin or the owner can update this printer");
        }

        Printer p = printerService.update(id, printer);
        return R.ok(p);
    }

    @Operation(summary = "Delete printer", description = "Delete a printer. Only admins can delete.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Printer deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Authorization required"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    @DeleteMapping("/{id}")
    public R delete(
            @Parameter(name = "id", description = "Printer ID", example = "1")
            @PathVariable Long id,
            @Parameter(hidden = true) HttpServletRequest req) {
        // Authorization: only admin can delete
        Object claimsObj = req.getAttribute("jwtClaims");
        if (claimsObj == null) {
            return R.error("unauthorized");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> claims = (Map<String, Object>) claimsObj;
        String role = (String) claims.get("role");
        if (!"admin".equals(role)) {
            return R.error("forbidden: only admin can delete");
        }

        boolean ok = printerService.deleteById(id);
        return ok ? R.ok("deleted") : R.error("delete failed");
    }
}
