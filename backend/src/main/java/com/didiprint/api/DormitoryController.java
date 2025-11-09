package com.didiprint.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.didiprint.common.R;
import com.didiprint.dto.DormitoryRoomRequest;
import com.didiprint.entity.Dormitory;
import com.didiprint.service.DormitoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/api/v1/dormitories")
@Tag(name = "Dormitory Management", description = "Operations for managing student dormitories")
public class DormitoryController {

    @Autowired
    private DormitoryService dormitoryService;

    @Operation(summary = "List dormitories", description = "Retrieve dormitories in pages with an optional keyword filter.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dormitories returned successfully")
    })
    @GetMapping
    public R list(
            @Parameter(name = "page", description = "Page number (starts from 1)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(name = "size", description = "Number of items per page", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(name = "q", description = "Optional keyword to filter dormitories", required = false)
            @RequestParam(required = false) String q) {
        Page<Dormitory> p = dormitoryService.page(page, size, q);
        return R.ok(p);
    }

    @Operation(summary = "List dormitories by hierarchy", description = "Retrieve dormitories grouped by area, section, and building.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dormitory hierarchy returned successfully")
    })
    @GetMapping("/hierarchy")
    public R hierarchy(
            @Parameter(name = "includeLocked", description = "Whether to include locked campuses/sections/buildings", example = "false")
            @RequestParam(defaultValue = "false") boolean includeLocked) {
        return R.ok(dormitoryService.hierarchy(includeLocked));
    }

    @Operation(summary = "Get dormitory detail", description = "Retrieve a dormitory by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dormitory returned when found"),
            @ApiResponse(responseCode = "404", description = "Dormitory not found")
    })
    @GetMapping("/{id}")
    public R get(
            @Parameter(name = "id", description = "Dormitory ID", example = "1")
            @PathVariable Long id) {
        Dormitory d = dormitoryService.findById(id);
        return d == null ? R.error("not found") : R.ok(d);
    }

    @Operation(summary = "Create dormitory", description = "Create a new dormitory.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dormitory created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    @PostMapping
    public R create(@Valid @RequestBody DormitoryRoomRequest payload) {
        Dormitory d = dormitoryService.create(payload.toEntity());
        return R.ok(d);
    }

    @Operation(summary = "Update dormitory", description = "Update an existing dormitory by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dormitory updated successfully"),
            @ApiResponse(responseCode = "404", description = "Dormitory not found")
    })
    @PutMapping("/{id}")
    public R update(
            @Parameter(name = "id", description = "Dormitory ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody DormitoryRoomRequest payload) {
        Dormitory d = dormitoryService.update(id, payload.toEntity());
        return R.ok(d);
    }

    @Operation(summary = "Delete dormitory", description = "Delete a dormitory by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dormitory deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Dormitory not found")
    })
    @DeleteMapping("/{id}")
    public R delete(
            @Parameter(name = "id", description = "Dormitory ID", example = "1")
            @PathVariable Long id) {
        boolean ok = dormitoryService.deleteById(id);
        return ok ? R.ok("deleted") : R.error("delete failed");
    }
}
